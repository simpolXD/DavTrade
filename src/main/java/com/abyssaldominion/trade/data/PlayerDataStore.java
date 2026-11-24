/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.configuration.file.YamlConfiguration
 *  org.bukkit.entity.Player
 */
package com.abyssaldominion.trade.data;

import com.abyssaldominion.trade.AbyssalTradePlugin;
import com.abyssaldominion.trade.data.PlayerData;
import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

public final class PlayerDataStore {
    private final AbyssalTradePlugin plugin;
    private final File file;
    private final Map<UUID, PlayerData> cache = new ConcurrentHashMap<UUID, PlayerData>();

    public PlayerDataStore(AbyssalTradePlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "playerdata.yml");
    }

    public PlayerData get(Player player) {
        return this.cache.computeIfAbsent(player.getUniqueId(), PlayerData::new);
    }

    public PlayerData get(UUID uuid) {
        return this.cache.computeIfAbsent(uuid, PlayerData::new);
    }

    public void load() {
        this.cache.clear();
        if (!this.file.exists()) {
            return;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration((File)this.file);
        ConfigurationSection players = yaml.getConfigurationSection("players");
        if (players == null) {
            return;
        }
        for (String rawUuid : players.getKeys(false)) {
            ConfigurationSection cooldowns;
            UUID uuid;
            try {
                uuid = UUID.fromString(rawUuid);
            }
            catch (IllegalArgumentException ex) {
                continue;
            }
            PlayerData data = new PlayerData(uuid);
            ConfigurationSection uses = players.getConfigurationSection(rawUuid + ".uses");
            if (uses != null) {
                for (String tradeId : uses.getKeys(false)) {
                    data.setUses(tradeId, uses.getInt(tradeId, 0));
                }
            }
            if ((cooldowns = players.getConfigurationSection(rawUuid + ".cooldowns")) != null) {
                for (String tradeId : cooldowns.getKeys(false)) {
                    long until = cooldowns.getLong(tradeId, 0L);
                    long remaining = until - System.currentTimeMillis();
                    if (remaining <= 0L) continue;
                    data.setCooldown(tradeId, (int)Math.ceil((double)remaining / 1000.0));
                }
            }
            this.cache.put(uuid, data);
        }
    }

    public void save() {
        YamlConfiguration yaml = new YamlConfiguration();
        for (PlayerData data : this.cache.values()) {
            String base = "players." + String.valueOf(data.uuid());
            data.usesView().forEach((tradeId, uses) -> {
                if (uses > 0) {
                    yaml.set(base + ".uses." + tradeId, uses);
                }
            });
            data.cooldownsView().forEach((tradeId, until) -> {
                if (until > System.currentTimeMillis()) {
                    yaml.set(base + ".cooldowns." + tradeId, until);
                }
            });
        }
        try {
            if (!this.plugin.getDataFolder().exists() && !this.plugin.getDataFolder().mkdirs()) {
                this.plugin.getLogger().warning("Could not create the plugin data folder.");
            }
            yaml.save(this.file);
        }
        catch (IOException ex) {
            this.plugin.getLogger().warning("Could not save playerdata.yml: " + ex.getMessage());
        }
    }
}

