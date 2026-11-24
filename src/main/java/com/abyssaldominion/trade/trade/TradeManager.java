/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.kyori.adventure.text.Component
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.command.CommandSender
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.configuration.file.YamlConfiguration
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.plugin.Plugin
 */
package com.abyssaldominion.trade.trade;

import com.abyssaldominion.trade.AbyssalTradePlugin;
import com.abyssaldominion.trade.data.PlayerData;
import com.abyssaldominion.trade.trade.Trade;
import com.abyssaldominion.trade.trade.TradeCost;
import com.abyssaldominion.trade.trade.TradeReward;
import com.abyssaldominion.trade.util.ItemSerializer;
import com.abyssaldominion.trade.util.Items;
import com.abyssaldominion.trade.util.Text;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

public final class TradeManager {
    private static final String HEADER = "# AbyssalDominionTrade - trades\n# Edited by the in-game editor (/adtrade editor) or by hand.\n# Cost types: MONEY, ITEM, ORAXEN, ECOITEM, ECOARMOR, CRATE_KEY, EXPERIENCE\n# Reward types: MONEY, ITEM, ORAXEN, ECOITEM, ECOARMOR, CRATE_KEY, COMMAND, EXPERIENCE\n# ITEM entries store a base64 item snapshot (drag an item into the editor to fill it).\n# ORAXEN / ECOITEM / ECOARMOR / CRATE_KEY entries keep the id and the snapshot, so the\n# exact item name, gradient and lore are shown even before the item is resolved again.\n";
    private final AbyssalTradePlugin plugin;
    private final Map<String, Trade> trades = new LinkedHashMap<String, Trade>();
    private final Set<UUID> executing = ConcurrentHashMap.newKeySet();
    private final File file;

