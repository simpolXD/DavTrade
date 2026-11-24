/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.milkbowl.vault.economy.Economy
 *  net.milkbowl.vault.economy.EconomyResponse
 *  org.bukkit.Bukkit
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.plugin.RegisteredServiceProvider
 *  org.bukkit.plugin.java.JavaPlugin
 */
package com.abyssaldominion.trade.hooks;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

public final class EconomyHook {
    private final JavaPlugin plugin;
    private Economy economy;
    private DecimalFormat format;
    private String symbol;

    public EconomyHook(JavaPlugin plugin) {
        this.plugin = plugin;
        this.reloadFormat();
        this.setup();
    }

    public void setup() {
        this.economy = null;
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
            return;
        }
        try {
            RegisteredServiceProvider provider = Bukkit.getServicesManager().getRegistration(Economy.class);
            if (provider != null) {
                this.economy = (Economy)provider.getProvider();
            }
        }
        catch (Throwable ignored) {
            this.economy = null;
        }
    }

    public void reloadFormat() {
        String pattern = this.plugin.getConfig().getString("economy.money-format", "#,###.##");
        this.symbol = this.plugin.getConfig().getString("economy.currency-symbol", "$");
        try {
            this.format = new DecimalFormat(pattern, DecimalFormatSymbols.getInstance(Locale.US));
        }
        catch (IllegalArgumentException ex) {
            this.format = new DecimalFormat("#,###.##", DecimalFormatSymbols.getInstance(Locale.US));
        }
    }

    public boolean available() {
        return this.economy != null;
    }

    public double balance(OfflinePlayer player) {
        return this.economy == null ? 0.0 : this.economy.getBalance(player);
    }

    public boolean withdraw(OfflinePlayer player, double amount) {
        if (this.economy == null || amount <= 0.0) {
            return amount <= 0.0;
        }
        EconomyResponse response = this.economy.withdrawPlayer(player, amount);
        return response.transactionSuccess();
    }

    public boolean deposit(OfflinePlayer player, double amount) {
        if (this.economy == null || amount <= 0.0) {
            return amount <= 0.0;
        }
        EconomyResponse response = this.economy.depositPlayer(player, amount);
        return response.transactionSuccess();
    }

    public String format(double amount) {
        return this.symbol + this.format.format(amount);
    }

    public String rawFormat(double amount) {
        return this.format.format(amount);
    }
}

