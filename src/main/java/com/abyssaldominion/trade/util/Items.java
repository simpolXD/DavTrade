/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.kyori.adventure.text.Component
 *  org.bukkit.Material
 *  org.bukkit.NamespacedKey
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.persistence.PersistentDataContainer
 *  org.bukkit.persistence.PersistentDataType
 */
package com.abyssaldominion.trade.util;

import com.abyssaldominion.trade.util.Text;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

public final class Items {
    public static final int STORAGE_SLOTS = 36;

    private Items() {
    }

    public static boolean similar(ItemStack a, ItemStack b, boolean exact) {
        if (a == null || b == null || a.getType().isAir() || b.getType().isAir()) {
            return false;
        }
        if (a.getType() != b.getType()) {
            return false;
        }
        ItemStack first = a.clone();
        ItemStack second = b.clone();
        first.setAmount(1);
        second.setAmount(1);
        if (first.isSimilar(second)) {
            return true;
        }
        if (exact) {
            return false;
        }
        ItemMeta metaA = first.getItemMeta();
        ItemMeta metaB = second.getItemMeta();
        if (metaA == null || metaB == null) {
            return false;
        }
        if (metaA.hasDisplayName() != metaB.hasDisplayName()) {
            return false;
        }
        if (metaA.hasDisplayName() && !Text.plain(metaA.displayName()).equals(Text.plain(metaB.displayName()))) {
            return false;
        }
        return metaA.getPersistentDataContainer().equals((Object)metaB.getPersistentDataContainer());
    }

    public static int count(Player player, Predicate<ItemStack> matcher) {
        int total = 0;
        for (int slot = 0; slot < 36; ++slot) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack == null || stack.getType().isAir() || !matcher.test(stack)) continue;
            total += stack.getAmount();
        }
        return total;
    }

    public static boolean remove(Player player, Predicate<ItemStack> matcher, int amount) {
        if (amount <= 0) {
            return true;
        }
        if (Items.count(player, matcher) < amount) {
            return false;
        }
        int remaining = amount;
        for (int slot = 0; slot < 36 && remaining > 0; ++slot) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack == null || stack.getType().isAir() || !matcher.test(stack)) continue;
            int take = Math.min(remaining, stack.getAmount());
            int left = stack.getAmount() - take;
            if (left <= 0) {
                player.getInventory().setItem(slot, null);
            } else {
                ItemStack copy = stack.clone();
                copy.setAmount(left);
                player.getInventory().setItem(slot, copy);
            }
            remaining -= take;
        }
        player.updateInventory();
        return remaining == 0;
    }

    public static boolean give(Player player, ItemStack stack) {
        if (stack == null || stack.getType().isAir()) {
            return true;
        }
        HashMap<Integer, ItemStack> leftover = player.getInventory().addItem(new ItemStack[]{stack.clone()});
        if (leftover.isEmpty()) {
            player.updateInventory();
            return true;
        }
        for (ItemStack rest : leftover.values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), rest);
        }
        player.updateInventory();
        return false;
    }

    public static String name(ItemStack stack) {
        Component display;
        if (stack == null || stack.getType().isAir()) {
            return "Nothing";
        }
        ItemMeta meta = stack.getItemMeta();
        if (meta != null && meta.hasDisplayName() && (display = meta.displayName()) != null) {
            return Text.plain(display);
        }
        return Items.pretty(stack.getType());
    }

    public static String nameCodes(ItemStack stack) {
        String legacy;
        Component display;
        if (stack == null || stack.getType().isAir()) {
            return "Nothing";
        }
        ItemMeta meta = stack.getItemMeta();
        if (meta != null && meta.hasDisplayName() && (display = meta.displayName()) != null && !(legacy = Text.toLegacyHex(display)).isBlank()) {
            return legacy;
        }
        return Items.pretty(stack.getType());
    }

    public static boolean hasCustomName(ItemStack stack) {
        if (stack == null || stack.getType().isAir()) {
            return false;
        }
        ItemMeta meta = stack.getItemMeta();
        return meta != null && meta.hasDisplayName() && meta.displayName() != null;
    }

    public static String pretty(Material material) {
        String raw = material.name().toLowerCase(Locale.ROOT).replace('_', ' ');
        StringBuilder builder = new StringBuilder();
        for (String word : raw.split(" ")) {
            if (word.isEmpty()) continue;
            if (!builder.isEmpty()) {
                builder.append(' ');
            }
            builder.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return builder.toString();
    }

    public static String pdcId(ItemStack stack, String ... namespaces) {
        if (stack == null || stack.getType().isAir()) {
            return null;
        }
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) {
            return null;
        }
        PersistentDataContainer container = meta.getPersistentDataContainer();
        for (String namespace : namespaces) {
            for (NamespacedKey key : container.getKeys()) {
                if (!key.getNamespace().equalsIgnoreCase(namespace)) continue;
                try {
                    String value = (String)container.get(key, PersistentDataType.STRING);
                    if (value == null || value.isBlank()) continue;
                    return value;
                }
                catch (RuntimeException runtimeException) {
                }
            }
        }
        return null;
    }

    public static boolean hasAnyPdcId(ItemStack stack, String ... namespaces) {
        if (stack == null || stack.getType().isAir()) {
            return false;
        }
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) {
            return false;
        }
        PersistentDataContainer container = meta.getPersistentDataContainer();
        for (NamespacedKey key : container.getKeys()) {
            if (!Arrays.asList(namespaces).contains(key.getNamespace().toLowerCase(Locale.ROOT))) continue;
            return true;
        }
        return false;
    }

    public static ItemStack one(ItemStack stack) {
        if (stack == null) {
            return null;
        }
        ItemStack copy = stack.clone();
        copy.setAmount(1);
        return copy;
    }

    public static Map<String, String> placeholderMap(String ... keyValues) {
        HashMap<String, String> map = new HashMap<String, String>();
        int i = 0;
        while (i + 1 < keyValues.length) {
            map.put(keyValues[i], keyValues[i + 1]);
            i += 2;
        }
        return map;
    }

    public static String shortUuid(UUID uuid) {
        return uuid.toString().substring(0, 8);
    }
}

