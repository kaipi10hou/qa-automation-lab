package com.qaautomation.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScreenshotUtilTest {

    private static final byte[] SCREENSHOT_CONTENT =
            new byte[]{(byte) 0x89, 0x50, 0x4E, 0x47};

    @TempDir
    Path screenshotDirectory;

    @Test
    void savesScreenshotWithParallelSafeFileName() throws IOException {
        ScreenshotUtil screenshotUtil = new ScreenshotUtil();

        ScreenshotUtil.CapturedScreenshot screenshot =
                screenshotUtil.capture(
                        "실패 시나리오 / 검색",
                        screenshotDriver(),
                        screenshotDirectory
                );

        assertTrue(Files.exists(screenshot.path()));
        assertArrayEquals(
                SCREENSHOT_CONTENT,
                Files.readAllBytes(screenshot.path())
        );
        assertArrayEquals(SCREENSHOT_CONTENT, screenshot.content());
        assertTrue(screenshot.fileName().startsWith("실패_시나리오_검색-"));
        assertTrue(screenshot.fileName().endsWith(".png"));
        assertFalse(screenshot.fileName().contains("/"));
    }

    @Test
    void rejectsDriverWithoutScreenshotCapability() {
        ScreenshotUtil screenshotUtil = new ScreenshotUtil();

        assertThrows(
                IllegalArgumentException.class,
                () -> screenshotUtil.capture(
                        "실패 시나리오",
                        plainDriver(),
                        screenshotDirectory
                )
        );
    }

    private WebDriver screenshotDriver() {
        return (WebDriver) Proxy.newProxyInstance(
                WebDriver.class.getClassLoader(),
                new Class<?>[]{WebDriver.class, TakesScreenshot.class},
                (proxy, method, arguments) -> {
                    if (method.getName().equals("getScreenshotAs")) {
                        return SCREENSHOT_CONTENT;
                    }

                    return null;
                }
        );
    }

    private WebDriver plainDriver() {
        return (WebDriver) Proxy.newProxyInstance(
                WebDriver.class.getClassLoader(),
                new Class<?>[]{WebDriver.class},
                (proxy, method, arguments) -> null
        );
    }
}
