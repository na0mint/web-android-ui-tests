package portfolio.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.time.Duration;
import java.util.Properties;

public final class TestConfig {
    private static final Properties DEFAULTS = loadDefaults();

    private TestConfig() {
    }

    public static String value(String key) {
        String fallback = DEFAULTS.getProperty(key);
        if (fallback == null) {
            throw new IllegalArgumentException("Unknown test configuration key: " + key);
        }
        return System.getProperty(key, fallback).strip();
    }

    public static Duration timeout(String key) {
        long seconds = Long.parseLong(value(key));
        if (seconds <= 0) {
            throw new IllegalArgumentException(key + " must be positive");
        }
        return Duration.ofSeconds(seconds);
    }

    public static URL url(String key) {
        try {
            return URI.create(value(key)).toURL();
        } catch (IllegalArgumentException | MalformedURLException error) {
            throw new IllegalArgumentException("Invalid URL for " + key, error);
        }
    }

    private static Properties loadDefaults() {
        try (InputStream input = TestConfig.class.getResourceAsStream("/config.properties")) {
            if (input == null) {
                throw new IllegalStateException("Missing config.properties");
            }
            Properties properties = new Properties();
            properties.load(input);
            return properties;
        } catch (IOException error) {
            throw new UncheckedIOException("Cannot read config.properties", error);
        }
    }
}
