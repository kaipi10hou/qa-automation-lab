package com.qaautomation.ax;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

class FailureReportWriterTest {

    @TempDir
    Path reportDirectory;

    @Test
    void writesFailureEvidenceAndAnalysis() throws IOException {
        FailureContext context = new FailureContext(
                "로그인 / 실패",
                "FAILED",
                "Then 오류 메시지가 표시된다",
                "org.opentest4j.AssertionFailedError",
                "expected: 오류, actual: 성공",
                "stack trace",
                "/tmp/failure.png",
                "<html><body>성공</body></html>"
        );
        FailureAnalysisOutcome outcome = new FailureAnalysisOutcome(
                FailureAnalysisOutcome.Status.COMPLETED,
                "Application Failure 가능성이 높습니다."
        );

        Path report = new FailureReportWriter().write(
                context,
                outcome,
                reportDirectory
        );
        String content = Files.readString(report);

        assertTrue(Files.exists(report));
        assertTrue(report.getFileName().toString().startsWith("로그인_실패-"));
        assertTrue(content.contains("Then 오류 메시지가 표시된다"));
        assertTrue(content.contains("AssertionFailedError"));
        assertTrue(content.contains("Application Failure"));
        assertTrue(content.contains("/tmp/failure.png"));
        assertTrue(content.contains("<html><body>성공</body></html>"));
    }
}
