/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  me.clip.placeholderapi.PlaceholderAPI
 *  org.bukkit.Bukkit
 *  org.bukkit.entity.Player
 *  org.bukkit.plugin.java.JavaPlugin
 */
package com.abyssaldominion.trade.hooks;

import java.lang.reflect.Method;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class PapiHook {
    private final JavaPlugin plugin;
    private Object expansion;
    private boolean registered;

    public PapiHook(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean available() {
        return this.registered;
    }

    public void register(Object placeholderExpansion) {
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") == null) {
            return;
        }
        try {
            this.expansion = placeholderExpansion;
            Method register = this.expansion.getClass().getMethod("register", new Class[0]);
            register.invoke(this.expansion, new Object[0]);
            this.registered = true;
            this.plugin.getLogger().info("Registered PlaceholderAPI expansion 'abyssaldominion'.");
        }
        catch (Throwable ex) {
            this.plugin.getLogger().warning("Could not register the PlaceholderAPI expansion: " + ex.getMessage());
        }
    }

    public String apply(Player player, String text) {
        if (!this.registered || player == null || text == null || text.indexOf(37) < 0) {
            return text;
        }
        try {
            return PlaceholderAPI.setPlaceholders((Player)player, (String)text);
        }
        catch (Throwable ignored) {
            return text;
        }
    }
}

