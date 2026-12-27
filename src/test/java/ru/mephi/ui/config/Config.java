package ru.mephi.ui.config;

import java.io.IOException;
import java.io.InputStream;
import java.time.Duration;
import java.util.Objects;
import java.util.Properties;

public final class Config {
    private static final Properties DEFAULTS = new Properties();

    static {
        try (InputStream stream = Config.class.getResourceAsStream("/config.properties")) {
            DEFAULTS.load(Objects.requireNonNull(stream, "Не найден config.properties"));
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private Config() {
    }

    public static String get(String key) {
        String value = System.getProperty(key, DEFAULTS.getProperty(key));
        return Objects.requireNonNull(value, "Не задан параметр " + key).trim();
    }

    public static Duration timeout(String key) {
        return Duration.ofSeconds(Long.parseLong(get(key)));
    }
}
