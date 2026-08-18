package com.qaautomation.hooks;

import com.qaautomation.driver.DriverManager;
import com.qaautomation.utils.ScreenshotUtil;
import com.qaautomation.utils.ScreenshotUtil.CapturedScreenshot;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

import java.net.MalformedURLException;

public final class TestHooks {

    private final DriverManager driverManager;
    private final ScreenshotUtil screenshotUtil;

    public TestHooks(
            DriverManager driverManager,
            ScreenshotUtil screenshotUtil
    ) {
        this.driverManager = driverManager;
        this.screenshotUtil = screenshotUtil;
    }

    @Before
    public void setUp(Scenario scenario) throws MalformedURLException {
        System.out.println(
                "START | "
                        + Thread.currentThread().getName()
                        + " | "
                        + scenario.getName()
        );

        driverManager.createDriver();
    }

    @After
    public void tearDown(Scenario scenario) {
        try {
            captureFailureScreenshot(scenario);
        } finally {
            try {
                driverManager.quitDriver();
            } finally {
                System.out.println(
                        "END | "
                                + Thread.currentThread().getName()
                                + " | "
                                + scenario.getName()
                                + " | "
                                + scenario.getStatus()
                );
            }
        }
    }

    private void captureFailureScreenshot(Scenario scenario) {
        if (!scenario.isFailed() || !driverManager.hasDriver()) {
            return;
        }

        try {
            CapturedScreenshot screenshot = screenshotUtil.capture(
                    scenario.getName(),
                    driverManager.getDriver()
            );

            scenario.attach(
                    screenshot.content(),
                    "image/png",
                    screenshot.fileName()
            );
            scenario.log("Screenshot saved: " + screenshot.path());
        } catch (RuntimeException exception) {
            scenario.log(
                    "Screenshot capture failed: " + exception.getMessage()
            );
        }
    }
}
