package ru.kredwi.fireworkgun;

import cn.nukkit.command.PluginCommand;
import cn.nukkit.plugin.PluginBase;
import cn.nukkit.utils.ConfigSection;
import lombok.Getter;
import org.bstats.nukkit.Metrics;
import ru.kredwi.fireworkgun.api.Plugin;
import ru.kredwi.fireworkgun.commands.CreateFirewallGun;
import ru.kredwi.fireworkgun.config.Config;
import ru.kredwi.fireworkgun.event.PluginEvents;
import ru.kredwi.fireworkgun.logging.PluginLogger;

import java.util.HashMap;
import java.util.Map;

public class FirewallGun extends PluginBase implements Plugin {
    public final static String gunTag = "firework_gun";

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
                .error(getLogger()::error)
                .warn(getLogger()::warning)
                .debug(getLogger()::debug)
                .build();
        this.messageManager = new MessageManager(logger);
    }

    @Override
    public void onEnable() {
        loadConfig();
        onReload();

        loadCommands();
        loadEvents();

        logger.debug("loading metrics");

        new Metrics(this, METRICS_PLUGIN_ID);
    }

    private void loadEvents() {
        getServer().getPluginManager()
                .registerEvents(new PluginEvents(this), this);
    }

    private void loadCommands() {
        CreateFirewallGun createFireworkGun = new CreateFirewallGun(this);
        PluginCommand pluginCommand = (PluginCommand) getCommand("fireworkgun");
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
        ConfigSection section = getConfig().getSection("messages");
        if (section != null) {
            section.getKeys(false).forEach((key) ->
                    messages.put(key, section.getString(key)));
            logger.debug("%s plugin messages loaded", messages.size());
            this.messageManager.setMessages(messages);
        }
    }

    @Override
    public void onReload() {
        loadConfig();
        loadMessages();

        this.gunCooldown = new GunCooldown(pluginConfig.getCooldown());
    }
}
