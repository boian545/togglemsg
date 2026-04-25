package com.boian.togglemsg;

import com.boian.togglemsg.commands.togglemsgCommands;
import com.boian.togglemsg.events.togglemsgEvents;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.*;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class main extends JavaPlugin {

    public static main instance;
    private final Gson gson = new Gson();
    private final File dataFile = new File(getDataFolder(), "toggles.json");
    public static Map<String, String> msgtoggles = new HashMap<String, String>(); //toggler, reciever
    @Override
    public void onEnable() {
        instance = this;
        if (!getDataFolder().exists()) getDataFolder().mkdirs();
        saveDefaultConfig();
        if (dataFile.exists()) {
            try (FileReader reader = new FileReader(dataFile)) {
                Type type = new TypeToken<Map<String, String>>(){}.getType();
                msgtoggles = gson.fromJson(reader, type);
                if (msgtoggles == null) msgtoggles = new HashMap<>();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        togglemsgCommands commands = new togglemsgCommands();
        getServer().getPluginManager().registerEvents(new togglemsgEvents(), this);
        Objects.requireNonNull(getCommand("publicchat")).setExecutor(commands);
        Objects.requireNonNull(getCommand("togglemsg")).setExecutor(commands);
        getServer().getConsoleSender().sendMessage(ChatColor.GREEN + "[togglemsg] Plugin Enabled!");
    }

    @Override
    public void onDisable() {
        try (Writer writer = new FileWriter(dataFile)) {
            gson.toJson(msgtoggles, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
        getServer().getConsoleSender().sendMessage(ChatColor.RED + "[togglemsg] Plugin Disabled!");
    }
}
