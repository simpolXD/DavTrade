/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.configuration.file.YamlConfiguration
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.plugin.Plugin
 */
package com.abyssaldominion.trade.hooks;

import com.abyssaldominion.trade.AbyssalTradePlugin;
import com.abyssaldominion.trade.util.Items;
import com.abyssaldominion.trade.util.Reflect;
import com.abyssaldominion.trade.util.Text;
import java.io.File;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

public final class OraxenHook {
    private final AbyssalTradePlugin plugin;
    private final Map<String, ItemStack> cache = new HashMap<String, ItemStack>();
    private final Map<String, Design> designs = new HashMap<String, Design>();
    private Method getById;
    private Method getOptionalById;
    private Method idByItem;
    private boolean apiAvailable;

    public OraxenHook(AbyssalTradePlugin plugin) {
        this.plugin = plugin;
        try {
            Class<?> items = Reflect.findClass("io.th0rgal.oraxen.api.OraxenItems");
            if (items != null) {
                this.getById = Reflect.method(items, "getItemById", "");
                this.getOptionalById = Reflect.method(items, "getOptionalItemById", "");
                this.idByItem = Reflect.method(items, "getIdByItem", new ItemStack(Material.STONE));
                this.apiAvailable = this.getById != null || this.getOptionalById != null;
            }
        }
        catch (Throwable ignored) {
            this.apiAvailable = false;
        }
        this.loadDesigns();
    }

    public boolean available() {
        return this.apiAvailable;
    }

    public boolean designsAvailable() {
        return !this.designs.isEmpty();
    }

    public void clearCache() {
        this.cache.clear();
        this.designs.clear();
        this.loadDesigns();
    }

    public ItemStack item(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        String key = id.toLowerCase(Locale.ROOT);
        ItemStack cached = this.cache.get(key);
        if (cached != null) {
            return cached.clone();
        }
        ItemStack resolved = this.fromApi(id);
        if (resolved == null) {
            resolved = this.fromDesign(id);
        }
        if (resolved != null) {
            this.cache.put(key, resolved.clone());
        }
        return resolved;
    }

    private ItemStack fromApi(String id) {
        if (!this.apiAvailable) {
            return null;
        }
        if (this.getById != null) {
            try {
                ItemStack stack = this.unwrap(this.getById.invoke(null, id));
                if (stack != null) {
                    return stack;
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        if (this.getOptionalById != null) {
            try {
                return this.unwrap(this.getOptionalById.invoke(null, id));
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        return null;
    }

    private ItemStack unwrap(Object value) {
        if (value == null) {
            return null;
        }
        ItemStack direct = Reflect.unwrapItem(value);
        if (direct != null) {
            return direct;
        }
        if (value instanceof Optional) {
            Optional<?> optional = (Optional<?>)value;
            return optional.map(Reflect::unwrapItem).orElse(null);
        }
        return null;
    }

    private ItemStack fromDesign(String id) {
        Design design = this.designs.get(id.toLowerCase(Locale.ROOT));
        if (design == null) {
            return null;
        }
        Material material = design.material() == null ? Material.PAPER : design.material();
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            if (design.name() != null && !design.name().isBlank()) {
                meta.displayName(Text.parseMenu(design.name()));
            }
            if (design.customModelData() != null) {
                try {
                    meta.setCustomModelData(design.customModelData());
                }
                catch (Throwable throwable) {
                    // empty catch block
                }
            }
            stack.setItemMeta(meta);
        }
        return stack;
    }

    private void loadDesigns() {
        Plugin oraxen = Bukkit.getPluginManager().getPlugin("Oraxen");
        if (oraxen == null) {
            return;
        }
        File folder = new File(oraxen.getDataFolder(), "items");
        if (!folder.isDirectory()) {
            return;
        }
        ArrayList<File> files = new ArrayList<File>();
        this.collect(folder, files);
        for (File file : files) {
            try {
                YamlConfiguration yaml = YamlConfiguration.loadConfiguration((File)file);
                for (String key : yaml.getKeys(false)) {
                    String name;
                    ConfigurationSection section = yaml.getConfigurationSection(key);
                    if (section == null || (name = section.getString("itemname")) == null || name.isBlank()) continue;
                    Material material = Material.matchMaterial((String)section.getString("material", "PAPER"));
                    Integer model = section.isInt("pack.custom_model_data") ? Integer.valueOf(section.getInt("pack.custom_model_data")) : null;
                    this.designs.put(key.toLowerCase(Locale.ROOT), new Design(name, material, model));
                }
            }
            catch (Throwable throwable) {
            }
        }
        if (!this.designs.isEmpty()) {
            this.plugin.getLogger().info("Read " + this.designs.size() + " Oraxen item design(s) from the Oraxen items folder.");
        }
    }

    private void collect(File folder, List<File> out) {
        File[] children = folder.listFiles();
        if (children == null) {
            return;
        }
        for (File child : children) {
            if (child.isDirectory()) {
                this.collect(child, out);
                continue;
            }
            if (!child.getName().toLowerCase(Locale.ROOT).endsWith(".yml")) continue;
            out.add(child);
        }
    }

    public String idOf(ItemStack stack) {
        if (stack == null || stack.getType().isAir()) {
            return null;
        }
        if (this.idByItem != null) {
            try {
                String id;
                Object value = this.idByItem.invoke(null, stack);
                if (value instanceof String && !(id = (String)value).isBlank()) {
                    return id;
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        return Items.pdcId(stack, "oraxen");
    }

    private record Design(String name, Material material, Integer customModelData) {
    }
}

