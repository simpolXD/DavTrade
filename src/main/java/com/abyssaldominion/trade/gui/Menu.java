/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.kyori.adventure.text.Component
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.event.inventory.InventoryCloseEvent
 *  org.bukkit.event.inventory.InventoryDragEvent
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.InventoryHolder
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.plugin.Plugin
 */
package com.abyssaldominion.trade.gui;

import com.abyssaldominion.trade.AbyssalTradePlugin;
import com.abyssaldominion.trade.gui.TradeMenu;
import com.abyssaldominion.trade.util.Text;
import java.util.List;
import java.util.Map;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

public abstract class Menu
implements InventoryHolder {
    protected final AbyssalTradePlugin plugin;
    protected final Player player;
    private Inventory inventory;

    protected Menu(AbyssalTradePlugin plugin, Player player) {
        this.plugin = plugin;
        this.player = player;
    }

    public abstract String title();

    public abstract int size();

    public abstract void build();

    public void open() {
        String resolved = this.plugin.placeholders().apply(this.player, this.title());
        this.inventory = Bukkit.createInventory((InventoryHolder)this, (int)this.size(), (Component)Text.parseMenu(resolved));
        this.build();
        this.plugin.setOpenMenu(this.player, this);
        this.player.openInventory(this.inventory);
    }

    public void refresh() {
        if (this.inventory == null) {
            return;
        }
        this.inventory.clear();
        this.build();
        this.player.updateInventory();
    }

    public void handleClick(InventoryClickEvent event) {
    }

    public boolean allowPlayerInventoryClicks() {
        return false;
    }

    public void handleDrag(InventoryDragEvent event) {
        event.setCancelled(true);
    }

    public void handleClose(InventoryCloseEvent event) {
    }

    public Inventory getInventory() {
        return this.inventory;
    }

    protected ItemStack filler() {
        Material material = this.plugin.gui().material("filler.material", Material.GRAY_STAINED_GLASS_PANE);
        return Menu.make(material, this.plugin.gui().raw("filler.name", " "), List.of());
    }

    protected ItemStack button(String path, Player player, Map<String, String> ph) {
        return this.plugin.gui().button(path, ph == null ? Map.of() : ph, player);
    }

    protected Map<String, String> noPlaceholders() {
        return Map.of();
    }

    protected void fill() {
        ItemStack filler = this.filler();
        for (int i = 0; i < this.size(); ++i) {
            this.getInventory().setItem(i, filler);
        }
    }

    public static ItemStack make(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(Text.parseMenu(name == null ? " " : name));
            meta.lore(Text.parseMenuList(lore == null ? List.of() : lore));
            item.setItemMeta(meta);
        }
        return item;
    }

    public static ItemStack make(Material material, Component name, List<Component> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(name);
            meta.lore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    protected void next(Menu menu) {
        Bukkit.getScheduler().runTask((Plugin)this.plugin, menu::open);
    }

    protected void back() {
        this.next(new TradeMenu(this.plugin, this.player));
    }

    protected void message(String key, String ... replacements) {
        this.plugin.messages().send((CommandSender)this.player, key, replacements);
    }

    protected String msg(String key, String ... replacements) {
        return this.plugin.messages().get(key, replacements);
    }
}

