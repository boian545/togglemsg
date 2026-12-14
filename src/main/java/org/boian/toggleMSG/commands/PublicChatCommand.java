package org.boian.toggleMSG.commands;

import org.boian.toggleMSG.ToggleMSG;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class PublicChatCommand implements CommandExecutor {

    private final ToggleMSG plugin;

    public PublicChatCommand(ToggleMSG plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            return false;
        }
        String message = String.join(" ", args);
        if (!(sender instanceof Player player)) {
            Bukkit.broadcastMessage(plugin.colorizeplaceholderize(plugin.getMessages().getString("format.consolepublicchat", "<&cCONSOLE&r> {message}"), "CONSOLE", null, message));
            return true;
        }
        plugin.publicChatOnce.add(player.getUniqueId());
        player.chat(message);

        if (plugin.activeToggles.get(player.getUniqueId()) != null) {
            plugin.incrementPublicMessagesSentInConvo();
        }

        return true;
    }
}