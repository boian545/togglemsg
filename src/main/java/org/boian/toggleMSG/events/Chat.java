package org.boian.toggleMSG.events;

import org.boian.toggleMSG.ToggleMSG;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

import java.util.UUID;

public class Chat implements Listener {

    private final ToggleMSG plugin;

    public Chat(ToggleMSG plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        Player sender = event.getPlayer();
        if (plugin.publicChatOnce.remove(sender.getUniqueId())) {
            return;
        }
        if (plugin.activeToggles.get(sender.getUniqueId()) != null) {
            event.setCancelled(true);
            Player receiver = Bukkit.getPlayer(plugin.activeToggles.get(sender.getUniqueId()));
            if (receiver != null) {
                String raw = plugin.colorizeplaceholderize(plugin.getMessages().getString("format.privatesent", "&7&oYou whisper to {receiver}: {message}"), sender.getName(), receiver.getName(), event.getMessage());
                sender.sendMessage(raw);
                raw = plugin.colorizeplaceholderize(plugin.getMessages().getString("format.privatereceived", "&7&o{sender} whispers to you: {message}"), sender.getName(), receiver.getName(), event.getMessage());
                receiver.sendMessage(raw);
            } else {
                UUID targetUuid = plugin.activeToggles.remove(sender.getUniqueId());
                String offlineTargetName = Bukkit.getOfflinePlayer(targetUuid).getName();
                if (offlineTargetName == null) offlineTargetName = "That player";
                String raw = plugin.colorizeplaceholderize(plugin.getMessages().getString("format.toggledbutnotonline", "&c{receiver} is not online, toggling private messages off."), sender.getName(), offlineTargetName, event.getMessage());
                sender.sendMessage(raw);
                plugin.activeToggles.remove(sender.getUniqueId());
            }
        }
    }
}
