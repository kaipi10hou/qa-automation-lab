package com.qaautomation.driver;

import org.junit.jupiter.api.Test;
import org.openqa.selenium.WebDriver;

import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DriverManagerTest {

    @Test
    void throwsWhenDriverIsRequestedBeforeCreation() {
        DriverManager driverManager = new DriverManager();

        assertFalse(driverManager.hasDriver());
        assertThrows(
                IllegalStateException.class,
                driverManager::getDriver
        );
    }

    @Test
    void preventsDuplicateDriverCreation() {
        WebDriver fakeDriver = fakeDriver(new AtomicBoolean(false));
        DriverManager driverManager = new DriverManager(fakeDriver);

        assertTrue(driverManager.hasDriver());
        assertThrows(
                IllegalStateException.class,
                driverManager::createDriver
        );
    }

    @Test
    void quitsAndClearsActiveDriver() {
        AtomicBoolean quitCalled = new AtomicBoolean(false);
        WebDriver fakeDriver = fakeDriver(quitCalled);
        DriverManager driverManager = new DriverManager(fakeDriver);

        assertTrue(driverManager.hasDriver());
        assertSame(fakeDriver, driverManager.getDriver());

        driverManager.quitDriver();

        assertTrue(quitCalled.get());
        assertFalse(driverManager.hasDriver());
        assertThrows(
                IllegalStateException.class,
                driverManager::getDriver
        );
    }

    @Test
    void ignoresQuitWhenDriverDoesNotExist() {
        DriverManager driverManager = new DriverManager();

        assertDoesNotThrow(driverManager::quitDriver);
    }

    private WebDriver fakeDriver(AtomicBoolean quitCalled) {
        return (WebDriver) Proxy.newProxyInstance(
                WebDriver.class.getClassLoader(),
                new Class<?>[]{WebDriver.class},
                (proxy, method, arguments) -> {
                    if (method.getName().equals("quit")) {
                        quitCalled.set(true);
                    }

                    return null;
                }
        );
    }
}
