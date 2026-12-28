package ru.kredwi.fireworkgun;

import lombok.RequiredArgsConstructor;
import lombok.Setter;
import ru.kredwi.fireworkgun.logging.PluginLogger;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RequiredArgsConstructor
public class MessageManager {

    private final PluginLogger logger;

    @Setter
    private Map<String, String> messages = new HashMap<>();

    public String getTranslateMessage(String key) {
        return Optional.ofNullable(messages.get(key))
                .orElseGet(() -> {
                    logger.warn("%s key is not found in locales", key);
                    return key;
                });
    }

}
