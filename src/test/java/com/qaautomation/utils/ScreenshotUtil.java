package com.qaautomation.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public final class ScreenshotUtil {

    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");
    private static final Path SCREENSHOT_DIRECTORY =
            Path.of("target", "screenshots");

    public CapturedScreenshot capture(String scenarioName, WebDriver driver) {
        return capture(scenarioName, driver, SCREENSHOT_DIRECTORY);
    }

    CapturedScreenshot capture(
            String scenarioName,
            WebDriver driver,
            Path screenshotDirectory
    ) {
        if (!(driver instanceof TakesScreenshot screenshotDriver)) {
            throw new IllegalArgumentException(
                    "현재 WebDriver는 Screenshot을 지원하지 않습니다."
            );
        }

        byte[] content = screenshotDriver.getScreenshotAs(OutputType.BYTES);
        String fileName = createFileName(scenarioName);
        Path screenshotPath = screenshotDirectory.resolve(fileName);

        try {
            Files.createDirectories(screenshotDirectory);
            Files.write(
                    screenshotPath,
                    content,
                    StandardOpenOption.CREATE_NEW
            );
        } catch (IOException exception) {
            throw new UncheckedIOException(
                    "Screenshot 파일을 저장할 수 없습니다: " + screenshotPath,
                    exception
            );
        }

        return new CapturedScreenshot(
                screenshotPath.toAbsolutePath(),
                content
        );
    }

    private String createFileName(String scenarioName) {
        String safeScenarioName = scenarioName
                .replaceAll("[^\\p{L}\\p{N}._-]+", "_")
                .replaceAll("^_+|_+$", "");

        if (safeScenarioName.isBlank()) {
            safeScenarioName = "scenario";
        }

        String timestamp = TIMESTAMP_FORMAT.format(LocalDateTime.now());
        String uniqueId = UUID.randomUUID()
                .toString()
                .substring(0, 8);

        return safeScenarioName
                + "-"
                + timestamp
                + "-"
                + uniqueId
                + ".png";
    }

    public record CapturedScreenshot(Path path, byte[] content) {

        public String fileName() {
            return path.getFileName().toString();
        }
    }
}
