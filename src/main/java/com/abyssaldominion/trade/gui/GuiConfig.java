/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.kyori.adventure.text.Component
 *  org.bukkit.Material
 *  org.bukkit.configuration.file.YamlConfiguration
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 */
package com.abyssaldominion.trade.gui;

import com.abyssaldominion.trade.AbyssalTradePlugin;
import com.abyssaldominion.trade.util.Text;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public final class GuiConfig {
    private final AbyssalTradePlugin plugin;
    private YamlConfiguration yaml;

    public GuiConfig(AbyssalTradePlugin plugin) {
        this.plugin = plugin;
        this.reload();
    }

    public void reload() {
        File file = new File(this.plugin.getDataFolder(), "gui.yml");
        if (!file.exists()) {
            this.plugin.saveResource("gui.yml", false);
        }
        this.yaml = YamlConfiguration.loadConfiguration((File)file);
        Text.setSmallCaps(this.yaml.getBoolean("small-caps", true));
    }

    public String raw(String path, String def) {
        return this.yaml.getString(path, def);
    }

    public String raw(String path) {
        return this.raw(path, "");
    }

    public int intValue(String path, int def) {
        return this.yaml.getInt(path, def);
    }

    public boolean bool(String path, boolean def) {
        return this.yaml.getBoolean(path, def);
    }

    public Material material(String path, Material def) {
        String raw = this.yaml.getString(path);
        if (raw == null || raw.isBlank()) {
            return def;
        }
        Material material = Material.matchMaterial((String)raw);
        return material == null ? def : material;
    }

    public List<String> list(String path) {
        List lines = this.yaml.getStringList(path);
        return lines == null ? List.of() : lines;
    }

    public Component component(String path) {
        return this.component(path, Map.of(), null);
    }

    public Component component(String path, Map<String, String> placeholders, Player player) {
        return Text.parseMenu(this.apply(this.raw(path), placeholders, player));
    }

    public List<Component> components(String path, Map<String, String> placeholders, Player player) {
        ArrayList<Component> out = new ArrayList<Component>();
        for (String line : this.list(path)) {
            out.add(Text.parseMenu(this.apply(line, placeholders, player)));
        }
        return out;
    }

    public ItemStack button(String path, Map<String, String> placeholders, Player player) {
        ItemStack item = new ItemStack(this.material(path + ".material", Material.PAPER));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(this.component(path + ".name", placeholders, player));
            meta.lore(this.components(path + ".lore", placeholders, player));
            item.setItemMeta(meta);
        }
        return item;
    }

    public String apply(String line, Map<String, String> placeholders, Player player) {
        String out = line;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            String key = "{" + entry.getKey() + "}";
            if (entry.getValue() == null || entry.getValue().isEmpty()) {
                if (!out.contains(key)) continue;
                return null;
            }
            out = out.replace(key, entry.getValue());
        }
        if (player != null) {
            out = this.plugin.placeholders().applyInternal(player, out);
        }
        return out;
    }

    public List<String> applyAll(List<String> lines, Map<String, String> placeholders, Player player) {
        ArrayList<String> out = new ArrayList<String>();
        for (String line : lines) {
            String applied = this.apply(line, placeholders, player);
            if (applied == null) continue;
            out.add(applied);
        }
        return out;
    }

    public List<Component> parseAll(List<String> lines) {
        return Text.parseMenuList(lines);
    }
}

