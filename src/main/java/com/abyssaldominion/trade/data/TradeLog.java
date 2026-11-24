/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 */
package com.abyssaldominion.trade.data;

import com.abyssaldominion.trade.AbyssalTradePlugin;
import com.abyssaldominion.trade.trade.Trade;
import com.abyssaldominion.trade.trade.TradeManager;
import com.abyssaldominion.trade.util.Text;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.entity.Player;

public final class TradeLog {
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final AbyssalTradePlugin plugin;
    private final File file;

    public TradeLog(AbyssalTradePlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), plugin.getConfig().getString("trade-log.file", "trade-log.txt"));
    }

    public File file() {
        return this.file;
    }

    public void record(Player player, Trade trade, TradeManager.Outcome outcome) {
        if (!this.plugin.getConfig().getBoolean("trade-log.enabled", true)) {
            return;
        }
        String line = "[" + LocalDateTime.now().format(STAMP) + "] player=" + player.getName() + " uuid=" + String.valueOf(player.getUniqueId()) + " trade=" + trade.getId() + " result=" + String.valueOf((Object)outcome.result()) + " cost=[" + Text.strip(this.plugin.trades().formatCosts(trade)) + "] reward=[" + Text.strip(this.plugin.trades().formatRewards(trade)) + "]" + (outcome.dropped() ? " dropped=true" : "");
        this.append(line);
    }

    public void append(String line) {
        try {
            if (!this.plugin.getDataFolder().exists() && !this.plugin.getDataFolder().mkdirs()) {
                this.plugin.getLogger().warning("Could not create the plugin data folder.");
                return;
            }
            Files.writeString(this.file.toPath(), (CharSequence)(line + System.lineSeparator()), StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        }
        catch (IOException ex) {
            this.plugin.getLogger().warning("Could not write the trade log: " + ex.getMessage());
        }
    }

    public List<String> tail(int amount) {
        ArrayList<String> out = new ArrayList<String>();
        if (!this.file.isFile()) {
            return out;
        }
        try {
            List<String> all = Files.readAllLines(this.file.toPath(), StandardCharsets.UTF_8);
            int from = Math.max(0, all.size() - Math.max(1, amount));
            out.addAll(all.subList(from, all.size()));
        }
        catch (IOException ex) {
            this.plugin.getLogger().warning("Could not read the trade log: " + ex.getMessage());
        }
        return out;
    }

    public int lines() {
        if (!this.file.isFile()) {
            return 0;
        }
        try {
            return Files.readAllLines(this.file.toPath(), StandardCharsets.UTF_8).size();
        }
        catch (IOException ex) {
            return 0;
        }
    }
}

