package com.qaautomation.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TestConfigTest {

    @AfterEach
    void clearSystemProperty() {
        System.clearProperty("selenium.url");
    }

    @Test
    void loadsDefaultValuesFromPropertiesFile() {
        assertEquals("http://localhost:4444", TestConfig.getSeleniumUrl());
        assertEquals("http://host.docker.internal:8080", TestConfig.getBaseUrl());
        assertEquals("chrome", TestConfig.getBrowser());
    }

    @Test
    void systemPropertyOverridesPropertiesFile() {
        System.setProperty("selenium.url", "http://selenium-grid:4444");

        assertEquals(
                "http://selenium-grid:4444",
                TestConfig.getSeleniumUrl()
        );
    }
}
