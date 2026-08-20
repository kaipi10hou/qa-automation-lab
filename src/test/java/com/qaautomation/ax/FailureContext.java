package com.qaautomation.ax;

public record FailureContext(
        String scenarioName,
        String status,
        String failedStep,
        String exceptionType,
        String exceptionMessage,
        String stackTrace,
        String screenshotPath,
        String dom
) {

    public static final int MAX_DOM_LENGTH = 20_000;

    public String toPrompt() {
        return """
                다음 UI 자동화 테스트 실패를 분석하세요.

                Scenario: %s
                Status: %s
                Failed step: %s
                Exception type: %s
                Exception message: %s
                Screenshot path: %s

                Stack trace:
                %s

                DOM at failure:
                %s
                """.formatted(
                scenarioName,
                status,
                failedStep,
                exceptionType,
                exceptionMessage,
                screenshotPath,
                stackTrace,
                dom
        );
    }

    public static String limit(String value, int maxLength) {
        if (value == null) {
            return "수집된 값 없음";
        }
        if (value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength)
                + "\n... (길이 제한으로 생략)";
    }
}
