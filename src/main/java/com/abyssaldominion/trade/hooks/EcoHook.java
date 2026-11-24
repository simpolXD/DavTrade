/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.inventory.ItemStack
 */
package com.abyssaldominion.trade.hooks;

import com.abyssaldominion.trade.util.Items;
import com.abyssaldominion.trade.util.Reflect;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import org.bukkit.inventory.ItemStack;

public final class EcoHook {
    private final Map<String, ItemStack> cache = new HashMap<String, ItemStack>();
    private Object itemTarget;
    private Method itemGet;
    private boolean itemsAvailable;
    private Object armorSets;
    private Method armorGet;
    private Class<?> armorSlotClass;
    private boolean armorAvailable;

    public EcoHook() {
        this.initItems();
        this.initArmor();
    }

    private void initItems() {
        Class<?> api;
        Method get;
        Class<?> ecoItems = Reflect.findClass("com.willfp.ecoitems.items.EcoItems");
        if (ecoItems != null) {
            Object instance = Reflect.staticField(ecoItems, "INSTANCE", "instance");
            Method method = get = Reflect.method(ecoItems, "getByID", "") != null ? Reflect.method(ecoItems, "getByID", "") : Reflect.method(ecoItems, "get", "");
            if (instance != null && get != null) {
                this.itemTarget = instance;
                this.itemGet = get;
                this.itemsAvailable = true;
                return;
            }
        }
        if ((api = Reflect.findClass("com.willfp.ecoitems.api.EcoItemsAPI")) != null && (get = Reflect.method(api, "getItemByID", "")) != null) {
            try {
                get.invoke(null, "stone");
            }
            catch (Throwable throwable) {
                // empty catch block
            }
            this.itemTarget = null;
            this.itemGet = get;
            this.itemsAvailable = true;
        }
    }

    private void initArmor() {
        Class<?> sets = Reflect.findClass("com.willfp.ecoarmor.sets.ArmorSets");
        if (sets == null) {
            return;
        }
        this.armorSlotClass = Reflect.findClass("com.willfp.ecoarmor.sets.ArmorSlot", "com.willfp.ecoarmor.sets.ArmorSlotType");
        this.armorSets = Reflect.staticField(sets, "INSTANCE", "instance");
        if (this.armorSets == null) {
            return;
        }
        this.armorGet = Reflect.method(sets, "getByID", "");
        if (this.armorGet == null) {
            this.armorGet = Reflect.method(sets, "get", "");
        }
        this.armorAvailable = this.armorGet != null;
    }

    public boolean itemsAvailable() {
        return this.itemsAvailable;
    }

    public boolean armorAvailable() {
        return this.armorAvailable;
    }

    public void clearCache() {
        this.cache.clear();
    }

    public ItemStack item(String id) {
        if (!this.itemsAvailable || id == null || id.isBlank()) {
            return null;
        }
        String key = "item:" + id.toLowerCase(Locale.ROOT);
        if (this.cache.containsKey(key)) {
            return this.cache.get(key).clone();
        }
        ItemStack resolved = null;
        try {
            resolved = this.itemTarget == null ? Reflect.unwrapItem(this.itemGet.invoke(null, id)) : Reflect.unwrapItem(this.itemGet.invoke(this.itemTarget, id));
        }
        catch (Throwable ignored) {
            resolved = null;
        }
        if (resolved != null) {
            this.cache.put(key, resolved.clone());
        }
        return resolved;
    }

    public ItemStack armor(String setId, String slotName) {
        if (setId == null || setId.isBlank()) {
            return null;
        }
        String slot = slotName == null || slotName.isBlank() ? "HELMET" : slotName.toUpperCase(Locale.ROOT);
        String key = "armor:" + setId.toLowerCase(Locale.ROOT) + ":" + slot;
        if (this.cache.containsKey(key)) {
            return this.cache.get(key).clone();
        }
        ItemStack resolved = null;
        if (this.armorAvailable) {
            try {
                Object set = this.armorGet.invoke(this.armorSets, setId);
                if (set != null) {
                    resolved = this.pieceFromSet(set, slot);
                }
            }
            catch (Throwable ignored) {
                resolved = null;
            }
        }
        if (resolved == null) {
            String candidate;
            String[] stringArray = new String[]{setId + "_" + slot.toLowerCase(Locale.ROOT), setId + slot.toLowerCase(Locale.ROOT), setId + "_" + slot.toLowerCase(Locale.ROOT) + "_piece", setId};
            int n = stringArray.length;
            for (int i = 0; i < n && (resolved = this.item(candidate = stringArray[i])) == null; ++i) {
            }
        }
        if (resolved != null) {
            this.cache.put(key, resolved.clone());
        }
        return resolved;
    }

    private ItemStack pieceFromSet(Object set, String slot) {
        for (String name : new String[]{"getPiece", "getItem", "get"}) {
            Object stringResult;
            ItemStack stringStack;
            if (this.armorSlotClass != null && this.armorSlotClass.isEnum()) {
                try {
                    Object enumValue = Enum.valueOf((Class)this.armorSlotClass, slot);
                    Object result = Reflect.invoke(set, Reflect.method(set.getClass(), name, enumValue), enumValue);
                    ItemStack stack = Reflect.unwrapItem(result);
                    if (stack != null) {
                        return stack;
                    }
                }
                catch (Throwable enumValue) {
                    // empty catch block
                }
            }
            if ((stringStack = Reflect.unwrapItem(stringResult = Reflect.invoke(set, Reflect.method(set.getClass(), name, new Object[]{slot}), new Object[]{slot}))) == null) continue;
            return stringStack;
        }
        String accessor = switch (slot) {
            case "CHESTPLATE", "CHEST" -> "getChestplate";
            case "LEGGINGS", "LEGS" -> "getLeggings";
            case "BOOTS", "FEET" -> "getBoots";
            default -> "getHelmet";
        };
        for (String name : new String[]{accessor, accessor.replace("get", "getItem")}) {
            ItemStack stack = Reflect.unwrapItem(Reflect.invoke(set, Reflect.method(set.getClass(), name, new Object[0]), new Object[0]));
            if (stack == null) continue;
            return stack;
        }
        return null;
    }

    public String itemId(ItemStack stack) {
        return Items.pdcId(stack, "ecoitems", "eco");
    }

    public String armorId(ItemStack stack) {
        return Items.pdcId(stack, "ecoarmor");
    }
}

