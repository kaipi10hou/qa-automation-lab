package com.qaautomation.driver;

import com.qaautomation.config.TestConfig;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.MalformedURLException;
import java.net.URI;
import java.util.Locale;
import java.util.Objects;

public class DriverManager {

    private WebDriver driver;

    public DriverManager() {
    }

    DriverManager(WebDriver driver) {
        this.driver = Objects.requireNonNull(driver);
    }

    public WebDriver createDriver() throws MalformedURLException {
        if (driver != null) {
            throw new IllegalStateException("WebDriver가 이미 생성되었습니다.");
        }

        driver = new RemoteWebDriver(
                URI.create(TestConfig.getSeleniumUrl()).toURL(),
                createBrowserOptions()
        );

        return driver;
    }

    public WebDriver getDriver() {
        if (driver == null) {
            throw new IllegalStateException(
                    "WebDriver가 생성되지 않았습니다. createDriver()를 먼저 호출하세요."
            );
        }

        return driver;
    }

    public boolean hasDriver() {
        return driver != null;
    }

    public void quitDriver() {
        if (driver == null) {
            return;
        }

        WebDriver activeDriver = driver;
        driver = null;
        activeDriver.quit();
    }

    private Capabilities createBrowserOptions() {
        String browser = TestConfig.getBrowser()
                .toLowerCase(Locale.ROOT);

        return switch (browser) {
            case "chrome" -> new ChromeOptions();
            default -> throw new IllegalArgumentException(
                    "지원하지 않는 브라우저입니다: " + browser
            );
        };
    }
}
