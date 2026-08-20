package com.qaautomation.ax;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public final class FailureReportWriter {

    private static final DateTimeFormatter TIMESTAMP =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");
    private static final Path REPORT_DIRECTORY =
            Path.of("target", "ai-analysis");

    public Path write(
            FailureContext context,
            FailureAnalysisOutcome outcome
    ) {
        return write(context, outcome, REPORT_DIRECTORY);
    }

    Path write(
            FailureContext context,
            FailureAnalysisOutcome outcome,
            Path reportDirectory
    ) {
        String fileName = safeName(context.scenarioName())
                + "-"
                + TIMESTAMP.format(LocalDateTime.now())
                + "-"
                + UUID.randomUUID().toString().substring(0, 8)
                + ".md";
        Path report = reportDirectory.resolve(fileName);
        String content = """
                # AI Failure Analysis

                - Scenario: %s
                - Status: %s
                - AI analysis status: %s
                - Failed step: %s
                - Exception: `%s`
                - Screenshot: `%s`

                ## Analysis

                %s

                ## Exception message

                ```text
                %s
                ```

                <details>
                <summary>Stack trace</summary>

                ```text
                %s
                ```
                </details>

                <details>
                <summary>DOM at failure</summary>

                ```html
                %s
                ```
                </details>
                """.formatted(
                context.scenarioName(),
                context.status(),
                outcome.status(),
                context.failedStep(),
                context.exceptionType(),
                context.screenshotPath(),
                outcome.content(),
                context.exceptionMessage(),
                context.stackTrace(),
                context.dom()
        );

        try {
            Files.createDirectories(reportDirectory);
            Files.writeString(
                    report,
                    content,
                    StandardOpenOption.CREATE_NEW
            );
            return report.toAbsolutePath();
        } catch (IOException exception) {
            throw new UncheckedIOException(
                    "AI 분석 Report를 저장할 수 없습니다: " + report,
                    exception
            );
        }
    }

    private String safeName(String scenarioName) {
        String safe = scenarioName
                .replaceAll("[^\\p{L}\\p{N}._-]+", "_")
                .replaceAll("^_+|_+$", "");
        return safe.isBlank() ? "scenario" : safe;
    }
}
