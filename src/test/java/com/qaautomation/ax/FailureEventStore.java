package com.qaautomation.ax;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public final class FailureEventStore {

    private static final int MAX_STACK_TRACE_LENGTH = 8_000;
    private static final ConcurrentMap<String, FailureStep> FAILURES =
            new ConcurrentHashMap<>();

    private FailureEventStore() {
    }

    static void record(String scenarioId, String step, Throwable error) {
        if (error == null) {
            return;
        }

        StringWriter stackTrace = new StringWriter();
        error.printStackTrace(new PrintWriter(stackTrace));

        FAILURES.put(
                scenarioId,
                new FailureStep(
                        step,
                        error.getClass().getName(),
                        String.valueOf(error.getMessage()),
                        FailureContext.limit(
                                stackTrace.toString(),
                                MAX_STACK_TRACE_LENGTH
                        )
                )
        );
    }

    public static Optional<FailureStep> take(String scenarioId) {
        return Optional.ofNullable(FAILURES.remove(scenarioId));
    }

    public record FailureStep(
            String step,
            String exceptionType,
            String message,
            String stackTrace
    ) {

        public static FailureStep unknown() {
            return new FailureStep(
                    "실패 Step 식별 실패",
                    "알 수 없음",
                    "Exception 이벤트를 찾지 못했습니다.",
                    "수집된 Stack trace 없음"
            );
        }
    }
}
