/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.kyori.adventure.text.Component
 *  org.bukkit.entity.Player
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 */
package com.abyssaldominion.trade.gui;

import com.abyssaldominion.trade.AbyssalTradePlugin;
import com.abyssaldominion.trade.gui.Menu;
import com.abyssaldominion.trade.gui.TradeEditorMenu;
import com.abyssaldominion.trade.trade.Trade;
import com.abyssaldominion.trade.util.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class EditorListMenu
extends Menu {
    private static final int MAX_TRADES = 45;

    public EditorListMenu(AbyssalTradePlugin plugin, Player player) {
        super(plugin, player);
    }

    @Override
    public String title() {
        return this.plugin.gui().raw("editor.list-title", "Trade editor");
    }

    @Override
    public int size() {
        return 54;
    }

    @Override
    public void build() {
        this.fill();
        List<Trade> trades = this.plugin.trades().sorted();
        for (int i = 0; i < Math.min(45, trades.size()); ++i) {
            Trade trade = trades.get(i);
            ItemStack item = this.plugin.trades().display(trade, this.player);
            Map<String, String> ph = this.plugin.trades().placeholders(trade, this.player);
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
                ArrayList<Component> lore = new ArrayList<Component>();
                if (meta.lore() != null) {
                    lore.addAll(Text.menu(meta.lore()));
                }
                lore.addAll(this.plugin.gui().components("editor.list-item-lore", ph, this.player));
                meta.lore(lore);
                item.setItemMeta(meta);
            }
            this.getInventory().setItem(i, item);
        }
        this.getInventory().setItem(45, this.button("editor.back", this.player, Map.of()));
        this.getInventory().setItem(48, this.button("editor.reload", this.player, Map.of()));
        this.getInventory().setItem(49, this.button("editor.create", this.player, Map.of()));
        this.getInventory().setItem(53, this.button("editor.close", this.player, Map.of()));
    }

    @Override
    public void handleClick(InventoryClickEvent event) {
        this.plugin.playSound(this.player, "click");
        int slot = event.getRawSlot();
        if (slot == 45) {
            this.back();
            return;
        }
        if (slot == 53) {
            this.player.closeInventory();
            return;
        }
        if (slot == 48) {
            this.plugin.reloadEverything();
            this.message("reload-success", "{trades}", String.valueOf(this.plugin.trades().all().size()));
            this.refresh();
            return;
        }
        if (slot == 49) {
            if (!this.player.hasPermission("abyssaldominion.admin.create")) {
                this.message("no-permission", new String[0]);
                return;
            }
            this.plugin.chatInput().request(this.player, this.plugin.messages().get("prompt-new-id", new String[0]), input -> {
                String id = input.trim().toLowerCase();
                if (!id.matches("[a-z0-9_-]{2,32}")) {
                    this.message("editor-id-invalid", new String[0]);
                    this.next(new EditorListMenu(this.plugin, this.player));
                    return;
                }
                if (this.plugin.trades().exists(id)) {
                    this.message("editor-id-taken", new String[0]);
                    this.next(new EditorListMenu(this.plugin, this.player));
                    return;
                }
                Trade trade = new Trade(id);
                trade.setCooldownSeconds(this.plugin.getConfig().getInt("limits.default-cooldown-seconds", 0));
                trade.setMaxUses(this.plugin.getConfig().getInt("limits.default-max-uses", 0));
                trade.setPermission("abyssaldominion.trade." + id);
                this.plugin.trades().put(trade);
                this.plugin.trades().save();
                this.message("editor-created", "{id}", id);
                this.next(new TradeEditorMenu(this.plugin, this.player, trade));
            }, () -> this.next(new EditorListMenu(this.plugin, this.player)));
            return;
        }
        if (slot < 0 || slot >= 45) {
            return;
        }
        List<Trade> trades = this.plugin.trades().sorted();
        if (slot >= trades.size()) {
            return;
        }
        Trade trade = trades.get(slot);
        if (event.isShiftClick() && event.isRightClick()) {
            if (!this.player.hasPermission("abyssaldominion.admin.delete")) {
                this.message("no-permission", new String[0]);
                return;
            }
            this.plugin.trades().remove(trade.getId());
            this.plugin.trades().save();
            this.message("editor-deleted", "{id}", trade.getId());
            this.refresh();
            return;
        }
        if (!this.player.hasPermission("abyssaldominion.admin.edit")) {
            this.message("no-permission", new String[0]);
            return;
        }
        this.next(new TradeEditorMenu(this.plugin, this.player, trade));
    }
}

