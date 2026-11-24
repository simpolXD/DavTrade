/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.PluginCommand
 *  org.bukkit.command.TabCompleter
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Listener
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.java.JavaPlugin
 *  org.bukkit.scheduler.BukkitTask
 */
package com.abyssaldominion.trade;

import com.abyssaldominion.trade.chat.ChatInput;
import com.abyssaldominion.trade.command.AdCommand;
import com.abyssaldominion.trade.data.PlayerDataStore;
import com.abyssaldominion.trade.data.TradeLog;
import com.abyssaldominion.trade.gui.GuiConfig;
import com.abyssaldominion.trade.gui.GuiListener;
import com.abyssaldominion.trade.gui.Menu;
import com.abyssaldominion.trade.hooks.EcoHook;
import com.abyssaldominion.trade.hooks.EconomyHook;
import com.abyssaldominion.trade.hooks.OraxenHook;
import com.abyssaldominion.trade.hooks.PapiHook;
import com.abyssaldominion.trade.messages.Messages;
import com.abyssaldominion.trade.placeholder.AdExpansion;
import com.abyssaldominion.trade.placeholder.Placeholders;
import com.abyssaldominion.trade.trade.TradeManager;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

public final class AbyssalTradePlugin
extends JavaPlugin {
    private Messages messages;
    private GuiConfig gui;
    private EconomyHook economy;
    private OraxenHook oraxen;
    private EcoHook eco;
    private PapiHook papi;
    private TradeManager trades;
    private TradeLog tradeLog;
    private PlayerDataStore playerData;
    private Placeholders placeholders;
    private ChatInput chatInput;
    private BukkitTask autoSave;
    private final Map<UUID, Menu> openMenus = new HashMap<UUID, Menu>();

    public void onEnable() {
        if (!this.getDataFolder().exists() && !this.getDataFolder().mkdirs()) {
            this.getLogger().warning("Could not create the plugin data folder.");
        }
        this.saveDefaultConfig();
        if (!new File(this.getDataFolder(), "trades.yml").exists()) {
            this.saveResource("trades.yml", false);
        }
        this.messages = new Messages(this);
        this.gui = new GuiConfig(this);
        this.economy = new EconomyHook(this);
        this.oraxen = new OraxenHook(this);
        this.eco = new EcoHook();
        this.playerData = new PlayerDataStore(this);
        this.playerData.load();
        this.trades = new TradeManager(this);
        this.trades.load();
        this.tradeLog = new TradeLog(this);
        this.placeholders = new Placeholders(this);
        this.chatInput = new ChatInput(this);
        this.papi = new PapiHook(this);
        this.getServer().getPluginManager().registerEvents((Listener)new GuiListener(this), (Plugin)this);
        this.getServer().getPluginManager().registerEvents((Listener)this.chatInput, (Plugin)this);
        AdCommand executor = new AdCommand(this);
        PluginCommand pluginCommand = this.getCommand("abyssaldominion");
        if (pluginCommand != null) {
            pluginCommand.setExecutor((CommandExecutor)executor);
            pluginCommand.setTabCompleter((TabCompleter)executor);
        }
        if (this.getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            this.papi.register((Object)new AdExpansion(this));
        }
        this.autoSave = this.getServer().getScheduler().runTaskTimer((Plugin)this, () -> {
            this.playerData.save();
            this.trades.save();
        }, 6000L, 6000L);
        this.logHooks();
    }

    public void onDisable() {
        if (this.autoSave != null) {
            this.autoSave.cancel();
        }
        if (this.playerData != null) {
            this.playerData.save();
        }
        if (this.trades != null) {
            this.trades.save();
        }
    }

    private void logHooks() {
        this.getLogger().info("Loaded " + this.trades.all().size() + " trade(s).");
        this.getLogger().info("Oraxen hook: " + (this.oraxen.available() ? "active" : (this.oraxen.designsAvailable() ? "yml designs only (API not found)" : "not installed")));
        this.getLogger().info("EcoItems hook: " + (this.eco.itemsAvailable() ? "active" : "not installed"));
        this.getLogger().info("EcoArmor hook: " + (this.eco.armorAvailable() ? "active" : "fallback (eco item ids)"));
        if (!this.economy.available()) {
            this.getLogger().warning("Vault economy not found - MONEY costs and rewards are disabled.");
        }
        if (!this.papi.available()) {
            this.getLogger().info("PlaceholderAPI not found - internal %abyssaldominion_...% placeholders still work.");
        }
    }

    public void reloadEverything() {
        this.reloadConfig();
        this.messages.reload();
        this.gui.reload();
        this.economy.reloadFormat();
        this.economy.setup();
        this.oraxen.clearCache();
        this.eco.clearCache();
        this.trades.load();
        this.tradeLog = new TradeLog(this);
        this.logHooks();
    }

    public void playSound(Player player, String key) {
        String sound = this.getConfig().getString("sounds." + key);
        if (sound == null || sound.isBlank()) {
            return;
        }
        try {
            player.playSound(player.getLocation(), sound, 1.0f, 1.0f);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    public void setOpenMenu(Player player, Menu menu) {
        this.openMenus.put(player.getUniqueId(), menu);
    }

    public Menu getOpenMenu(UUID uuid) {
        return this.openMenus.get(uuid);
    }

    public void clearOpenMenu(UUID uuid) {
        this.openMenus.remove(uuid);
    }

    public Messages messages() {
        return this.messages;
    }

    public GuiConfig gui() {
        return this.gui;
    }

    public EconomyHook economy() {
        return this.economy;
    }

    public OraxenHook oraxen() {
        return this.oraxen;
    }

    public EcoHook eco() {
        return this.eco;
    }

    public PapiHook papi() {
        return this.papi;
    }

    public TradeManager trades() {
        return this.trades;
    }

    public TradeLog tradeLog() {
        return this.tradeLog;
    }

    public PlayerDataStore playerData() {
        return this.playerData;
    }

    public Placeholders placeholders() {
        return this.placeholders;
    }

    public ChatInput chatInput() {
        return this.chatInput;
    }
}

