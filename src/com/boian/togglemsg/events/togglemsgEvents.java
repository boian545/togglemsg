package com.boian.togglemsg.events;

import com.boian.togglemsg.main;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerRecipeBookClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Objects;

import static com.boian.togglemsg.main.msgtoggles;

public class togglemsgEvents implements Listener {
    @EventHandler
    public void playerChat(AsyncPlayerChatEvent event) {
        if (msgtoggles.containsKey(event.getPlayer().getDisplayName())) {
            event.setCancelled(true);
            if (Bukkit.getOnlinePlayers().contains(Bukkit.getPlayer(msgtoggles.get(event.getPlayer().getDisplayName())))) {
                event.getPlayer().sendMessage(ChatColor.GRAY + "" + ChatColor.ITALIC + main.instance.getConfig().getString("messages.youto") + msgtoggles.get(event.getPlayer().getDisplayName()) + main.instance.getConfig().getString("messages.pointer") + event.getMessage());
                Bukkit.getPlayer(msgtoggles.get(event.getPlayer().getDisplayName())).sendMessage(ChatColor.GRAY + "" + ChatColor.ITALIC + event.getPlayer().getDisplayName() + main.instance.getConfig().getString("messages.toyou") + main.instance.getConfig().getString("messages.pointer") + event.getMessage());
            } else {
                event.getPlayer().sendMessage(ChatColor.GRAY + msgtoggles.get(event.getPlayer().getDisplayName()) + main.instance.getConfig().getString("messages.toyou"));
            }
        }
    }
}