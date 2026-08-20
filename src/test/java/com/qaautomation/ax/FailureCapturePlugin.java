package com.qaautomation.ax;

import io.cucumber.plugin.ConcurrentEventListener;
import io.cucumber.plugin.event.EventPublisher;
import io.cucumber.plugin.event.PickleStepTestStep;
import io.cucumber.plugin.event.Status;
import io.cucumber.plugin.event.TestStep;
import io.cucumber.plugin.event.TestStepFinished;

public final class FailureCapturePlugin implements ConcurrentEventListener {

    @Override
    public void setEventPublisher(EventPublisher publisher) {
        publisher.registerHandlerFor(
                TestStepFinished.class,
                this::captureFailure
        );
    }

    private void captureFailure(TestStepFinished event) {
        if (event.getResult().getStatus() != Status.FAILED) {
            return;
        }

        FailureEventStore.record(
                event.getTestCase().getId().toString(),
                describe(event.getTestStep()),
                event.getResult().getError()
        );
    }

    private String describe(TestStep testStep) {
        if (testStep instanceof PickleStepTestStep pickleStep) {
            return pickleStep.getStep().getKeyword()
                    + pickleStep.getStep().getText();
        }
        return "Hook: " + testStep.getCodeLocation();
    }
}
