package org.boian.toggleMSG;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import me.clip.placeholderapi.PlaceholderAPI;
import org.boian.toggleMSG.commands.PublicChatCommand;
import org.boian.toggleMSG.commands.ToggleMSGCommand;
import org.boian.toggleMSG.events.Chat;
import org.bstats.bukkit.Metrics;
import org.bstats.charts.SingleLineChart;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.*;
import java.lang.reflect.Type;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class ToggleMSG extends JavaPlugin {
    private File messagesFile;
    private FileConfiguration messagesConfig;

    public void loadMessages() {
        messagesFile = new File(getDataFolder(), "messages.yml");
        if (!messagesFile.exists()) {
            saveResource("messages.yml", false); // Copies default
        }
        messagesConfig = YamlConfiguration.loadConfiguration(messagesFile);
    }

    public FileConfiguration getMessages() {
        return messagesConfig;
    }
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    public final Map<UUID, UUID> activeToggles = new ConcurrentHashMap<>();
    public final Set<UUID> publicChatOnce = ConcurrentHashMap.newKeySet();
    private File dataFile;

    private final AtomicInteger convosInitiated = new AtomicInteger(0);
    private final AtomicInteger convosQuit = new AtomicInteger(0);
    private final AtomicInteger messagesSent = new AtomicInteger(0);
    private final AtomicInteger publicMessagesSentInConvo = new AtomicInteger(0);

    public void loadToggles() {
        dataFile = new File(getDataFolder(), "toggles.json");
        if (!dataFile.exists()) {
            return;
        }
        try (Reader reader = new FileReader(dataFile)) {
            Type type = new TypeToken<Map<UUID, UUID>>() {}.getType();
            Map<UUID, UUID> loaded = gson.fromJson(reader, type);
            if (loaded != null) {
                activeToggles.clear();
                activeToggles.putAll(loaded);
            }
        } catch (IOException e) {
            getLogger().warning("Failed to load toggles.json: " + e.getMessage());
        }
    }

    public void saveToggles() {
        if (!getDataFolder().exists()) {
            getDataFolder().mkdirs();
        }
        try (Writer writer = new FileWriter(dataFile)) {
            gson.toJson(activeToggles, writer);
        } catch (IOException e) {
            getLogger().warning("Failed to save toggles.json: " + e.getMessage());
        }
    }
    public String colorizeplaceholderize(String template, String sender, String receiver, String message) {
        String raw = template;
        if (sender != null) {
            raw = raw.replace("{sender}", sender);
        }
        if (receiver != null) {
            raw = raw.replace("{receiver}", receiver);
        }
        if (Bukkit.getPluginManager().isPluginEnabled("PlaceholderAPI") && sender != null) {
            raw = PlaceholderAPI.setPlaceholders(Bukkit.getPlayer(sender), raw);
        }
        raw = ChatColor.translateAlternateColorCodes('&', raw);
        if (message != null) {
            raw = raw.replace("{message}", message);
        }
        return raw;
    }
    @Override
    public void onEnable() {
        PluginCommand togglemsgcommand = getCommand("togglemsg"); //togglemsgcommand is the command, ToggleMSGCommand is the class
        if (togglemsgcommand != null) {
            ToggleMSGCommand executor = new ToggleMSGCommand(this);
            togglemsgcommand.setExecutor(executor);
        }
        PluginCommand publicchatcommand = getCommand("publicchat"); //publicchatcommand is the command, PublicChatCommand is the class
        if (publicchatcommand != null) {
            PublicChatCommand executor = new PublicChatCommand(this);
            publicchatcommand.setExecutor(executor);
        }
        loadToggles();
        loadMessages();
        getServer().getPluginManager().registerEvents(new Chat(this), this);
        int pluginId = 36066;
        Metrics metrics = new Metrics(this, pluginId);

        metrics.addCustomChart(new SingleLineChart("convos_initiated", () -> convosInitiated.getAndSet(0)));
        metrics.addCustomChart(new SingleLineChart("convos_quit", () -> convosQuit.getAndSet(0)));
        metrics.addCustomChart(new SingleLineChart("messages_sent", () -> messagesSent.getAndSet(0)));
        metrics.addCustomChart(new SingleLineChart("public_messages_sent_in_convo", () -> publicMessagesSentInConvo.getAndSet(0)));
        System.out.println("[ToggleMSG] Plugin enabled!");
    }

    @Override
    public void onDisable() {
        saveToggles();
        System.out.println("[ToggleMSG] Plugin disabled!");
    }

    public void incrementConvosInitiated() {
        convosInitiated.incrementAndGet();
    }

    public void incrementConvosQuit() {
        convosQuit.incrementAndGet();
    }

    public void incrementMessagesSent() {
        messagesSent.incrementAndGet();
    }

    public void incrementPublicMessagesSentInConvo() {
        publicMessagesSentInConvo.incrementAndGet();
    }
}
