/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.kyori.adventure.text.Component
 *  org.bukkit.command.CommandSender
 *  org.bukkit.configuration.file.YamlConfiguration
 */
package com.abyssaldominion.trade.messages;

import com.abyssaldominion.trade.AbyssalTradePlugin;
import com.abyssaldominion.trade.util.Text;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;

public final class Messages {
    private static final Map<String, String> DEFAULTS = new HashMap<String, String>();
    private final AbyssalTradePlugin plugin;
    private YamlConfiguration yaml;
    private String prefix = "";

    public Messages(AbyssalTradePlugin plugin) {
        this.plugin = plugin;
        this.reload();
    }

    public void reload() {
        File file = new File(this.plugin.getDataFolder(), "lang.yml");
        if (!file.exists()) {
            this.plugin.saveResource("lang.yml", false);
        }
        this.yaml = YamlConfiguration.loadConfiguration((File)file);
        this.prefix = this.yaml.getString("prefix", DEFAULTS.get("prefix"));
    }

    public String prefix() {
        return this.prefix == null ? "" : this.prefix;
    }

    public String get(String key, String ... replacements) {
        String raw = this.yaml == null ? DEFAULTS.getOrDefault(key, key) : this.yaml.getString(key, DEFAULTS.getOrDefault(key, key));
        return Messages.replace(raw, replacements);
    }

    public Component component(String key, String ... replacements) {
        return Text.parse(this.get(key, replacements));
    }

    public void send(CommandSender sender, String key, String ... replacements) {
        if (sender == null) {
            return;
        }
        sender.sendMessage(Text.parseMenu(this.prefix() + this.get(key, replacements)));
    }

    public void sendRaw(CommandSender sender, String text, String ... replacements) {
        if (sender == null) {
            return;
        }
        sender.sendMessage(Text.parseMenu(this.prefix() + Messages.replace(text, replacements)));
    }

    public static String replace(String input, String ... replacements) {
        if (input == null) {
            return "";
        }
        String out = input;
        int i = 0;
        while (i + 1 < replacements.length) {
            String key = replacements[i];
            String value = replacements[i + 1];
            out = out.replace(key, value);
            if (key.length() > 2 && key.startsWith("{") && key.endsWith("}")) {
                out = out.replace("%" + key.substring(1, key.length() - 1) + "%", value);
            } else if (key.length() > 2 && key.startsWith("%") && key.endsWith("%")) {
                out = out.replace("{" + key.substring(1, key.length() - 1) + "}", value);
            }
            i += 2;
        }
        return out;
    }

    static {
        DEFAULTS.put("prefix", "<gradient:#3be8ff:#1b4fd8><b>Abyssal Dominion</b></gradient> <dark_gray>\u00bb ");
        DEFAULTS.put("no-permission", "<red>You do not have permission to do that.");
        DEFAULTS.put("player-only", "<red>This command can only be used by a player.");
        DEFAULTS.put("unknown-trade", "<red>No trade with the id <white>{id}</white> exists.");
        DEFAULTS.put("trade-disabled", "<red>That trade is currently disabled.");
        DEFAULTS.put("trade-no-permission", "<red>You do not have access to that trade.");
        DEFAULTS.put("trade-cooldown", "<red>This trade is on cooldown for another <white>{time}s</white>.");
        DEFAULTS.put("trade-limit", "<red>You reached the maximum uses for this trade.");
        DEFAULTS.put("cannot-afford", "<red>You cannot afford this trade. <gray>Required: <white>{cost}");
        DEFAULTS.put("trade-success", "<green>Trade complete! <gray>You gave <white>{cost}</white> and received <white>{reward}</white>.");
        DEFAULTS.put("inventory-full", "<yellow>Your inventory was full, so the reward was dropped at your feet.");
        DEFAULTS.put("economy-missing", "<red>Money trades are unavailable: no Vault economy was found.");
        DEFAULTS.put("crate-command-missing", "<red>Crate key rewards are not configured.");
        DEFAULTS.put("reload-success", "<green>Reloaded <white>{trades}</white> trades, config, lang and gui.");
        DEFAULTS.put("reload-failed", "<red>Reload failed: <white>{error}");
        DEFAULTS.put("editor-created", "<green>Created trade <white>{id}</white>. Opening the editor...");
        DEFAULTS.put("editor-deleted", "<red>Deleted trade <white>{id}</white>.");
        DEFAULTS.put("editor-saved", "<green>Saved trade <white>{id}</white>.");
        DEFAULTS.put("editor-name-set", "<green>Display name updated.");
        DEFAULTS.put("editor-trade-missing", "<red>That trade no longer exists.");
        DEFAULTS.put("editor-id-invalid", "<red>Trade ids may only contain letters, numbers, underscores and dashes.");
        DEFAULTS.put("editor-id-taken", "<red>A trade with that id already exists.");
        DEFAULTS.put("editor-no-costs", "<red>A trade needs at least one cost before it can be saved.");
        DEFAULTS.put("editor-no-rewards", "<red>A trade needs at least one reward before it can be saved.");
        DEFAULTS.put("input-prompt", "<yellow>Type in chat: <white>{prompt}</white> <gray>(or type <white>cancel</white> to abort)");
        DEFAULTS.put("input-cancelled", "<gray>Input cancelled.");
        DEFAULTS.put("input-invalid", "<red>That value is not valid.");
        DEFAULTS.put("input-invalid-number", "<red>Please enter a number.");
        DEFAULTS.put("cost-added", "<green>Added cost: <white>{cost}");
        DEFAULTS.put("reward-added", "<green>Added reward: <white>{reward}");
        DEFAULTS.put("syntax-cost", "money:10000 | oraxen:ruby 10 | ecoitem:ruby 10 | ecoarmor:abyssal:helmet 1 | cratekey:adept 1 | exp:30");
        DEFAULTS.put("syntax-reward", "money:10000 | command:give %player% diamond 1 | oraxen:ruby 5 | ecoitem:ruby 5 | ecoarmor:abyssal:helmet 1 | cratekey:adept 1 | exp:30");
        DEFAULTS.put("prompt-display-name", "display name (use < for colours, 'none' to reset)");
        DEFAULTS.put("prompt-permission", "permission node (or 'none')");
        DEFAULTS.put("prompt-cooldown", "cooldown in seconds (0 = none)");
        DEFAULTS.put("prompt-max-uses", "max uses per player (0 = unlimited)");
        DEFAULTS.put("prompt-category", "category name");
        DEFAULTS.put("prompt-order", "menu order (lower shows first)");
        DEFAULTS.put("prompt-new-id", "new trade id (a-z, 0-9, _ and -)");
        DEFAULTS.put("prompt-money", "money amount (e.g. 10000 or 10k)");
        DEFAULTS.put("prompt-command", "command (use %player% for the player)");
        DEFAULTS.put("prompt-id", "new id (e.g. ruby)");
        DEFAULTS.put("prompt-amount", "amount (e.g. 10)");
    }
}

