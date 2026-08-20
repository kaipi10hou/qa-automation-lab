package com.qaautomation.ax;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FailureEventStoreTest {

    @Test
    void storesFailureByScenarioAndRemovesItAfterRead() {
        String scenarioId = UUID.randomUUID().toString();

        FailureEventStore.record(
                scenarioId,
                "Then 결과를 검증한다",
                new AssertionError("expected A but was B")
        );

        var failure = FailureEventStore.take(scenarioId);

        assertTrue(failure.isPresent());
        assertEquals("Then 결과를 검증한다", failure.orElseThrow().step());
        assertEquals(
                AssertionError.class.getName(),
                failure.orElseThrow().exceptionType()
        );
        assertTrue(failure.orElseThrow().message().contains("expected A"));
        assertFalse(FailureEventStore.take(scenarioId).isPresent());
    }
}
