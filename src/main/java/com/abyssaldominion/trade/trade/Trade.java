/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.configuration.file.YamlConfiguration
 *  org.bukkit.inventory.ItemStack
 */
package com.abyssaldominion.trade.trade;

import com.abyssaldominion.trade.trade.TradeCost;
import com.abyssaldominion.trade.trade.TradeReward;
import com.abyssaldominion.trade.util.ItemSerializer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;

public final class Trade {
    private String id;
    private String name = "";
    private boolean enabled = true;
    private String category = "General";
    private int slot = 100;
    private String permission = "";
    private int cooldownSeconds;
    private int maxUses;
    private ItemStack icon;
    private final List<String> lore = new ArrayList<String>();
    private final List<TradeCost> costs = new ArrayList<TradeCost>();
    private final List<TradeReward> rewards = new ArrayList<TradeReward>();

    public Trade(String id) {
        this.id = id;
    }

    public static Trade fromSection(String id, ConfigurationSection section) {
        Trade trade = new Trade(id);
        trade.name = section.getString("name", "");
        trade.enabled = section.getBoolean("enabled", true);
        trade.category = section.getString("category", "General");
        trade.slot = section.getInt("slot", 100);
        trade.permission = section.getString("permission", "");
        trade.cooldownSeconds = Math.max(0, section.getInt("cooldown-seconds", 0));
        trade.maxUses = Math.max(0, section.getInt("max-uses", 0));
        trade.icon = ItemSerializer.fromBase64(section.getString("icon"));
        trade.lore.addAll(section.getStringList("lore"));
        for (ConfigurationSection costSection : Trade.entries(section, "costs")) {
            trade.costs.add(TradeCost.fromSection(costSection));
        }
        for (ConfigurationSection rewardSection : Trade.entries(section, "rewards")) {
            trade.rewards.add(TradeReward.fromSection(rewardSection));
        }
        return trade;
    }

    private static List<ConfigurationSection> entries(ConfigurationSection section, String path) {
        ArrayList<ConfigurationSection> out = new ArrayList<ConfigurationSection>();
        if (section.isList(path)) {
            for (Object raw : section.getList(path, List.of())) {
                if (raw instanceof ConfigurationSection) {
                    ConfigurationSection child = (ConfigurationSection)raw;
                    out.add(child);
                    continue;
                }
                if (!(raw instanceof Map)) continue;
                Map<?, ?> map = (Map<?, ?>)raw;
                YamlConfiguration temp = new YamlConfiguration();
                ConfigurationSection child = temp.createSection("entry");
                for (Map.Entry<?, ?> entry : map.entrySet()) {
                    child.set(String.valueOf(entry.getKey()), entry.getValue());
                }
                out.add(child);
            }
            return out;
        }
        ConfigurationSection numbered = section.getConfigurationSection(path);
        if (numbered != null) {
            for (String key : numbered.getKeys(false)) {
                ConfigurationSection child = numbered.getConfigurationSection(key);
                if (child == null) continue;
                out.add(child);
            }
        }
        return out;
    }

    public void write(ConfigurationSection section) {
        section.set("name", (Object)this.name);
        section.set("enabled", (Object)this.enabled);
        section.set("category", (Object)this.category);
        section.set("slot", (Object)this.slot);
        section.set("permission", (Object)(this.permission == null ? "" : this.permission));
        section.set("cooldown-seconds", (Object)this.cooldownSeconds);
        section.set("max-uses", (Object)this.maxUses);
        section.set("icon", this.icon == null ? null : ItemSerializer.toBase64(this.icon));
        section.set("lore", this.lore.isEmpty() ? null : this.lore);
        ArrayList<Map<String, Object>> costMaps = new ArrayList<Map<String, Object>>();
        for (TradeCost cost : this.costs) {
            costMaps.add(cost.toMap());
        }
        section.set("costs", costMaps.isEmpty() ? null : costMaps);
        ArrayList<Map<String, Object>> rewardMaps = new ArrayList<Map<String, Object>>();
        for (TradeReward reward : this.rewards) {
            rewardMaps.add(reward.toMap());
        }
        section.set("rewards", rewardMaps.isEmpty() ? null : rewardMaps);
    }

    public String displayName() {
        return this.name == null || this.name.isBlank() ? this.id : this.name;
    }

    public String getId() {
        return this.id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getCategory() {
        return this.category == null ? "General" : this.category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getSlot() {
        return this.slot;
    }

    public void setSlot(int slot) {
        this.slot = slot;
    }

    public String getPermission() {
        return this.permission == null ? "" : this.permission;
    }

    public void setPermission(String permission) {
        this.permission = permission;
    }

    public int getCooldownSeconds() {
        return Math.max(0, this.cooldownSeconds);
    }

    public void setCooldownSeconds(int cooldownSeconds) {
        this.cooldownSeconds = Math.max(0, cooldownSeconds);
    }

    public int getMaxUses() {
        return Math.max(0, this.maxUses);
    }

    public void setMaxUses(int maxUses) {
        this.maxUses = Math.max(0, maxUses);
    }

    public ItemStack getIcon() {
        return this.icon;
    }

    public void setIcon(ItemStack icon) {
        this.icon = icon == null ? null : icon.clone();
    }

    public List<String> getLore() {
        return this.lore;
    }

    public List<TradeCost> getCosts() {
        return this.costs;
    }

    public List<TradeReward> getRewards() {
        return this.rewards;
    }
}

