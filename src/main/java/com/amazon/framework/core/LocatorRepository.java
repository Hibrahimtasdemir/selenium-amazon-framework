package com.amazon.framework.core;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.Map;

public class LocatorRepository {
    private static final String LOCATOR_FILE = "/locators.json";
    private static final Map<String, LocatorDefinition> LOCATORS = loadLocators();

    private static Map<String, LocatorDefinition> loadLocators() {
        ObjectMapper mapper = new ObjectMapper();
        try (InputStream inputStream = LocatorRepository.class.getResourceAsStream(LOCATOR_FILE)) {
            if (inputStream == null) {
                throw new IllegalStateException("Unable to find locator file: " + LOCATOR_FILE);
            }
            return mapper.readValue(inputStream, new TypeReference<Map<String, LocatorDefinition>>() {
            });
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to read locator file: " + LOCATOR_FILE, exception);
        }
    }

    public static LocatorDefinition get(String key) {
        LocatorDefinition locator = LOCATORS.get(key);
        if (locator == null) {
            throw new IllegalArgumentException("Missing locator key: " + key);
        }
        return locator;
    }

    public static Map<String, LocatorDefinition> all() {
        return Collections.unmodifiableMap(LOCATORS);
    }
}
