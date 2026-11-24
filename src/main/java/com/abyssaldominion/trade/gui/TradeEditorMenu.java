/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.kyori.adventure.text.Component
 *  org.bukkit.Material
 *  org.bukkit.entity.Player
 *  org.bukkit.event.inventory.ClickType
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.event.inventory.InventoryDragEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 */
package com.abyssaldominion.trade.gui;

import com.abyssaldominion.trade.AbyssalTradePlugin;
import com.abyssaldominion.trade.gui.EditorInput;
import com.abyssaldominion.trade.gui.EditorListMenu;
import com.abyssaldominion.trade.gui.Menu;
import com.abyssaldominion.trade.trade.Trade;
import com.abyssaldominion.trade.trade.TradeCost;
import com.abyssaldominion.trade.trade.TradeManager;
import com.abyssaldominion.trade.trade.TradeReward;
import com.abyssaldominion.trade.util.Items;
import com.abyssaldominion.trade.util.Text;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class TradeEditorMenu
extends Menu {
    private static final int INFO = 4;
    private static final int REWARD_LABEL = 18;
    private static final int REWARD_START = 19;
    private static final int SLOTS = 7;
    private static final int REWARD_ADD = 26;
    private static final int COST_LABEL = 27;
    private static final int COST_START = 28;
    private static final int COST_ADD = 35;
    private static final int BACK = 45;
    private static final int PERMISSION = 46;
    private static final int COOLDOWN = 47;
    private static final int MAX_USES = 48;
    private static final int CATEGORY = 49;
    private static final int SORT = 50;
    private static final int ENABLED = 51;
    private static final int SAVE = 52;
    private static final int DELETE = 53;
    private final Trade trade;

    public TradeEditorMenu(AbyssalTradePlugin plugin, Player player, Trade trade) {
        super(plugin, player);
        this.trade = trade;
    }

    @Override
    public String title() {
        return this.plugin.gui().raw("editor.title", "Trade editor").replace("{trade}", this.trade.getId());
    }

    @Override
    public int size() {
        return 54;
    }

    @Override
    public boolean allowPlayerInventoryClicks() {
        return true;
    }

    private void reopen() {
        this.next(new TradeEditorMenu(this.plugin, this.player, this.trade));
    }

    private void saveQuiet() {
        this.plugin.trades().save();
    }

    private Map<String, String> placeholders() {
        return this.plugin.trades().placeholders(this.trade, this.player);
    }

    @Override
    public void build() {
        this.fill();
        Map<String, String> ph = this.placeholders();
        ItemStack info = this.plugin.trades().tradeIcon(this.trade);
        ItemMeta infoMeta = info.getItemMeta();
        if (infoMeta != null) {
            if (!infoMeta.hasDisplayName() || this.plugin.gui().bool("editor.info.always-name", true)) {
                infoMeta.displayName(this.plugin.gui().component("editor.info.name", ph, this.player));
            } else {
                infoMeta.displayName(Text.menu(infoMeta.displayName()));
            }
            ArrayList<Component> lore = new ArrayList<Component>();
            if (infoMeta.lore() != null) {
                lore.addAll(Text.menu(infoMeta.lore()));
            }
            lore.addAll(this.plugin.gui().components("editor.info.lore", ph, this.player));
            infoMeta.lore(lore);
            info.setItemMeta(infoMeta);
        }
        this.getInventory().setItem(4, info);
        this.getInventory().setItem(18, this.button("editor.labels.rewards", this.player, Map.of()));
        this.getInventory().setItem(27, this.button("editor.labels.costs", this.player, Map.of()));
        ArrayList<String> syntax = new ArrayList<String>();
        syntax.add(this.plugin.messages().get("syntax-reward", new String[0]));
        ArrayList<String> syntaxCost = new ArrayList<String>();
        syntaxCost.add(this.plugin.messages().get("syntax-cost", new String[0]));
        for (int i = 0; i < 7; ++i) {
            int rewardIndex = i;
            if (i < this.trade.getRewards().size()) {
                this.getInventory().setItem(19 + i, this.entryItem(this.trade.getRewards().get(rewardIndex), true));
            } else {
                this.getInventory().setItem(19 + i, this.button("editor.empty-reward", this.player, Map.of()));
            }
            if (i < this.trade.getCosts().size()) {
                this.getInventory().setItem(28 + i, this.entryItem(this.trade.getCosts().get(rewardIndex), false));
                continue;
            }
            this.getInventory().setItem(28 + i, this.button("editor.empty-cost", this.player, Map.of()));
        }
        this.getInventory().setItem(26, this.button("editor.add-reward", this.player, Map.of("syntax-reward", this.plugin.messages().get("syntax-reward", new String[0]))));
        this.getInventory().setItem(35, this.button("editor.add-cost", this.player, Map.of("syntax-cost", this.plugin.messages().get("syntax-cost", new String[0]))));
        this.getInventory().setItem(45, this.button("editor.back", this.player, Map.of()));
        this.getInventory().setItem(46, this.button("editor.buttons.permission", this.player, Map.of("value", this.trade.getPermission().isBlank() ? "none" : this.trade.getPermission())));
        this.getInventory().setItem(47, this.button("editor.buttons.cooldown", this.player, Map.of("value", this.trade.getCooldownSeconds() + "s")));
        this.getInventory().setItem(48, this.button("editor.buttons.max-uses", this.player, Map.of("value", this.trade.getMaxUses() == 0 ? "unlimited" : String.valueOf(this.trade.getMaxUses()))));
        this.getInventory().setItem(49, this.button("editor.buttons.category", this.player, Map.of("value", this.trade.getCategory())));
        this.getInventory().setItem(50, this.button("editor.buttons.order", this.player, Map.of("value", String.valueOf(this.trade.getSlot()))));
        this.getInventory().setItem(51, this.button(this.trade.isEnabled() ? "editor.buttons.enabled" : "editor.buttons.disabled", this.player, Map.of()));
        this.getInventory().setItem(52, this.button("editor.buttons.save", this.player, Map.of()));
        this.getInventory().setItem(53, this.button("editor.buttons.delete", this.player, Map.of()));
    }

    private ItemStack entryItem(Object entry, boolean rewardSide) {
        int amount;
        String value;
        String type;
        ItemStack sample = rewardSide ? this.plugin.trades().sample((TradeReward)entry) : this.plugin.trades().sample((TradeCost)entry);
        String path = rewardSide ? "editor.reward-entry" : "editor.cost-entry";
        HashMap<String, String> ph = new HashMap<String, String>(this.placeholders());
        if (rewardSide) {
            TradeReward reward = (TradeReward)entry;
            type = reward.getType().name();
            value = this.plugin.trades().describeReward(reward);
            amount = reward.getAmount();
        } else {
            TradeCost cost = (TradeCost)entry;
            type = cost.getType().name();
            value = this.plugin.trades().describeCost(cost);
            amount = cost.getAmount();
        }
        ph.put("type", type);
        ph.put("value", value);
        ItemStack item = sample == null ? this.fallbackItem(entry, rewardSide) : sample.clone();
        item.setAmount(Math.max(1, Math.min(64, amount)));
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }
        ArrayList<Component> lore = new ArrayList<Component>();
        Component name = this.plugin.gui().component(path + ".name", ph, this.player);
        if (!Items.hasCustomName(item)) {
            String itemName = Items.nameCodes(item);
            meta.displayName(itemName.isBlank() ? name : Text.parseMenu(itemName));
        } else {
            meta.displayName(Text.menu(meta.displayName()));
            lore.add(name);
        }
        if (meta.lore() != null) {
            lore.addAll(Text.menu(meta.lore()));
        }
        lore.addAll(this.plugin.gui().components(path + ".lore", ph, this.player));
        meta.lore(lore);
        item.setItemMeta(meta);
        return item;
    }

    private ItemStack fallbackItem(Object entry, boolean rewardSide) {
        String id;
        String string = id = rewardSide ? ((TradeReward)entry).getId() : ((TradeCost)entry).getId();
        if (id == null || id.isBlank()) {
            return new ItemStack(Material.PAPER);
        }
        ItemStack item = new ItemStack(Material.PAPER);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Text.parseMenu(TradeManager.pretty(id)));
            item.setItemMeta(meta);
        }
        return item;
    }

    @Override
    public void handleDrag(InventoryDragEvent event) {
        ItemStack stack;
        ArrayList<Integer> rewardSlots = new ArrayList<Integer>();
        ArrayList<Integer> costSlots = new ArrayList<Integer>();
        for (Integer raw : event.getRawSlots()) {
            if (raw >= 19 && raw < 26) {
                rewardSlots.add(raw);
                continue;
            }
            if (raw < 28 || raw >= 35) continue;
            costSlots.add(raw);
        }
        if (rewardSlots.isEmpty() && costSlots.isEmpty()) {
            if (event.getRawSlots().stream().noneMatch(slot -> slot < 54)) {
                return;
            }
            event.setCancelled(true);
            return;
        }
        event.setCancelled(true);
        Map planned = event.getNewItems();
        boolean changed = false;
        for (Integer raw : rewardSlots) {
            stack = (ItemStack)planned.get(raw);
            if (stack == null || stack.getType().isAir()) continue;
            changed |= this.applyReward(raw - 19, stack);
        }
        for (Integer raw : costSlots) {
            stack = (ItemStack)planned.get(raw);
            if (stack == null || stack.getType().isAir()) continue;
            changed |= this.applyCost(raw - 28, stack);
        }
        if (changed) {
            this.saveQuiet();
            this.refresh();
        }
    }

    private boolean applyReward(int index, ItemStack stack) {
        List<TradeReward> rewards = this.trade.getRewards();
        if (index < rewards.size()) {
            TradeReward reward = rewards.get(index);
            reward.setAmount(Math.max(1, stack.getAmount()));
            if (reward.getType() == TradeReward.Type.ITEM) {
                reward.setItem(stack);
                return true;
            }
            if (reward.getType() == TradeReward.Type.MONEY || reward.getType() == TradeReward.Type.COMMAND || reward.getType() == TradeReward.Type.EXPERIENCE) {
                reward.setType(TradeReward.Type.ITEM);
                reward.setItem(stack);
                return true;
            }
            reward.setItem(stack);
            return true;
        }
        if (index > rewards.size()) {
            return false;
        }
        TradeReward created = TradeReward.of(TradeReward.Type.ITEM);
        created.setItem(stack);
        created.setAmount(Math.max(1, stack.getAmount()));
        rewards.add(created);
        return true;
    }

    private boolean applyCost(int index, ItemStack stack) {
        List<TradeCost> costs = this.trade.getCosts();
        if (index < costs.size()) {
            TradeCost cost = costs.get(index);
            cost.setAmount(Math.max(1, stack.getAmount()));
            if (cost.getType() == TradeCost.Type.MONEY || cost.getType() == TradeCost.Type.EXPERIENCE) {
                cost.setType(TradeCost.Type.ITEM);
            }
            cost.setItem(stack);
            return true;
        }
        if (index > costs.size()) {
            return false;
        }
        TradeCost created = TradeCost.of(TradeCost.Type.ITEM);
        created.setItem(stack);
        created.setAmount(Math.max(1, stack.getAmount()));
        costs.add(created);
        return true;
    }

    @Override
    public void handleClick(InventoryClickEvent event) {
        boolean hasCursor;
        int slot = event.getRawSlot();
        ItemStack cursor = event.getCursor();
        boolean bl = hasCursor = cursor != null && !cursor.getType().isAir();
        if (slot == 4) {
            this.promptText("prompt-display-name", input -> {
                this.trade.setName(input.equalsIgnoreCase("none") ? "" : input);
                this.saveQuiet();
            });
            return;
        }
        if (slot == 45) {
            this.next(new EditorListMenu(this.plugin, this.player));
            return;
        }
        if (slot == 53) {
            this.plugin.trades().remove(this.trade.getId());
            this.plugin.trades().save();
            this.message("editor-deleted", "{id}", this.trade.getId());
            this.next(new EditorListMenu(this.plugin, this.player));
            return;
        }
        if (slot == 52) {
            if (this.trade.getCosts().isEmpty()) {
                this.message("editor-no-costs", new String[0]);
                return;
            }
            if (this.trade.getRewards().isEmpty()) {
                this.message("editor-no-rewards", new String[0]);
                return;
            }
            this.saveQuiet();
            this.message("editor-saved", "{id}", this.trade.getId());
            return;
        }
        if (slot == 51) {
            this.trade.setEnabled(!this.trade.isEnabled());
            this.saveQuiet();
            this.refresh();
            return;
        }
        if (slot == 46) {
            this.promptText("prompt-permission", input -> {
                this.trade.setPermission(input.equalsIgnoreCase("none") ? "" : input);
                this.saveQuiet();
            });
            return;
        }
        if (slot == 47) {
            this.promptNumber("prompt-cooldown", value -> this.trade.setCooldownSeconds(value));
            return;
        }
        if (slot == 48) {
            this.promptNumber("prompt-max-uses", value -> this.trade.setMaxUses(value));
            return;
        }
        if (slot == 49) {
            this.promptText("prompt-category", input -> {
                this.trade.setCategory((String)input);
                this.saveQuiet();
            });
            return;
        }
        if (slot == 50) {
            this.promptNumber("prompt-order", value -> this.trade.setSlot(value));
            return;
        }
        if (slot == 26) {
            if (hasCursor) {
                this.applyReward(this.trade.getRewards().size(), cursor);
                this.saveQuiet();
                this.refresh();
            } else {
                this.promptText("syntax-reward", input -> {
                    try {
                        this.trade.getRewards().add(EditorInput.parseReward(input));
                        this.saveQuiet();
                    }
                    catch (IllegalArgumentException ex) {
                        this.message("input-invalid", new String[0]);
                    }
                });
            }
            return;
        }
        if (slot == 35) {
            if (hasCursor) {
                this.applyCost(this.trade.getCosts().size(), cursor);
                this.saveQuiet();
                this.refresh();
            } else {
                this.promptText("syntax-cost", input -> {
                    try {
                        this.trade.getCosts().add(EditorInput.parseCost(input));
                        this.saveQuiet();
                    }
                    catch (IllegalArgumentException ex) {
                        this.message("input-invalid", new String[0]);
                    }
                });
            }
            return;
        }
        if (slot >= 19 && slot < 26) {
            this.handleRewardSlot(event, slot - 19, hasCursor);
            return;
        }
        if (slot >= 28 && slot < 35) {
            this.handleCostSlot(event, slot - 28, hasCursor);
        }
    }

    private void handleRewardSlot(InventoryClickEvent event, int index, boolean hasCursor) {
        List<TradeReward> rewards = this.trade.getRewards();
        if (hasCursor) {
            if (index > rewards.size()) {
                return;
            }
            this.applyReward(index, event.getCursor());
            this.saveQuiet();
            this.refresh();
            return;
        }
        if (index >= rewards.size()) {
            return;
        }
        TradeReward reward = rewards.get(index);
        if (event.getClick() == ClickType.MIDDLE || this.isValueDriven(reward.getType().name(), event)) {
            this.promptRewardValue(index);
            return;
        }
        if (event.isShiftClick() && event.isRightClick()) {
            rewards.remove(index);
            this.saveQuiet();
            this.refresh();
            return;
        }
        int delta = event.isRightClick() ? -1 : (event.isShiftClick() ? 8 : 1);
        reward.setAmount(Math.max(1, reward.getAmount() + delta));
        this.saveQuiet();
        this.refresh();
    }

    private void handleCostSlot(InventoryClickEvent event, int index, boolean hasCursor) {
        List<TradeCost> costs = this.trade.getCosts();
        if (hasCursor) {
            if (index > costs.size()) {
                return;
            }
            this.applyCost(index, event.getCursor());
            this.saveQuiet();
            this.refresh();
            return;
        }
        if (index >= costs.size()) {
            return;
        }
        TradeCost cost = costs.get(index);
        if (event.getClick() == ClickType.MIDDLE || this.isValueDriven(cost.getType().name(), event)) {
            this.promptCostValue(index);
            return;
        }
        if (event.isShiftClick() && event.isRightClick()) {
            costs.remove(index);
            this.saveQuiet();
            this.refresh();
            return;
        }
        int delta = event.isRightClick() ? -1 : (event.isShiftClick() ? 8 : 1);
        cost.setAmount(Math.max(1, cost.getAmount() + delta));
        this.saveQuiet();
        this.refresh();
    }

    private boolean isValueDriven(String type, InventoryClickEvent event) {
        return switch (type) {
            case "MONEY", "COMMAND" -> {
                if (event.getClick() == ClickType.LEFT || event.getClick() == ClickType.RIGHT) {
                    yield true;
                }
                yield false;
            }
            case "ORAXEN", "ECOITEM", "ECOARMOR", "CRATE_KEY" -> {
                if (event.getClick() == ClickType.LEFT || event.getClick() == ClickType.RIGHT) {
                    yield true;
                }
                yield false;
            }
            default -> false;
        };
    }

    private void promptRewardValue(int index) {
        if (index >= this.trade.getRewards().size()) {
            return;
        }
        TradeReward reward = this.trade.getRewards().get(index);
        switch (reward.getType()) {
            case MONEY: {
                this.promptText("prompt-money", input -> {
                    try {
                        reward.setMoney(EditorInput.parseMoney(input));
                        this.saveQuiet();
                    }
                    catch (IllegalArgumentException ex) {
                        this.message("input-invalid-number", new String[0]);
                    }
                });
                break;
            }
            case COMMAND: {
                this.promptText("prompt-command", input -> {
                    reward.setCommand((String)input);
                    this.saveQuiet();
                });
                break;
            }
            case EXPERIENCE: 
            case ITEM: {
                this.promptNumber("prompt-amount", value -> reward.setAmount(value));
                break;
            }
            default: {
                this.promptText("prompt-id", input -> {
                    reward.setId(input.trim());
                    this.saveQuiet();
                });
            }
        }
    }

    private void promptCostValue(int index) {
        if (index >= this.trade.getCosts().size()) {
            return;
        }
        TradeCost cost = this.trade.getCosts().get(index);
        switch (cost.getType()) {
            case MONEY: {
                this.promptText("prompt-money", input -> {
                    try {
                        cost.setMoney(EditorInput.parseMoney(input));
                        this.saveQuiet();
                    }
                    catch (IllegalArgumentException ex) {
                        this.message("input-invalid-number", new String[0]);
                    }
                });
                break;
            }
            case EXPERIENCE: 
            case ITEM: {
                this.promptNumber("prompt-amount", value -> cost.setAmount(value));
                break;
            }
            default: {
                this.promptText("prompt-id", input -> {
                    cost.setId(input.trim());
                    this.saveQuiet();
                });
            }
        }
    }

    private void promptText(String langKey, Consumer<String> consumer) {
        this.plugin.chatInput().request(this.player, this.plugin.messages().get(langKey, new String[0]), input -> {
            consumer.accept((String)input);
            this.reopen();
        }, this::reopen);
    }

    private void promptNumber(String langKey, IntConsumer consumer) {
        this.plugin.chatInput().request(this.player, this.plugin.messages().get(langKey, new String[0]), input -> {
            try {
                consumer.accept(EditorInput.parseInt(input));
            }
            catch (IllegalArgumentException ex) {
                this.message("input-invalid-number", new String[0]);
            }
            this.reopen();
        }, this::reopen);
    }
}

