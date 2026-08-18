package com.qaautomation.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class TestConfig {

    private static final String CONFIG_RESOURCE = "config/test.properties";
    private static final Properties PROPERTIES = loadProperties();

    private TestConfig() {
    }

    public static String getSeleniumUrl() {
        return getRequiredProperty("selenium.url");
    }

    public static String getBaseUrl() {
        return getRequiredProperty("base.url");
    }

    public static String getBrowser() {
        return getRequiredProperty("browser");
    }

    private static String getRequiredProperty(String key) {
        String value = System.getProperty(key, PROPERTIES.getProperty(key));

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "필수 테스트 설정이 없습니다: " + key
            );
        }

        return value.trim();
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();

        try (InputStream input = TestConfig.class
                .getClassLoader()
                .getResourceAsStream(CONFIG_RESOURCE)) {

            if (input == null) {
                throw new IllegalStateException(
                        "테스트 설정 파일을 찾을 수 없습니다: " + CONFIG_RESOURCE
                );
            }

            properties.load(input);
            return properties;
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "테스트 설정 파일을 읽을 수 없습니다: " + CONFIG_RESOURCE,
                    exception
            );
        }
    }
}
