package org.boian.toggleMSG.commands;

import org.boian.toggleMSG.ToggleMSG;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

public class ToggleMSGCommand implements CommandExecutor {

    private final ToggleMSG plugin;

    public ToggleMSGCommand(ToggleMSG plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(plugin.colorizeplaceholderize(
                    plugin.getMessages().getString("format.nonplayer", "&cOnly players can use this command."),
                    null, null, null));
            return true;
        }

        if (args.length == 0) {
            UUID receiverUuid = plugin.activeToggles.remove(player.getUniqueId());
            if (receiverUuid != null) {
                Player target = Bukkit.getPlayer(receiverUuid);
                String targetName = (target != null) ? target.getName() : Bukkit.getOfflinePlayer(receiverUuid).getName();
                if (targetName == null) targetName = "anyone";

                player.sendMessage(plugin.colorizeplaceholderize(
                        plugin.getMessages().getString("format.toggledoff", "No longer whispering to {receiver}"),
                        player.getName(), targetName, null));
                plugin.incrementConvosQuit();
                return true;
            }
            return false;
        }

        Player receiver = Bukkit.getPlayerExact(args[0]);
        if (receiver == null) {
            player.sendMessage(plugin.colorizeplaceholderize(
                    plugin.getMessages().getString("format.notfound", "&cNo player was found"),
                    player.getName(), args[0], null));
            return true;
        }

        plugin.activeToggles.put(player.getUniqueId(), receiver.getUniqueId());
        player.sendMessage(plugin.colorizeplaceholderize(
                plugin.getMessages().getString("format.toggledon", "&aNow whispering to {receiver}"),
                player.getName(), receiver.getName(), null));
        plugin.incrementConvosInitiated();
        return true;
    }

}