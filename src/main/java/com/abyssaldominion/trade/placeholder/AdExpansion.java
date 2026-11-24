/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  me.clip.placeholderapi.expansion.PlaceholderExpansion
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.entity.Player
 */
package com.abyssaldominion.trade.placeholder;

import com.abyssaldominion.trade.AbyssalTradePlugin;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

public final class AdExpansion
extends PlaceholderExpansion {
    private final AbyssalTradePlugin plugin;

    public AdExpansion(AbyssalTradePlugin plugin) {
        this.plugin = plugin;
    }

    public String getIdentifier() {
        return "abyssaldominion";
    }

    public String getAuthor() {
        return "AbyssalDominion";
    }

    public String getVersion() {
        return this.plugin.getPluginMeta().getVersion();
    }

    public boolean persist() {
        return true;
    }

    public String onRequest(OfflinePlayer player, String params) {
        Player online = player == null ? null : player.getPlayer();
        return this.plugin.placeholders().resolve(online, params);
    }
}