    public TradeManager(AbyssalTradePlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "trades.yml");
    }

    public void load() {
        YamlConfiguration yaml;
        ConfigurationSection root;
        this.trades.clear();
        if (!this.file.exists()) {
            this.plugin.saveResource("trades.yml", false);
        }
        if ((root = (yaml = YamlConfiguration.loadConfiguration((File)this.file)).getConfigurationSection("trades")) == null) {
            this.plugin.getLogger().warning("trades.yml has no 'trades:' section - no trades were loaded.");
            return;
        }
        for (String id : root.getKeys(false)) {
            ConfigurationSection section = root.getConfigurationSection(id);
            if (section == null) continue;
            try {
                this.trades.put(id.toLowerCase(Locale.ROOT), Trade.fromSection(id, section));
            }
            catch (RuntimeException ex) {
                this.plugin.getLogger().warning("Skipping trade '" + id + "': " + ex.getMessage());
            }
        }
    }

    public void save() {
        YamlConfiguration yaml = new YamlConfiguration();
        for (Map.Entry<String, Trade> entry : this.trades.entrySet()) {
            entry.getValue().write(yaml.createSection("trades." + entry.getKey()));
        }
        try {
            if (!this.plugin.getDataFolder().exists() && !this.plugin.getDataFolder().mkdirs()) {
                this.plugin.getLogger().warning("Could not create the plugin data folder.");
            }
            Files.writeString(this.file.toPath(), (CharSequence)(HEADER + yaml.saveToString()), new OpenOption[0]);
        }
        catch (IOException ex) {
            this.plugin.getLogger().warning("Could not save trades.yml: " + ex.getMessage());
        }
    }

    public Collection<Trade> all() {
        return this.trades.values();
    }

    public List<Trade> sorted() {
        ArrayList<Trade> list = new ArrayList<Trade>(this.trades.values());
        list.sort(Comparator.comparingInt(Trade::getSlot).thenComparing(Trade::getId));
        return list;
    }

    public List<Trade> browse() {
        ArrayList<Trade> list = new ArrayList<Trade>();
        for (Trade trade : this.sorted()) {
            if (!trade.isEnabled()) continue;
            list.add(trade);
        }
        return list;
    }

    public Trade get(String id) {
        return id == null ? null : this.trades.get(id.toLowerCase(Locale.ROOT));
    }

    public boolean exists(String id) {
        return this.get(id) != null;
    }

    public void put(Trade trade) {
        this.trades.put(trade.getId().toLowerCase(Locale.ROOT), trade);
    }

    public boolean remove(String id) {
        return this.trades.remove(id.toLowerCase(Locale.ROOT)) != null;
    }

    public boolean canUse(Player player, Trade trade) {
        if (!player.hasPermission("abyssaldominion.use")) {
            return false;
        }
        if (!this.plugin.getConfig().getBoolean("trade.use-trade-permissions", true)) {
            return true;
        }
        String permission = trade.getPermission();
        if (permission == null || permission.isBlank() || permission.equalsIgnoreCase("none")) {
            return true;
        }
        return player.hasPermission(permission);
    }

    public long cooldownRemaining(Player player, Trade trade) {
        return this.plugin.playerData().get(player).cooldownRemaining(trade.getId());
    }

    public ItemStack sample(TradeCost cost) {
        if (cost == null) {
            return null;
        }
        if (cost.getItem() != null) {
            return cost.getItem();
        }
        return switch (cost.getType()) {
            case TradeCost.Type.ORAXEN -> this.plugin.oraxen().item(cost.getId());
            case TradeCost.Type.ECOITEM -> this.plugin.eco().item(cost.getId());
            case TradeCost.Type.ECOARMOR -> this.plugin.eco().armor(cost.getId(), cost.getArmorSlot());
            case TradeCost.Type.CRATE_KEY -> this.keyItem(cost.getId());
            default -> null;
        };
    }

    public ItemStack sample(TradeReward reward) {
        if (reward == null) {
            return null;
        }
        if (reward.getItem() != null) {
            return reward.getItem();
        }
        return switch (reward.getType()) {
            case TradeReward.Type.CRATE_KEY -> this.keyItem(reward.getId());
            case TradeReward.Type.ORAXEN -> this.plugin.oraxen().item(reward.getId());
            case TradeReward.Type.ECOITEM -> this.plugin.eco().item(reward.getId());
            case TradeReward.Type.ECOARMOR -> this.plugin.eco().armor(reward.getId(), reward.getArmorSlot());
            default -> null;
        };
    }

    private boolean exactMatching() {
        return !"pdc".equalsIgnoreCase(this.plugin.getConfig().getString("trade.matching", "exact"));
    }

    public Predicate<ItemStack> matcher(TradeCost cost) {
        if (cost == null) {
            return null;
        }
        if (cost.getType() == TradeCost.Type.MONEY || cost.getType() == TradeCost.Type.EXPERIENCE) {
            return null;
        }
        ItemStack sample = this.sample(cost);
        boolean exact = this.exactMatching();
        return switch (cost.getType()) {
            case TradeCost.Type.CRATE_KEY, TradeCost.Type.ITEM -> {
                if (sample == null) {
                    yield null;
                }
                yield stack -> Items.similar(sample, stack, exact);
            }
            case TradeCost.Type.ORAXEN -> stack -> {
                String id = this.plugin.oraxen().idOf((ItemStack)stack);
                if (id == null) {
                    id = Items.pdcId(stack, "oraxen");
                }
                if (id != null) {
                    return id.equalsIgnoreCase(cost.getId());
                }
                return sample != null && Items.similar(sample, stack, exact);
            };
            case TradeCost.Type.ECOITEM -> stack -> {
                String id = Items.pdcId(stack, "ecoitems", "eco");
                if (id != null) {
                    return id.equalsIgnoreCase(cost.getId());
                }
                return sample != null && Items.similar(sample, stack, exact);
            };
            case TradeCost.Type.ECOARMOR -> stack -> {
                String id = Items.pdcId(stack, "ecoarmor");
                if (id != null) {
                    String expected = cost.getId().toLowerCase(Locale.ROOT);
                    String slot = cost.getArmorSlot().toLowerCase(Locale.ROOT);
                    return id.equalsIgnoreCase(expected) || id.equalsIgnoreCase(expected + "_" + slot) || id.equalsIgnoreCase(expected + ":" + slot);
                }
                return sample != null && Items.similar(sample, stack, exact);
            };
            default -> null;
        };
    }

    public boolean canAffordAll(Player player, Trade trade) {
        return planCosts(player, trade) != null;
    }

    /** Reserve against a private snapshot: overlapping costs cannot spend the same item twice. */
    private CostPlan planCosts(Player player, Trade trade) {
        ItemStack[] items = new ItemStack[Items.STORAGE_SLOTS];
        for (int slot = 0; slot < items.length; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            items[slot] = stack == null ? null : stack.clone();
        }
        long levels = 0;
        double money = 0;
        for (TradeCost cost : trade.getCosts()) {
            if (cost.getType() == TradeCost.Type.MONEY) {
                if (!Double.isFinite(cost.getMoney()) || cost.getMoney() < 0) return null;
                money += cost.getMoney();
            } else if (cost.getType() == TradeCost.Type.EXPERIENCE) {
                levels += cost.getAmount();
            } else {
                Predicate<ItemStack> match = matcher(cost);
                if (match == null) return null;
                int remaining = cost.getAmount();
                for (int slot = 0; slot < items.length && remaining > 0; slot++) {
                    ItemStack stack = items[slot];
                    if (stack == null || stack.getType().isAir() || !match.test(stack)) continue;
                    int take = Math.min(remaining, stack.getAmount());
                    remaining -= take;
                    if (stack.getAmount() == take) items[slot] = null;
                    else stack.setAmount(stack.getAmount() - take);
                }
                if (remaining != 0) return null;
            }
        }
        if (levels > player.getLevel() || !Double.isFinite(money)
                || money > 0 && (!plugin.economy().available() || plugin.economy().balance(player) < money)) return null;
        return new CostPlan(items, (int)levels, money);
    }

    private record CostPlan(ItemStack[] items, int levels, double money) {}

    public boolean canAfford(Player player, TradeCost cost) {
        return switch (cost.getType()) {
            case TradeCost.Type.MONEY -> {
                if (this.plugin.economy().available() && this.plugin.economy().balance((OfflinePlayer)player) >= cost.getMoney()) {
                    yield true;
                }
                yield false;
            }
            case TradeCost.Type.EXPERIENCE -> {
                if (player.getLevel() >= cost.getAmount()) {
                    yield true;
                }
                yield false;
            }
            default -> {
                Predicate<ItemStack> matcher = this.matcher(cost);
                if (matcher != null && Items.count(player, matcher) >= cost.getAmount()) {
                    yield true;
                }
                yield false;
            }
        };
    }

    private boolean consume(Player player, TradeCost cost) {
        return switch (cost.getType()) {
            case TradeCost.Type.MONEY -> this.plugin.economy().withdraw((OfflinePlayer)player, cost.getMoney());
            case TradeCost.Type.EXPERIENCE -> {
                player.giveExpLevels(-cost.getAmount());
                yield true;
            }
            default -> {
                Predicate<ItemStack> matcher = this.matcher(cost);
                if (matcher == null) {
                    yield false;
                }
                int before = Items.count(player, matcher);
                if (before < cost.getAmount()) {
                    yield false;
                }
                Items.remove(player, matcher, cost.getAmount());
                if (Items.count(player, matcher) <= before - cost.getAmount()) {
                    yield true;
                }
                yield false;
            }
        };
    }

    public Outcome execute(Player player, Trade trade) {
        if (!trade.isEnabled()) {
            return new Outcome(Result.DISABLED, false);
        }
        if (!this.canUse(player, trade)) {
            return new Outcome(Result.NO_PERMISSION, false);
        }
        if (this.cooldownRemaining(player, trade) > 0L && !player.hasPermission("abyssaldominion.bypass.cooldown")) {
            return new Outcome(Result.COOLDOWN, false);
        }
        PlayerData data = this.plugin.playerData().get(player);
        if (trade.getMaxUses() > 0 && data.uses(trade.getId()) >= trade.getMaxUses() && !player.hasPermission("abyssaldominion.bypass.limit")) {
            return new Outcome(Result.LIMIT, false);
        }
        CostPlan costs = planCosts(player, trade);
        if (costs == null) return new Outcome(Result.CANNOT_AFFORD, false);
        double rewardMoney = 0;
        for (TradeReward reward : trade.getRewards()) {
            if (reward.getType() != TradeReward.Type.MONEY) continue;
            if (!Double.isFinite(reward.getMoney()) || reward.getMoney() < 0) return new Outcome(Result.DELIVERY_FAILED, false);
            rewardMoney += reward.getMoney();
        }
        if (!Double.isFinite(rewardMoney)) return new Outcome(Result.DELIVERY_FAILED, false);
        if (rewardMoney > 0 && !plugin.economy().available()) return new Outcome(Result.ECONOMY_MISSING, false);
        if (costs.money() > 0 && !plugin.economy().withdraw(player, costs.money())) {
            return new Outcome(Result.CANNOT_AFFORD, false);
        }
        if (rewardMoney > 0 && !plugin.economy().deposit(player, rewardMoney)) {
            if (costs.money() > 0 && !plugin.economy().deposit(player, costs.money())) {
                plugin.getLogger().severe("REFUND FAILED player=" + player.getUniqueId() + " trade=" + trade.getId() + " amount=" + costs.money());
            }
            return new Outcome(Result.DELIVERY_FAILED, false);
        }
        player.getInventory().setStorageContents(costs.items());
        if (costs.levels() != 0) player.giveExpLevels(-costs.levels());
        boolean dropped = false;
        for (TradeReward reward : trade.getRewards()) {
            if (reward.getType() == TradeReward.Type.MONEY) continue;
            GiveResult result = this.give(player, reward);
            if (result != GiveResult.DROPPED) continue;
            dropped = true;
        }
        data.addUse(trade.getId());
        data.setCooldown(trade.getId(), trade.getCooldownSeconds());
        player.updateInventory();
        return new Outcome(Result.SUCCESS, dropped);
    }

    public void executeDeferred(Player player, Trade trade, Runnable after) {
        UUID uuid = player.getUniqueId();
        if (!this.executing.add(uuid)) {
            return;
        }
        player.closeInventory();
        Bukkit.getScheduler().runTask((Plugin)this.plugin, () -> {
            try {
                Outcome outcome = this.execute(player, trade);
                this.feedback(player, trade, outcome);
                this.plugin.tradeLog().record(player, trade, outcome);
                if (after != null) {
                    after.run();
                }
            }
            catch (RuntimeException ex) {
                this.plugin.getLogger().warning("Trade '" + trade.getId() + "' failed for " + player.getName() + ": " + String.valueOf(ex));
            }
            finally {
                this.executing.remove(uuid);
            }
        });
    }

    private GiveResult give(Player player, TradeReward reward) {
        switch (reward.getType()) {
            case MONEY: {
                if (!this.plugin.economy().available()) {
                    return GiveResult.FAILED;
                }
                this.plugin.economy().deposit((OfflinePlayer)player, reward.getMoney());
                return GiveResult.GIVEN;
            }
            case EXPERIENCE: {
                player.giveExpLevels(reward.getAmount());
                return GiveResult.GIVEN;
            }
            case COMMAND: {
                for (String raw : reward.getCommand().split("\\r?\\n")) {
                    String command = raw.trim();
                    if (command.isEmpty()) continue;
                    Bukkit.dispatchCommand((CommandSender)Bukkit.getConsoleSender(), (String)command.replace("%player%", player.getName()).replace("%uuid%", player.getUniqueId().toString()).replace("%amount%", String.valueOf(reward.getAmount())));
                }
                return GiveResult.GIVEN;
            }
            case CRATE_KEY: {
                String template = this.plugin.getConfig().getString("crate-keys.give-command", "");
                if (template != null && !template.isBlank()) {
                    Bukkit.dispatchCommand((CommandSender)Bukkit.getConsoleSender(), (String)template.replace("%player%", player.getName()).replace("%key%", reward.getId()).replace("%amount%", String.valueOf(reward.getAmount())));
                    return GiveResult.GIVEN;
                }
                ItemStack key = this.keyItem(reward.getId());
                if (key == null) {
                    this.plugin.messages().send((CommandSender)player, "crate-command-missing", new String[0]);
                    return GiveResult.FAILED;
                }
                key.setAmount(reward.getAmount());
                return Items.give(player, key) ? GiveResult.GIVEN : GiveResult.DROPPED;
            }
        }
        ItemStack item = this.sample(reward);
        if (item == null) {
            return GiveResult.FAILED;
        }
        ItemStack stack = item.clone();
        stack.setAmount(reward.getAmount());
        return Items.give(player, stack) ? GiveResult.GIVEN : GiveResult.DROPPED;
    }

    public ItemStack keyItem(String keyId) {
        String encoded = this.plugin.getConfig().getString("crate-keys.items." + keyId.toLowerCase(Locale.ROOT));
        return ItemSerializer.fromBase64(encoded);
    }

    public String describeCost(TradeCost cost) {
        return switch (cost.getType()) {
            default -> throw new MatchException(null, null);
            case TradeCost.Type.MONEY -> this.plugin.economy().format(cost.getMoney());
            case TradeCost.Type.EXPERIENCE -> cost.getAmount() + " levels";
            case TradeCost.Type.CRATE_KEY -> this.describeKey(cost.getAmount(), this.sample(cost), cost.getId());
            case TradeCost.Type.ITEM -> cost.getAmount() + "x " + this.describeItem(this.sample(cost), cost.getId());
            case TradeCost.Type.ORAXEN, TradeCost.Type.ECOITEM -> cost.getAmount() + "x " + this.describeItem(this.sample(cost), cost.getId());
            case TradeCost.Type.ECOARMOR -> cost.getAmount() + "x " + this.describeItem(this.sample(cost), cost.getId()) + " (" + TradeManager.pretty(cost.getArmorSlot()) + ")";
        };
    }

    public String describeReward(TradeReward reward) {
        return switch (reward.getType()) {
            case TradeReward.Type.MONEY -> this.plugin.economy().format(reward.getMoney());
            case TradeReward.Type.EXPERIENCE -> reward.getAmount() + " levels";
            case TradeReward.Type.COMMAND -> "command: " + reward.getCommand();
            case TradeReward.Type.CRATE_KEY -> this.describeKey(reward.getAmount(), this.sample(reward), reward.getId());
            case TradeReward.Type.ECOARMOR -> reward.getAmount() + "x " + this.describeItem(this.sample(reward), reward.getId()) + " (" + TradeManager.pretty(reward.getArmorSlot()) + ")";
            default -> reward.getAmount() + "x " + this.describeItem(this.sample(reward), reward.getId());
        };
    }

    private String describeKey(int amount, ItemStack sample, String id) {
        if (sample != null && Items.hasCustomName(sample)) {
            return amount + "x " + Items.nameCodes(sample);
        }
        if (id != null && !id.isBlank()) {
            return amount + "x " + TradeManager.pretty(id) + " Key";
        }
        return amount + "x " + this.describeItem(sample, id);
    }

    private String describeItem(ItemStack sample, String id) {
        String named;
        if (sample != null && !(named = Items.nameCodes(sample)).isBlank()) {
            return named;
        }
        if (id != null && !id.isBlank()) {
            return TradeManager.pretty(id);
        }
        return "item";
    }

    public String formatCosts(Trade trade) {
        ArrayList<String> parts = new ArrayList<String>();
        for (TradeCost cost : trade.getCosts()) {
            parts.add(this.describeCost(cost));
        }
        return parts.isEmpty() ? "nothing" : String.join((CharSequence)" + ", parts);
    }

    public String formatRewards(Trade trade) {
        ArrayList<String> parts = new ArrayList<String>();
        for (TradeReward reward : trade.getRewards()) {
            parts.add(this.describeReward(reward));
        }
        return parts.isEmpty() ? "nothing" : String.join((CharSequence)" + ", parts);
    }

    public static String pretty(String raw) {
        if (raw == null || raw.isBlank()) {
            return "Unknown";
        }
        String cleaned = raw.replace('_', ' ').replace('-', ' ').trim();
        StringBuilder builder = new StringBuilder();
        for (String word : cleaned.split("\\s+")) {
            if (word.isEmpty()) continue;
            if (!builder.isEmpty()) {
                builder.append(' ');
            }
            builder.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return builder.toString();
    }

    public Map<String, String> placeholders(Trade trade, Player player) {
        HashMap<String, String> ph = new HashMap<String, String>();
        ph.put("cost", this.formatCosts(trade));
        ph.put("reward", this.formatRewards(trade));
        ph.put("name", trade.getName() == null || trade.getName().isBlank() ? trade.getId() : trade.getName());
        ph.put("id", trade.getId());
        ph.put("category", trade.getCategory() == null ? "" : trade.getCategory());
        ph.put("permission", trade.getPermission().isBlank() ? "none" : trade.getPermission());
        ph.put("cooldown", trade.getCooldownSeconds() > 0 ? String.valueOf(trade.getCooldownSeconds()) : "");
        ph.put("uses", (String)(trade.getMaxUses() > 0 && player != null ? this.plugin.playerData().get(player).uses(trade.getId()) + "/" + trade.getMaxUses() : ""));
        ph.put("limit", trade.getMaxUses() > 0 ? String.valueOf(trade.getMaxUses()) : "unlimited");
        ph.put("balance", this.plugin.economy().available() && player != null ? this.plugin.economy().format(this.plugin.economy().balance((OfflinePlayer)player)) : "");
        ph.put("status", trade.isEnabled() ? "enabled" : "disabled");
        ph.put("order", String.valueOf(trade.getSlot()));
        return ph;
    }

    public ItemStack displayIcon(Trade trade) {
        ItemStack sample;
        ItemStack base = trade.getIcon();
        int amount = 1;
        if (base == null && !trade.getRewards().isEmpty()) {
            TradeReward reward = trade.getRewards().get(0);
            sample = this.sample(reward);
            if (sample != null) {
                base = sample;
                amount = reward.getAmount();
            } else if (reward.getId() != null && !reward.getId().isBlank()) {
                base = this.makeFallback(reward.getId());
                amount = reward.getAmount();
            }
        }
        if (base == null && !trade.getCosts().isEmpty()) {
            TradeCost cost = trade.getCosts().get(0);
            sample = this.sample(cost);
            if (sample != null) {
                base = sample;
                amount = cost.getAmount();
            } else if (cost.getId() != null && !cost.getId().isBlank()) {
                base = this.makeFallback(cost.getId());
                amount = cost.getAmount();
            }
        }
        if (base == null) {
            Material material = Material.matchMaterial((String)this.plugin.gui().raw("trade-menu.fallback-material", "EMERALD"));
            base = new ItemStack(material == null ? Material.EMERALD : material);
            amount = 1;
        }
        ItemStack icon = base.clone();
        icon.setAmount(Math.max(1, Math.min(64, amount)));
        return icon;
    }

    private ItemStack makeFallback(String id) {
        if (id == null || id.isBlank()) {
            return new ItemStack(Material.PAPER);
        }
        ItemStack resolved = this.plugin.oraxen().item(id);
        if (resolved != null) {
            return resolved;
        }
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Text.parseMenu(TradeManager.pretty(id)));
            item.setItemMeta(meta);
        }
        return item;
    }

    public ItemStack display(Trade trade, Player viewer) {
        ItemStack icon = this.displayIcon(trade);
        ItemMeta meta = icon.getItemMeta();
        if (meta == null) {
            return icon;
        }
        Map<String, String> ph = this.placeholders(trade, viewer);
        boolean preferItemName = this.plugin.gui().bool("trade-menu.prefer-item-name", true);
        if (!preferItemName || !meta.hasDisplayName()) {
            meta.displayName(Text.parseMenu(trade.displayName()));
        } else {
            meta.displayName(Text.menu(meta.displayName()));
        }
        ArrayList<Component> lore = new ArrayList<Component>();
        if (this.plugin.gui().bool("trade-menu.keep-item-lore", true) && meta.lore() != null) {
            lore.addAll(Text.menu(meta.lore()));
        }
        lore.addAll(this.plugin.gui().components("trade-menu.item-lore", ph, viewer));
        ArrayList<String> tail = new ArrayList<String>();
        tail.add(this.plugin.gui().raw(this.canUse(viewer, trade) ? "trade-menu.click-line" : "trade-menu.locked-line"));
        tail.addAll(trade.getLore());
        for (String line : this.plugin.gui().applyAll(tail, ph, viewer)) {
            lore.add(Text.parseMenu(line));
        }
        meta.lore(lore);
        icon.setItemMeta(meta);
        return icon;
    }

    public ItemStack tradeIcon(Trade trade) {
        ItemStack icon = this.displayIcon(trade);
        icon.setAmount(1);
        return icon;
    }

    public void feedback(Player player, Trade trade, Outcome outcome) {
        switch (outcome.result().ordinal()) {
            case 0: {
                this.plugin.messages().send((CommandSender)player, "trade-success", "%cost%", this.formatCosts(trade), "%reward%", this.formatRewards(trade));
                if (outcome.dropped()) {
                    this.plugin.messages().send((CommandSender)player, "inventory-full", new String[0]);
                }
                this.plugin.playSound(player, "success");
                break;
            }
            case 3: {
                long seconds = (this.cooldownRemaining(player, trade) + 999L) / 1000L;
                this.plugin.messages().send((CommandSender)player, "trade-cooldown", "%time%", String.valueOf(seconds));
                this.plugin.playSound(player, "fail");
                break;
            }
            case 5: {
                this.plugin.messages().send((CommandSender)player, "cannot-afford", "%cost%", this.formatCosts(trade));
                this.plugin.playSound(player, "fail");
                break;
            }
            case 2: {
                this.plugin.messages().send((CommandSender)player, "trade-no-permission", new String[0]);
                this.plugin.playSound(player, "fail");
                break;
            }
            case 1: {
                this.plugin.messages().send((CommandSender)player, "trade-disabled", new String[0]);
                this.plugin.playSound(player, "fail");
                break;
            }
            case 4: {
                this.plugin.messages().send((CommandSender)player, "trade-limit", new String[0]);
                this.plugin.playSound(player, "fail");
                break;
            }
            case 6: {
                this.plugin.messages().send((CommandSender)player, "economy-missing", new String[0]);
                this.plugin.playSound(player, "fail");
            }
        }
    }

    public record Outcome(Result result, boolean dropped) {
    }

    public static enum Result {
        SUCCESS,
        DISABLED,
        NO_PERMISSION,
        COOLDOWN,
        LIMIT,
        CANNOT_AFFORD,
        ECONOMY_MISSING,
        DELIVERY_FAILED;

    }

    public static enum GiveResult {
        GIVEN,
        DROPPED,
        FAILED;

    }
}

