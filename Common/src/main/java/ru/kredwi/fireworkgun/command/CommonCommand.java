package ru.kredwi.fireworkgun.command;

import lombok.RequiredArgsConstructor;
import ru.kredwi.fireworkgun.api.Permissions;
import ru.kredwi.fireworkgun.api.Plugin;

import java.util.function.Consumer;
import java.util.function.Function;

@RequiredArgsConstructor
public class CommonCommand {

    protected final Plugin plugin;

    public boolean isReloadCommand(String[] args, Consumer<String> sendMessage, Function<String, Boolean> hasPermission) {
        if (args.length > 0) {
            if (args[0].equalsIgnoreCase("reload")) {
                if (hasPermission.apply(Permissions.RELOAD_PERMISSION)) {
                    plugin.onReload();
                    sendMessage.accept(plugin.getMessageManager().getTranslateMessage("plugin-successfully-reloaded"));
                    return true;
                } else {
                    sendMessage.accept(plugin.getMessageManager().getTranslateMessage("permission-not"));
                    return true;
                }

            }
        }
        return false;
    }

}
