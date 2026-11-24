package com.abyssaldominion.trade;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import java.util.concurrent.atomic.AtomicInteger;
import static org.mockito.Mockito.*;

/** Mutable in-memory item/inventory boundary; no mocked trade logic. */
public final class TestItems {
    private TestItems() {}
    public static Material material(String name) {
        Material material = mock(Material.class);
        when(material.name()).thenReturn(name);
        return material;
    }
    public static ItemStack stack(Material material, int amount) {
        ItemStack item = mock(ItemStack.class);
        AtomicInteger count = new AtomicInteger(amount);
        when(item.getType()).thenReturn(material);
        when(item.getAmount()).thenAnswer(i -> count.get());
        doAnswer(i -> { count.set(i.getArgument(0)); return null; }).when(item).setAmount(anyInt());
        when(item.clone()).thenAnswer(i -> stack(material, count.get()));
        when(item.isSimilar(any())).thenAnswer(i -> i.getArgument(0) instanceof ItemStack other && other.getType() == material);
        when(item.getMaxStackSize()).thenReturn(64);
        return item;
    }
    public static PlayerInventory inventory(ItemStack[] storage) {
        PlayerInventory inv = mock(PlayerInventory.class);
        when(inv.getItem(anyInt())).thenAnswer(i -> storage[(int)i.getArgument(0)]);
        when(inv.getStorageContents()).thenAnswer(i -> storage.clone());
        when(inv.getMaxStackSize()).thenReturn(64);
        doAnswer(i -> { storage[(int)i.getArgument(0)] = i.getArgument(1); return null; }).when(inv).setItem(anyInt(), nullable(ItemStack.class));
        doAnswer(i -> { ItemStack[] contents = i.getArgument(0); System.arraycopy(contents, 0, storage, 0, storage.length); return null; }).when(inv).setStorageContents(any());
        return inv;
    }
}
