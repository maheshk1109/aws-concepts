# 02 — Spring @SqsListener with Partial Failure Handling

## What this covers
- Listening to SQS with Spring Cloud AWS `@SqsListener`
- Manual acknowledgement — control exactly when a message is deleted
- Partial failure handling — failed messages retry, successful ones are deleted

## Key concept
```
acknowledgementMode = MANUAL
  SUCCESS → call acknowledgement.acknowledge() → SQS deletes the message
  FAILURE → don't ack → SQS re-delivers after VisibilityTimeout → DLQ after maxReceiveCount
```

## Files
- `src/.../OrderEventListener.java` — listener with manual ack
- `pom.xml` — Spring Cloud AWS SQS dependency

## Run locally
```bash
# Set env vars
export AWS_ACCESS_KEY_ID=<your-key>
export AWS_SECRET_ACCESS_KEY=<your-secret>
export AWS_REGION=us-east-1

mvn spring-boot:run
```

## Test partial failure
```bash
# This message will succeed
aws sqs send-message --queue-url <queue-url> --message-body "order-123"

# This message will fail and retry (contains FAIL)
aws sqs send-message --queue-url <queue-url> --message-body "FAIL-order-456"
```
