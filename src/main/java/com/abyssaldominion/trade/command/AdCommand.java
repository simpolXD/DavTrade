/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.TabCompleter
 *  org.bukkit.entity.Player
 */
package com.abyssaldominion.trade.command;

import com.abyssaldominion.trade.AbyssalTradePlugin;
import com.abyssaldominion.trade.gui.ConfirmMenu;
import com.abyssaldominion.trade.gui.EditorListMenu;
import com.abyssaldominion.trade.gui.TradeEditorMenu;
import com.abyssaldominion.trade.gui.TradeMenu;
import com.abyssaldominion.trade.trade.Trade;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public final class AdCommand
implements CommandExecutor,
TabCompleter {
    private final AbyssalTradePlugin plugin;

    public AdCommand(AbyssalTradePlugin plugin) {
        this.plugin = plugin;
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            return this.openMenu(sender);
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "help": {
                this.sendHelp(sender);
                return true;
            }
            case "open": 
            case "menu": {
                if (args.length > 1) {
                    return this.openTrade(sender, args[1]);
                }
                return this.openMenu(sender);
            }
            case "list": {
                this.listTrades(sender);
                return true;
            }
            case "editor": {
                return this.openEditor(sender);
            }
            case "create": {
                return this.create(sender, args);
            }
            case "delete": {
                return this.delete(sender, args);
            }
            case "reload": {
                return this.reload(sender);
            }
            case "logs": 
            case "log": {
                this.sendLogs(sender, args);
                return true;
            }
            case "placeholders": {
                this.sendPlaceholders(sender);
                return true;
            }
        }
        this.sendHelp(sender);
        return true;
    }

    private boolean openMenu(CommandSender sender) {
        if (!(sender instanceof Player)) {
            this.plugin.messages().send(sender, "player-only", new String[0]);
            return true;
        }
        Player player = (Player)sender;
        if (!player.hasPermission("abyssaldominion.use")) {
            this.plugin.messages().send((CommandSender)player, "no-permission", new String[0]);
            return true;
        }
        new TradeMenu(this.plugin, player).open();
        this.plugin.playSound(player, "open");
        return true;
    }

    private boolean openTrade(CommandSender sender, String id) {
        if (!(sender instanceof Player)) {
            this.plugin.messages().send(sender, "player-only", new String[0]);
            return true;
        }
        Player player = (Player)sender;
        Trade trade = this.plugin.trades().get(id);
        if (trade == null) {
            this.plugin.messages().send((CommandSender)player, "unknown-trade", "%id%", id);
            return true;
        }
        if (!this.plugin.trades().canUse(player, trade)) {
            this.plugin.messages().send((CommandSender)player, "trade-no-permission", new String[0]);
            return true;
        }
        if (this.plugin.getConfig().getBoolean("trade.confirm", true)) {
            new ConfirmMenu(this.plugin, player, trade).open();
        } else {
            this.plugin.trades().executeDeferred(player, trade, null);
        }
        return true;
    }

    private void sendLogs(CommandSender sender, String[] args) {
        if (!sender.hasPermission("abyssaldominion.admin.logs") && !sender.hasPermission("abyssaldominion.admin")) {
            this.plugin.messages().send(sender, "no-permission", new String[0]);
            return;
        }
        int amount = this.plugin.getConfig().getInt("trade-log.lines", 20);
        if (args.length > 1) {
            try {
                amount = Integer.parseInt(args[1]);
            }
            catch (NumberFormatException ignored) {
                amount = 20;
            }
        }
        amount = Math.max(1, Math.min(100, amount));
        List<String> lines = this.plugin.tradeLog().tail(amount);
        if (lines.isEmpty()) {
            this.plugin.messages().send(sender, "trade-log-empty", new String[0]);
            return;
        }
        this.plugin.messages().send(sender, "trade-log-header", "%count%", String.valueOf(this.plugin.tradeLog().lines()));
        for (String line : lines) {
            this.plugin.messages().send(sender, "trade-log-line", "%line%", line);
        }
    }

    private boolean openEditor(CommandSender sender) {
        if (!(sender instanceof Player)) {
            this.plugin.messages().send(sender, "player-only", new String[0]);
            return true;
        }
        Player player = (Player)sender;
        if (!player.hasPermission("abyssaldominion.admin.editor") && !player.hasPermission("abyssaldominion.admin")) {
            this.plugin.messages().send((CommandSender)player, "no-permission", new String[0]);
            return true;
        }
        new EditorListMenu(this.plugin, player).open();
        return true;
    }

    private boolean create(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            this.plugin.messages().send(sender, "player-only", new String[0]);
            return true;
        }
        Player player = (Player)sender;
        if (!player.hasPermission("abyssaldominion.admin.create") && !player.hasPermission("abyssaldominion.admin")) {
            this.plugin.messages().send((CommandSender)player, "no-permission", new String[0]);
            return true;
        }
        if (args.length < 2) {
            this.plugin.messages().sendRaw((CommandSender)player, "&eUsage: &f/adtrade create <id>", new String[0]);
            return true;
        }
        String id = args[1].toLowerCase(Locale.ROOT);
        if (!id.matches("[a-z0-9_-]{2,32}")) {
            this.plugin.messages().send((CommandSender)player, "editor-id-invalid", new String[0]);
            return true;
        }
        if (this.plugin.trades().exists(id)) {
            this.plugin.messages().send((CommandSender)player, "editor-id-taken", new String[0]);
            return true;
        }
        Trade trade = new Trade(id);
        trade.setName("&f" + id);
        trade.setPermission("abyssaldominion.trade." + id);
        trade.setCooldownSeconds(this.plugin.getConfig().getInt("limits.default-cooldown-seconds", 0));
        trade.setMaxUses(this.plugin.getConfig().getInt("limits.default-max-uses", 0));
        this.plugin.trades().put(trade);
        this.plugin.trades().save();
        this.plugin.messages().send((CommandSender)player, "editor-created", "%id%", id);
        new TradeEditorMenu(this.plugin, player, trade).open();
        return true;
    }

    private boolean delete(CommandSender sender, String[] args) {
        if (!sender.hasPermission("abyssaldominion.admin.delete") && !sender.hasPermission("abyssaldominion.admin")) {
            this.plugin.messages().send(sender, "no-permission", new String[0]);
            return true;
        }
        if (args.length < 2) {
            this.plugin.messages().sendRaw(sender, "&eUsage: &f/adtrade delete <id>", new String[0]);
            return true;
        }
        Trade trade = this.plugin.trades().get(args[1]);
        if (trade == null) {
            this.plugin.messages().send(sender, "unknown-trade", "%id%", args[1]);
            return true;
        }
        this.plugin.trades().remove(trade.getId());
        this.plugin.trades().save();
        this.plugin.messages().send(sender, "editor-deleted", "%id%", trade.getId());
        return true;
    }

    private boolean reload(CommandSender sender) {
        if (!sender.hasPermission("abyssaldominion.admin.reload") && !sender.hasPermission("abyssaldominion.admin")) {
            this.plugin.messages().send(sender, "no-permission", new String[0]);
            return true;
        }
        try {
            this.plugin.reloadEverything();
            this.plugin.messages().send(sender, "reload-success", "%trades%", String.valueOf(this.plugin.trades().all().size()));
        }
        catch (RuntimeException ex) {
            this.plugin.messages().send(sender, "reload-failed", "%error%", String.valueOf(ex.getMessage()));
        }
        return true;
    }

    private void listTrades(CommandSender sender) {
        if (!sender.hasPermission("abyssaldominion.admin") && !sender.hasPermission("abyssaldominion.admin.edit")) {
            this.plugin.messages().send(sender, "no-permission", new String[0]);
            return;
        }
        this.plugin.messages().sendRaw(sender, "&7Loaded trades: &f" + this.plugin.trades().all().size(), new String[0]);
        for (Trade trade : this.plugin.trades().sorted()) {
            this.plugin.messages().sendRaw(sender, "&8- &f" + trade.getId() + " &7[" + (trade.isEnabled() ? "&aon" : "&coff") + "&7] &7cost: &f" + this.plugin.trades().formatCosts(trade) + " &7reward: &f" + this.plugin.trades().formatRewards(trade), new String[0]);
        }
    }

    private void sendPlaceholders(CommandSender sender) {
        this.plugin.messages().sendRaw(sender, "&bPlaceholders &7(PlaceholderAPI identifier: &fabyssaldominion&7)", new String[0]);
        for (String line : List.of("&f%abyssaldominion_trades_total% &7- number of enabled trades", "&f%abyssaldominion_trades_all% &7- number of all trades", "&f%abyssaldominion_balance% &7- player balance", "&f%abyssaldominion_version% &7- plugin version", "&f%abyssaldominion_trade_<id>_name% &7- display name", "&f%abyssaldominion_trade_<id>_cost% &7- formatted cost", "&f%abyssaldominion_trade_<id>_reward% &7- formatted reward", "&f%abyssaldominion_trade_<id>_affordable% &7- yes / no", "&f%abyssaldominion_trade_<id>_can_use% &7- yes / no", "&f%abyssaldominion_trade_<id>_cooldown% &7- remaining seconds", "&f%abyssaldominion_trade_<id>_uses% &7- player uses", "&f%abyssaldominion_trade_<id>_limit% &7- max uses", "&f%abyssaldominion_trade_<id>_permission% &7- permission node", "&f%abyssaldominion_trade_<id>_category% &7- category", "&f%abyssaldominion_trade_<id>_enabled% &7- yes / no", "&f%abyssaldominion_trade_<id>_icon% &7- icon item name")) {
            this.plugin.messages().sendRaw(sender, line, new String[0]);
        }
    }

    private void sendHelp(CommandSender sender) {
        this.plugin.messages().sendRaw(sender, "&bAbyssalDominionTrade &7- commands", new String[0]);
        this.plugin.messages().sendRaw(sender, "&f/adtrade &7- open the trade menu", new String[0]);
        this.plugin.messages().sendRaw(sender, "&f/adtrade list &7- list every trade", new String[0]);
        this.plugin.messages().sendRaw(sender, "&f/adtrade open <id> &7- open a single trade", new String[0]);
        this.plugin.messages().sendRaw(sender, "&f/adtrade editor &7- open the in-game editor", new String[0]);
        this.plugin.messages().sendRaw(sender, "&f/adtrade create <id> &7- create a trade", new String[0]);
        this.plugin.messages().sendRaw(sender, "&f/adtrade delete <id> &7- delete a trade", new String[0]);
        this.plugin.messages().sendRaw(sender, "&f/adtrade reload &7- reload config and trades", new String[0]);
        this.plugin.messages().sendRaw(sender, "&f/adtrade logs [lines] &7- show the trade history", new String[0]);
        this.plugin.messages().sendRaw(sender, "&f/adtrade placeholders &7- list placeholders", new String[0]);
    }

    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        ArrayList<String> options = new ArrayList<String>();
        if (args.length == 1) {
            for (String sub : List.of("open", "list", "editor", "create", "delete", "reload", "logs", "placeholders", "help")) {
                if (!sub.startsWith(args[0].toLowerCase(Locale.ROOT))) continue;
                options.add(sub);
            }
            return options;
        }
        if (args.length == 2 && (args[0].equalsIgnoreCase("open") || args[0].equalsIgnoreCase("delete"))) {
            for (Trade trade : this.plugin.trades().sorted()) {
                if (!trade.getId().toLowerCase(Locale.ROOT).startsWith(args[1].toLowerCase(Locale.ROOT))) continue;
                options.add(trade.getId());
            }
        }
        return options;
    }
}

