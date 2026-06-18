package com.example.lambda;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.SQSBatchResponse;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;

import java.util.ArrayList;
import java.util.List;

// ── ReportBatchItemFailures explained ─────────────────────────────────────────
//
// WITHOUT it (default behaviour):
//   Batch of 10 messages → 1 fails → Lambda throws → ALL 10 retry → duplicates
//
// WITH ReportBatchItemFailures:
//   Batch of 10 messages → 1 fails → return only that messageId as failure
//   → only the 1 failed message retries → the other 9 are deleted from SQS
//
// To enable: FunctionResponseTypes: [ReportBatchItemFailures] in EventSourceMapping
//
// Testing the failure path:
//   Send a message with body containing "FAIL" → it lands in BatchItemFailures
//   SQS retries it up to maxReceiveCount times → then moves to DLQ
//   All other messages in the same batch are successfully deleted

public class BatchFailureHandler implements RequestHandler<SQSEvent, SQSBatchResponse> {

    @Override
    public SQSBatchResponse handleRequest(SQSEvent event, Context context) {
        List<SQSBatchResponse.BatchItemFailure> failures = new ArrayList<>();

        for (SQSEvent.SQSMessage message : event.getRecords()) {
            try {
                process(message, context);
            } catch (Exception e) {
                context.getLogger().log("FAILED messageId=" + message.getMessageId());
                // only this message will be retried by SQS
                failures.add(SQSBatchResponse.BatchItemFailure.builder()
                        .withItemIdentifier(message.getMessageId())
                        .build());
            }
        }

        return SQSBatchResponse.builder()
                .withBatchItemFailures(failures)
                .build();
    }

    private void process(SQSEvent.SQSMessage message, Context context) {
        context.getLogger().log("Processing: " + message.getBody());
        // ── Simulate failure for testing ──────────────────────────────────────
        // To test: publish a message with body = "FAIL"
        // Expected: only that message retries, rest of batch succeeds
        if (message.getBody().contains("FAIL")) {
            throw new RuntimeException("Simulated failure for messageId=" + message.getMessageId());
        }
    }
}
