package com.example.listener;

import io.awspring.cloud.sqs.annotation.SqsListener;
import io.awspring.cloud.sqs.listener.acknowledgement.Acknowledgement;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OrderEventListener {

    // acknowledgementMode = MANUAL means SQS will NOT delete the message
    // until we explicitly call acknowledgement.acknowledge().
    //
    // Partial failure handling:
    // - SUCCESS path → we ack  → SQS deletes the message
    // - FAILURE path → we don't ack → SQS re-delivers after VisibilityTimeout
    //                               → after maxReceiveCount retries → goes to DLQ
    @SqsListener(value = "order-queue", acknowledgementMode = "MANUAL")
    public void listen(
            String payload,
            @Header("MessageId") String messageId,
            Acknowledgement acknowledgement) {

        try {
            process(payload);
            acknowledgement.acknowledge();   // ack on success → deleted from SQS
            log.info("Acked message {}", messageId);
        } catch (Exception e) {
            // intentionally NOT acking → SQS will retry
            log.error("Failed message {}, will retry: {}", messageId, e.getMessage());
        }
    }

    private void process(String payload) {
        if (payload.contains("FAIL")) throw new RuntimeException("Simulated failure");
        log.info("Processed: {}", payload);
    }
}
