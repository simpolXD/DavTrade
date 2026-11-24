/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.inventory.ItemStack
 */
package com.abyssaldominion.trade.util;

import java.util.Base64;
import org.bukkit.inventory.ItemStack;

public final class ItemSerializer {
    private ItemSerializer() {
    }

    public static String toBase64(ItemStack stack) {
        if (stack == null || stack.getType().isAir()) {
            return null;
        }
        return Base64.getEncoder().encodeToString(stack.serializeAsBytes());
    }

    public static ItemStack fromBase64(String encoded) {
        if (encoded == null || encoded.isBlank()) {
            return null;
        }
        try {
            return ItemStack.deserializeBytes((byte[])Base64.getDecoder().decode(encoded.trim()));
        }
        catch (RuntimeException ex) {
            return null;
        }
    }
}

