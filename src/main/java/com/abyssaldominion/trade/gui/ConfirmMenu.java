/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.kyori.adventure.text.Component
 *  org.bukkit.Material
 *  org.bukkit.entity.Player
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 */
package com.abyssaldominion.trade.gui;

import com.abyssaldominion.trade.AbyssalTradePlugin;
import com.abyssaldominion.trade.gui.Menu;
import com.abyssaldominion.trade.gui.TradeMenu;
import com.abyssaldominion.trade.trade.Trade;
import com.abyssaldominion.trade.trade.TradeCost;
import com.abyssaldominion.trade.trade.TradeReward;
import com.abyssaldominion.trade.util.Items;
import com.abyssaldominion.trade.util.Text;
import java.util.ArrayList;
import java.util.Map;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class ConfirmMenu
extends Menu {
    private final Trade trade;

    public ConfirmMenu(AbyssalTradePlugin plugin, Player player, Trade trade) {
        super(plugin, player);
        this.trade = trade;
    }

    @Override
    public String title() {
        return this.plugin.gui().raw("confirm-menu.title", "Confirm trade");
    }

    @Override
    public int size() {
        return 27;
    }

    @Override
    public void build() {
        this.fill();
        Map<String, String> ph = this.plugin.trades().placeholders(this.trade, this.player);
        this.getInventory().setItem(11, this.preview(this.costPreview(), "confirm-menu.cost", ph));
        this.getInventory().setItem(13, this.button("confirm-menu.arrow", this.player, Map.of()));
        this.getInventory().setItem(15, this.preview(this.rewardPreview(), "confirm-menu.reward", ph));
        this.getInventory().setItem(22, this.button("confirm-menu.confirm", this.player, ph));
        this.getInventory().setItem(26, this.button("confirm-menu.cancel", this.player, Map.of()));
    }

    private ItemStack costPreview() {
        if (!this.trade.getCosts().isEmpty()) {
            TradeCost cost = this.trade.getCosts().get(0);
            ItemStack sample = this.plugin.trades().sample(cost);
            if (sample != null) {
                return sample;
            }
        }
        return new ItemStack(Material.GOLD_INGOT);
    }

    private ItemStack rewardPreview() {
        if (!this.trade.getRewards().isEmpty()) {
            TradeReward reward = this.trade.getRewards().get(0);
            ItemStack sample = this.plugin.trades().sample(reward);
            if (sample != null) {
                return sample;
            }
        }
        return new ItemStack(Material.CHEST);
    }

    private ItemStack preview(ItemStack sample, String path, Map<String, String> ph) {
        ItemStack item = sample.clone();
        item.setAmount(1);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }
        ArrayList<Component> lore = new ArrayList<Component>();
        Component label = this.plugin.gui().component(path + ".name", ph, this.player);
        if (!Items.hasCustomName(item)) {
            meta.displayName(label);
        } else {
            meta.displayName(Text.menu(meta.displayName()));
            lore.add(label);
        }
        if (meta.lore() != null) {
            lore.addAll(Text.menu(meta.lore()));
        }
        lore.addAll(this.plugin.gui().components(path + ".lore", ph, this.player));
        meta.lore(lore);
        item.setItemMeta(meta);
        return item;
    }

    @Override
    public void handleClick(InventoryClickEvent event) {
        this.plugin.playSound(this.player, "click");
        int slot = event.getRawSlot();
        if (slot == 22) {
            this.plugin.trades().executeDeferred(this.player, this.trade, () -> {
                if (this.plugin.getConfig().getBoolean("trade.close-after-trade", false)) {
                    this.player.closeInventory();
                } else {
                    new TradeMenu(this.plugin, this.player).open();
                }
            });
            return;
        }
        if (slot == 26) {
            this.next(new TradeMenu(this.plugin, this.player));
        }
    }
}

