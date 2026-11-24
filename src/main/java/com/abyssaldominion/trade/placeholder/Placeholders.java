/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 */
package com.abyssaldominion.trade.placeholder;

import com.abyssaldominion.trade.AbyssalTradePlugin;
import com.abyssaldominion.trade.trade.Trade;
import com.abyssaldominion.trade.util.Items;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class Placeholders {
    private static final Pattern TOKEN = Pattern.compile("%(?:abyssaldominion|abbysaldominion|adt)_([a-zA-Z0-9_\\-:]+)%");
    private final AbyssalTradePlugin plugin;

    public Placeholders(AbyssalTradePlugin plugin) {
        this.plugin = plugin;
    }

    public String apply(Player player, String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        String internal = this.applyInternal(player, text);
        return this.plugin.papi().apply(player, internal);
    }

    public String applyInternal(Player player, String text) {
        Matcher matcher = TOKEN.matcher(text);
        StringBuilder builder = new StringBuilder();
        while (matcher.find()) {
            matcher.appendReplacement(builder, Matcher.quoteReplacement(this.resolve(player, matcher.group(1))));
        }
        matcher.appendTail(builder);
        return builder.toString();
    }

    public String resolve(Player player, String params) {
        String field;
        String key;
        if (params == null || params.isBlank()) {
            return "";
        }
        switch (key = params.toLowerCase(Locale.ROOT)) {
            case "trades_total": {
                return String.valueOf(this.plugin.trades().browse().size());
            }
            case "trades_all": {
                return String.valueOf(this.plugin.trades().all().size());
            }
            case "balance": {
                return this.plugin.economy().available() && player != null ? this.plugin.economy().rawFormat(this.plugin.economy().balance((OfflinePlayer)player)) : "0";
            }
            case "version": {
                return this.plugin.getPluginMeta().getVersion();
            }
        }
        if (!key.startsWith("trade_") || player == null) {
            return "";
        }
        String rest = params.substring("trade_".length());
        int split = rest.lastIndexOf(95);
        if (split <= 0) {
            return "";
        }
        Trade trade = this.plugin.trades().get(rest.substring(0, split));
        if (trade == null) {
            return "";
        }
        return switch (field = rest.substring(split + 1).toLowerCase(Locale.ROOT)) {
            case "name" -> trade.displayName();
            case "cost" -> this.plugin.trades().formatCosts(trade);
            case "reward" -> this.plugin.trades().formatRewards(trade);
            case "permission" -> trade.getPermission();
            case "category" -> trade.getCategory();
            case "enabled" -> {
                if (trade.isEnabled()) {
                    yield "yes";
                }
                yield "no";
            }
            case "affordable" -> {
                if (this.plugin.trades().canAffordAll(player, trade)) {
                    yield "yes";
                }
                yield "no";
            }
            case "can_use" -> {
                if (this.plugin.trades().canUse(player, trade)) {
                    yield "yes";
                }
                yield "no";
            }
            case "cooldown" -> String.valueOf((this.plugin.trades().cooldownRemaining(player, trade) + 999L) / 1000L);
            case "uses" -> String.valueOf(this.plugin.playerData().get(player).uses(trade.getId()));
            case "limit" -> String.valueOf(trade.getMaxUses());
            case "id" -> trade.getId();
            case "icon" -> {
                ItemStack item = this.plugin.trades().tradeIcon(trade);
                yield Items.name(item);
            }
            default -> "";
        };
    }
}

