# 03 — Idempotent SQS Message Handler

## What this covers
- Why idempotency is needed (SQS delivers at-least-once — duplicates happen)
- Deduplicating messages using SQS messageId stored in a DB table
- Testing the duplicate scenario

## Key concept
```
SQS at-least-once delivery = same message can arrive 2+ times
Idempotent handler = same result whether processed 1 or N times
Strategy = store messageId in DB, skip if already seen
```

## Files
- `src/.../IdempotentOrderHandler.java` — handler + entity + repository
- `pom.xml` — Spring Cloud AWS SQS + JPA + H2

## Test duplicate scenario
```bash
# Step 1 — send a message and note the MessageId in the response
aws sqs send-message --queue-url <queue-url> --message-body "order-123"

# Step 2 — send the same message body again (SQS assigns a new MessageId)
# To truly simulate a duplicate, use the SendMessage API with the same MessageDeduplicationId
# (only available on FIFO queues) or manually call your listener twice with the same messageId in tests
```

## Run locally
```bash
export AWS_ACCESS_KEY_ID=<your-key>
export AWS_SECRET_ACCESS_KEY=<your-secret>
export AWS_REGION=us-east-1
mvn spring-boot:run
```
