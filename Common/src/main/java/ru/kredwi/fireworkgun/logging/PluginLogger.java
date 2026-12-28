package ru.kredwi.fireworkgun.logging;

import lombok.Builder;

import java.util.function.Consumer;

@Builder
public record PluginLogger(
        Consumer<String> info,
        Consumer<String> warn,
        Consumer<String> debug,
        Consumer<String> error
) {

    public void info(String text, Object... strings) {
        info.accept(String.format(text, strings));
    }

    public void warn(String text, Object... strings) {
        warn.accept(String.format(text, strings));
    }

    public void debug(String text, Object... strings) {
        debug.accept(String.format(text, strings));
    }

    public void error(String text, Object... strings) {
        error.accept(String.format(text, strings));
    }

}
