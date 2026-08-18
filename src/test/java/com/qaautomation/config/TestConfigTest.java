package com.qaautomation.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TestConfigTest {

    private static final String SELENIUM_URL = "selenium.url";
    private static final String BASE_URL = "base.url";
    private static final String BROWSER = "browser";
    private static final String[] CONFIG_KEYS = {
            SELENIUM_URL,
            BASE_URL,
            BROWSER
    };

    private final Map<String, String> originalSystemProperties =
            new HashMap<>();

    @BeforeEach
    void clearRuntimeOverrides() {
        for (String key : CONFIG_KEYS) {
            String value = System.getProperty(key);

            if (value != null) {
                originalSystemProperties.put(key, value);
            }

            System.clearProperty(key);
        }
    }

    @AfterEach
    void restoreRuntimeOverrides() {
        for (String key : CONFIG_KEYS) {
            String originalValue = originalSystemProperties.get(key);

            if (originalValue == null) {
                System.clearProperty(key);
            } else {
                System.setProperty(key, originalValue);
            }
        }

        originalSystemProperties.clear();
    }

    @Test
    void loadsDefaultValuesFromPropertiesFile() {
        assertEquals("http://localhost:4444", TestConfig.getSeleniumUrl());
        assertEquals("http://host.docker.internal:8080", TestConfig.getBaseUrl());
        assertEquals("chrome", TestConfig.getBrowser());
    }

    @Test
    void systemPropertyOverridesPropertiesFile() {
        System.setProperty(SELENIUM_URL, "http://selenium-grid:4444");

        assertEquals(
                "http://selenium-grid:4444",
                TestConfig.getSeleniumUrl()
        );
    }
}
