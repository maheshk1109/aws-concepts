package com.example.sns;

import io.awspring.cloud.sns.core.SnsTemplate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Service;

record OrderEvent(String orderId, String customerId, String status) {}

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderEventPublisher {

    private final SnsTemplate snsTemplate;

    @Value("${aws.sns.order-topic-arn}")
    private String topicArn;

    // SnsTemplate serializes the payload to JSON and publishes to the SNS topic.
    // All subscribed SQS queues receive the message automatically (fan-out).
    // Message attributes (headers) can be used for SNS filter policies.
    public void publish(OrderEvent event) {
        snsTemplate.send(topicArn,
                MessageBuilder
                        .withPayload(event)
                        .setHeader("eventType", "ORDER_CREATED")  // SNS message attribute
                        .build());

        log.info("Published event for orderId={}", event.orderId());
    }
}
