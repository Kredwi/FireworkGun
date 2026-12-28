package ru.kredwi.fireworkgun.api;

import ru.kredwi.fireworkgun.GunCooldown;
import ru.kredwi.fireworkgun.MessageManager;
import ru.kredwi.fireworkgun.config.Config;

public interface Plugin {
    int METRICS_PLUGIN_ID = 36323;

    void onReload();

    Config getPluginConfig();

    MessageManager getMessageManager();

    GunCooldown getGunCooldown();
}
