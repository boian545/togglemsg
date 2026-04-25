package com.boian.togglemsg.commands;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Objects;

import static com.boian.togglemsg.main.msgtoggles;

public class togglemsgCommands  implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String s, String[] args) {
        if (!(sender instanceof Player)) { return true; }
        Player player = (Player) sender;
        // /togglemessage
        if (cmd.getName().equals("togglemessage")) {
            if (args.length > 0) {
                Player target = Bukkit.getPlayer(args[0]);
                if (target != null) {
                    if (!Objects.equals(args[0], msgtoggles.get(player.getName()))) {
                        msgtoggles.put(player.getName(), args[0]);
                        player.sendMessage(ChatColor.YELLOW + "Toggled private messages with " + args[0] + " on.");
                    } else {
                        msgtoggles.remove(player.getName());
                        player.sendMessage(ChatColor.YELLOW + "Toggled private messages with " + args[0] + " off. You're now in public chat!");
                    }
                    return true;
                } else {
                    if (msgtoggles.get(player.getName()) != null) {
                        player.sendMessage(ChatColor.RED + "Player " + args[0] + " is not online right now. Still messaging privately with " + msgtoggles.get(player.getName()));
                    } else {
                        player.sendMessage(ChatColor.RED + "Player " + args[0] + " is not online right now.");
                    }

                    return true;
                }
            } else {
                if (msgtoggles.containsKey(player.getName())) {
                    player.sendMessage(ChatColor.YELLOW + "Toggled private messages with " + msgtoggles.get(player.getName()) + " off. You're now in public chat!");
                    msgtoggles.remove(player.getName());
                    return true;
                } else {
                    player.sendMessage(ChatColor.RED + cmd.getUsage());
                    return true;
                }
            }
        }
        // /publicchat
        if (cmd.getName().equals("publicchat")) {
            if (args.length > 0) {
                Bukkit.broadcastMessage("<" + ((Player) sender).getDisplayName() + "> " + String.join(" ", args));
            }
        }
        return true;
    }
}
