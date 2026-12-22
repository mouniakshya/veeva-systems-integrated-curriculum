package com.pharmatrack.automation.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class ConfigReader {

    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream in = ConfigReader.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) {
                PROPERTIES.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load config.properties", e);
        }
    }

    private static volatile String runtimeBaseUrlOverride;

    private ConfigReader() {
    }

    public static void setRuntimeBaseUrl(String baseUrl) {
        runtimeBaseUrlOverride = baseUrl;
    }

    public static String get(String key, String defaultValue) {
        String sys = System.getProperty(key);
        if (sys != null && !sys.isBlank()) {
            return sys.trim();
        }
        return PROPERTIES.getProperty(key, defaultValue).trim();
    }

    public static String baseUrl() {
        if (runtimeBaseUrlOverride != null && !runtimeBaseUrlOverride.isBlank()) {
            return runtimeBaseUrlOverride;
        }
        return get("baseUrl", "http://localhost:8080");
    }

    public static String browser() {
        return get("browser", "chrome");
    }

    public static boolean isHeadless() {
        return Boolean.parseBoolean(get("headless", "true"));
    }

    public static int timeoutSeconds() {
        return Integer.parseInt(get("timeoutSeconds", "12"));
    }

    public static String screenshotDir() {
        return get("screenshotDir", "target/screenshots");
    }

    public static String reportDir() {
        return get("reportDir", "target/reports");
    }
}
