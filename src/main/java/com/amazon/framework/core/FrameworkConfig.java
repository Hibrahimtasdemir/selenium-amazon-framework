package com.amazon.framework.core;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class FrameworkConfig {
    private static final String CONFIG_FILE = "/config.properties";
    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream inputStream = FrameworkConfig.class.getResourceAsStream(CONFIG_FILE)) {
            if (inputStream != null) {
                PROPERTIES.load(inputStream);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to load configuration: " + CONFIG_FILE, exception);
        }
    }

    public static String getBaseUrl() {
        return PROPERTIES.getProperty("base.url", "https://www.amazon.de");
    }

    public static int getTimeoutSeconds() {
        return Integer.parseInt(PROPERTIES.getProperty("timeout.seconds", "15"));
    }
}
