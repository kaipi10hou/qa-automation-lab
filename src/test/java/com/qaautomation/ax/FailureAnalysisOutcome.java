package com.qaautomation.ax;

public record FailureAnalysisOutcome(Status status, String content) {

    public enum Status {
        COMPLETED,
        SKIPPED,
        FAILED
    }
}