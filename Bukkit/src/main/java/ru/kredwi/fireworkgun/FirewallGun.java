package ru.kredwi.fireworkgun;

import lombok.Getter;
import org.bstats.bukkit.Metrics;
import org.bukkit.NamespacedKey;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.java.JavaPlugin;
import ru.kredwi.fireworkgun.api.Plugin;
import ru.kredwi.fireworkgun.commands.CreateFirewallGun;
import ru.kredwi.fireworkgun.config.Config;
import ru.kredwi.fireworkgun.event.PluginEvents;
import ru.kredwi.fireworkgun.logging.PluginLogger;

import java.util.HashMap;
import java.util.Map;

public class FirewallGun extends JavaPlugin implements Plugin {

    public static NamespacedKey namespacedKey;

    private Metrics metrics;

    private PluginLogger logger;
    @Getter
    private GunCooldown gunCooldown;
    @Getter
    private MessageManager messageManager;
    @Getter
    private Config pluginConfig;

    @Override
    public void onLoad() {
        this.logger = PluginLogger.builder()
                .info(getLogger()::info)
                .error(getLogger()::severe)
                .warn(getLogger()::warning)
                .debug(getLogger()::fine)
                .build();
        namespacedKey = new NamespacedKey(this, "gun");
        this.messageManager = new MessageManager(logger);
    }

    @Override
    public void onEnable() {
        onReload();

        loadCommands();
        loadEvents();

        logger.debug("loading metrics");

        this.metrics = new Metrics(this, METRICS_PLUGIN_ID);
    }

    @Override
    public void onDisable() {
        if (metrics != null) {
            logger.debug("shutting metrics");
            metrics.shutdown();
        }
    }

    @Override
    public void onReload() {
        loadConfig();
        loadMessages();

        this.gunCooldown = new GunCooldown(pluginConfig.getCooldown());
    }

    private void loadEvents() {
        getServer().getPluginManager()
                .registerEvents(new PluginEvents(this), this);
    }

    private void loadCommands() {
        CreateFirewallGun createFireworkGun = new CreateFirewallGun(this);
        PluginCommand pluginCommand = getCommand("fireworkgun");
        if (pluginCommand != null)
            pluginCommand.setExecutor(createFireworkGun);
        else throw new IllegalStateException("command with name fireworkgun is not found");
    }

    private void loadConfig() {
        saveDefaultConfig();
        var config = getConfig();

        this.pluginConfig = Config.builder()
                .version(config.getInt("version", 1))
                .cooldown(config.getInt("cooldown-time"))
                .minLaunchSpeed(config.getDouble("min-launch-speed", 1.0))
                .speedPerLightLevel(config.getDouble("speed-per-light-level", 0.25))
                .itemName(config.getString("item-name"))
                .build();
    }

    private void loadMessages() {
        Map<String, String> messages = new HashMap<>();
        ConfigurationSection section = getConfig().getConfigurationSection("messages");
        if (section != null) {
            section.getKeys(false).forEach((key) -> {
                messages.put(key, section.getString(key));
            });
            logger.debug(String.format("%s plugin messages loaded", messages.size()));
            this.messageManager.setMessages(messages);
        }
    }
}
