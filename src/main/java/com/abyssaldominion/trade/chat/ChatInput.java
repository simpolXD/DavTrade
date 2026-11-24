/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.papermc.paper.event.player.AsyncChatEvent
 *  net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
 *  org.bukkit.Bukkit
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.plugin.Plugin
 */
package com.abyssaldominion.trade.chat;

import com.abyssaldominion.trade.AbyssalTradePlugin;
import com.abyssaldominion.trade.util.Text;
import io.papermc.paper.event.player.AsyncChatEvent;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;

public final class ChatInput
implements Listener {
    private final AbyssalTradePlugin plugin;
    private final Map<UUID, Consumer<String>> handlers = new ConcurrentHashMap<UUID, Consumer<String>>();
    private final Map<UUID, Runnable> cancellations = new ConcurrentHashMap<UUID, Runnable>();
    private final Set<UUID> swallowed = ConcurrentHashMap.newKeySet();

    public ChatInput(AbyssalTradePlugin plugin) {
        this.plugin = plugin;
    }

    public boolean awaiting(Player player) {
        return this.handlers.containsKey(player.getUniqueId());
    }

    public void request(Player player, String prompt, Consumer<String> onInput) {
        this.request(player, prompt, onInput, () -> {});
    }

    public void request(Player player, String prompt, Consumer<String> onInput, Runnable onCancel) {
        this.handlers.put(player.getUniqueId(), onInput);
        this.cancellations.put(player.getUniqueId(), onCancel);
        player.closeInventory();
        player.sendMessage(Text.parseMenu(this.plugin.messages().prefix() + this.plugin.messages().get("input-prompt", "%prompt%", prompt)));
    }

    public void cancel(Player player) {
        this.handlers.remove(player.getUniqueId());
        this.cancellations.remove(player.getUniqueId());
    }

    @EventHandler(priority=EventPriority.LOWEST)
    public void onChat(AsyncChatEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        if (!this.handlers.containsKey(uuid)) {
            return;
        }
        this.swallow(event);
        this.swallowed.add(uuid);
        Bukkit.getScheduler().runTask((Plugin)this.plugin, () -> this.swallowed.remove(uuid));
        Consumer<String> handler = this.handlers.remove(uuid);
        Runnable onCancel = this.cancellations.remove(uuid);
        Player player = event.getPlayer();
        String message = PlainTextComponentSerializer.plainText().serialize(event.message()).trim();
        Bukkit.getScheduler().runTask((Plugin)this.plugin, () -> {
            if (message.equalsIgnoreCase("cancel") || message.equalsIgnoreCase("exit")) {
                this.plugin.messages().send((CommandSender)player, "input-cancelled", new String[0]);
                if (onCancel != null) {
                    onCancel.run();
                }
                return;
            }
            if (handler != null) {
                handler.accept(message);
            }
        });
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onChatMonitor(AsyncChatEvent event) {
        if (this.swallowed.contains(event.getPlayer().getUniqueId())) {
            this.swallow(event);
        }
    }

    private void swallow(AsyncChatEvent event) {
        event.setCancelled(true);
        try {
            event.viewers().clear();
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }
}

