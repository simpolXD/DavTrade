/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.inventory.ItemStack
 */
package com.abyssaldominion.trade.trade;

import com.abyssaldominion.trade.util.ItemSerializer;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

public final class TradeCost {
    private Type type = Type.ITEM;
    private double money;
    private int amount = 1;
    private String id = "";
    private String armorSlot = "HELMET";
    private ItemStack item;

    public static TradeCost of(Type type) {
        TradeCost cost = new TradeCost();
        cost.type = type;
        return cost;
    }

    public static TradeCost fromSection(ConfigurationSection section) {
        TradeCost cost = new TradeCost();
        cost.type = TradeCost.parseType(section.getString("type", "ITEM"));
        cost.money = section.getDouble("money", 0.0);
        cost.amount = Math.max(0, section.getInt("amount", cost.type == Type.MONEY ? 0 : 1));
        cost.id = section.getString("id", "");
        cost.armorSlot = section.getString("slot", "HELMET");
        cost.item = ItemSerializer.fromBase64(section.getString("item"));
        if (cost.amount <= 0 && cost.type != Type.MONEY) {
            cost.amount = 1;
        }
        return cost;
    }

    public Map<String, Object> toMap() {
        String encoded;
        LinkedHashMap<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("type", this.type.name());
        if (this.money > 0.0) {
            map.put("money", this.money);
        }
        if (this.type != Type.MONEY) {
            map.put("amount", this.amount);
        }
        if (this.id != null && !this.id.isBlank()) {
            map.put("id", this.id);
        }
        if (this.type == Type.ECOARMOR) {
            map.put("slot", this.armorSlot);
        }
        String string = encoded = this.item == null ? null : ItemSerializer.toBase64(this.item);
        if (encoded != null) {
            map.put("item", encoded);
        }
        return map;
    }

    public static Type parseType(String raw) {
        String value;
        return switch (value = raw == null ? "ITEM" : raw.trim().toUpperCase(Locale.ROOT).replace('-', '_').replace(' ', '_')) {
            case "EXP", "XP", "LEVELS", "EXPERIENCE" -> Type.EXPERIENCE;
            case "ORAXEN", "ORAXEN_ITEM" -> Type.ORAXEN;
            case "ECO", "ECOITEM", "ECO_ITEM" -> Type.ECOITEM;
            case "ECOARMOR", "ECO_ARMOR", "ARMOR" -> Type.ECOARMOR;
            case "KEY", "CRATE_KEY", "CRATEKEY", "CRATE" -> Type.CRATE_KEY;
            case "MONEY", "VAULT", "ECO_MONEY" -> Type.MONEY;
            default -> Type.ITEM;
        };
    }

    public TradeCost copy() {
        TradeCost copy = new TradeCost();
        copy.type = this.type;
        copy.money = this.money;
        copy.amount = this.amount;
        copy.id = this.id;
        copy.armorSlot = this.armorSlot;
        copy.item = this.item == null ? null : this.item.clone();
        return copy;
    }

    public Type getType() {
        return this.type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public double getMoney() {
        return this.money;
    }

    public void setMoney(double money) {
        this.money = money;
    }

    public int getAmount() {
        return Math.max(1, this.amount);
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public String getId() {
        return this.id == null ? "" : this.id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getArmorSlot() {
        return this.armorSlot == null || this.armorSlot.isBlank() ? "HELMET" : this.armorSlot;
    }

    public void setArmorSlot(String armorSlot) {
        this.armorSlot = armorSlot;
    }

    public ItemStack getItem() {
        return this.item;
    }

    public void setItem(ItemStack item) {
        this.item = item == null ? null : item.clone();
    }

    public static enum Type {
        MONEY,
        ITEM,
        ORAXEN,
        ECOITEM,
        ECOARMOR,
        CRATE_KEY,
        EXPERIENCE;

    }
}

