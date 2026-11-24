/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.entity.Player
 *  org.bukkit.event.inventory.InventoryClickEvent
 */
package com.abyssaldominion.trade.gui;

import com.abyssaldominion.trade.AbyssalTradePlugin;
import com.abyssaldominion.trade.gui.ConfirmMenu;
import com.abyssaldominion.trade.gui.Menu;
import com.abyssaldominion.trade.trade.Trade;
import java.util.List;
import java.util.Map;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;

public final class TradeMenu
extends Menu {
    private int page;

    public TradeMenu(AbyssalTradePlugin plugin, Player player) {
        super(plugin, player);
    }

    @Override
    public String title() {
        return this.plugin.gui().raw("trade-menu.title", "Trades");
    }

    @Override
    public int size() {
        int rows = Math.max(3, Math.min(6, this.plugin.gui().intValue("trade-menu.rows", 6)));
        return rows * 9;
    }

    private int perPage() {
        return this.size() - 9;
    }

    private int maxPages(int total) {
        return Math.max(1, (total + this.perPage() - 1) / this.perPage());
    }

    @Override
    public void build() {
        int index;
        this.fill();
        List<Trade> trades = this.plugin.trades().browse();
        int perPage = this.perPage();
        int pages = this.maxPages(trades.size());
        if (this.page > pages - 1) {
            this.page = pages - 1;
        }
        for (int i = 0; i < perPage && (index = this.page * perPage + i) < trades.size(); ++i) {
            this.getInventory().setItem(i, this.plugin.trades().display(trades.get(index), this.player));
        }
        int base = this.size() - 9;
        Map<String, String> pagePh = Map.of("page", String.valueOf(this.page + 1), "pages", String.valueOf(pages));
        this.getInventory().setItem(base, this.button("trade-menu.previous-page", this.player, pagePh));
        this.getInventory().setItem(base + 4, this.button("trade-menu.close", this.player, Map.of()));
        this.getInventory().setItem(base + 8, this.button("trade-menu.next-page", this.player, pagePh));
        if (this.plugin.gui().bool("trade-menu.balance.show", true) && this.plugin.economy().available()) {
            this.getInventory().setItem(base + 2, this.button("trade-menu.balance", this.player, Map.of("balance", this.plugin.economy().format(this.plugin.economy().balance((OfflinePlayer)this.player)))));
        }
    }

    @Override
    public void handleClick(InventoryClickEvent event) {
        this.plugin.playSound(this.player, "click");
        int slot = event.getRawSlot();
        int base = this.size() - 9;
        List<Trade> trades = this.plugin.trades().browse();
        int perPage = this.perPage();
        if (slot == base) {
            if (this.page > 0) {
                --this.page;
                this.refresh();
            }
            return;
        }
        if (slot == base + 4) {
            this.player.closeInventory();
            return;
        }
        if (slot == base + 8) {
            if ((this.page + 1) * perPage < trades.size()) {
                ++this.page;
                this.refresh();
            }
            return;
        }
        if (slot < 0 || slot >= perPage) {
            return;
        }
        int index = this.page * perPage + slot;
        if (index >= trades.size()) {
            return;
        }
        Trade trade = trades.get(index);
        if (!this.plugin.trades().canUse(this.player, trade)) {
            this.message("trade-no-permission", new String[0]);
            this.plugin.playSound(this.player, "fail");
            return;
        }
        if (this.plugin.getConfig().getBoolean("trade.confirm", true)) {
            this.next(new ConfirmMenu(this.plugin, this.player, trade));
            return;
        }
        this.plugin.trades().executeDeferred(this.player, trade, () -> {
            if (this.plugin.getConfig().getBoolean("trade.close-after-trade", false)) {
                this.player.closeInventory();
            } else {
                new TradeMenu(this.plugin, this.player).open();
            }
        });
    }
}

