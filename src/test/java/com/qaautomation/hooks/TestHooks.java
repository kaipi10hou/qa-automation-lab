package com.qaautomation.hooks;

import com.qaautomation.ax.FailureAnalysisService;
import com.qaautomation.ax.FailureContext;
import com.qaautomation.ax.FailureEventStore;
import com.qaautomation.ax.FailureEventStore.FailureStep;
import com.qaautomation.driver.DriverManager;
import com.qaautomation.utils.ScreenshotUtil;
import com.qaautomation.utils.ScreenshotUtil.CapturedScreenshot;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;

import java.net.MalformedURLException;
import java.nio.file.Path;
import java.util.Optional;

public final class TestHooks {

    private final DriverManager driverManager;
    private final ScreenshotUtil screenshotUtil;
    private final FailureAnalysisService failureAnalysisService;

    public TestHooks(
            DriverManager driverManager,
            ScreenshotUtil screenshotUtil,
            FailureAnalysisService failureAnalysisService
    ) {
        this.driverManager = driverManager;
        this.screenshotUtil = screenshotUtil;
        this.failureAnalysisService = failureAnalysisService;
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
        FailureContext failureContext = null;

        try {
            if (scenario.isFailed()) {
                failureContext = collectFailureContext(scenario);
            }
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

        if (failureContext != null) {
            createFailureAnalysisReport(scenario, failureContext);
        }
    }

    private FailureContext collectFailureContext(Scenario scenario) {
        Optional<Path> screenshotPath = captureFailureScreenshot(scenario);
        String dom = captureDom(scenario);
        FailureStep failureStep = FailureEventStore
                .take(scenario.getId())
                .orElse(FailureStep.unknown());

        return new FailureContext(
                scenario.getName(),
                scenario.getStatus().name(),
                failureStep.step(),
                failureStep.exceptionType(),
                failureStep.message(),
                failureStep.stackTrace(),
                screenshotPath.map(Path::toString).orElse("수집 실패"),
                dom
        );
    }

    private Optional<Path> captureFailureScreenshot(Scenario scenario) {
        if (!driverManager.hasDriver()) {
            scenario.log("Screenshot capture skipped: WebDriver 없음");
            return Optional.empty();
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
            return Optional.of(screenshot.path());
        } catch (RuntimeException exception) {
            scenario.log(
                    "Screenshot capture failed: " + exception.getMessage()
            );
            return Optional.empty();
        }
    }

    private String captureDom(Scenario scenario) {
        if (!driverManager.hasDriver()) {
            return "DOM 수집 생략: WebDriver 없음";
        }

        try {
            return FailureContext.limit(
                    driverManager.getDriver().getPageSource(),
                    FailureContext.MAX_DOM_LENGTH
            );
        } catch (RuntimeException exception) {
            scenario.log("DOM capture failed: " + exception.getMessage());
            return "DOM 수집 실패: " + exception.getMessage();
        }
    }

    private void createFailureAnalysisReport(
            Scenario scenario,
            FailureContext failureContext
    ) {
        try {
            Path report = failureAnalysisService.analyzeAndWrite(
                    failureContext
            );
            scenario.log("AI failure analysis: " + report);
        } catch (RuntimeException exception) {
            scenario.log(
                    "AI failure analysis failed: " + exception.getMessage()
            );
        }
    }
}
