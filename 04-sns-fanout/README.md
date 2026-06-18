# 04 — SNS Fan-out: One Topic → Two SQS Queues

## What this covers
- SNS topic publishing to multiple SQS queues simultaneously
- SQS queue policies to allow SNS to send messages
- RawMessageDelivery — delivers plain JSON without SNS envelope

## Flow
```
Spring Service
      │ publish
      ▼
SNS: order-events
      │
      ├──► SQS: notification-queue  (email/SMS consumer)
      │
      └──► SQS: analytics-queue     (metrics consumer)
```

## Files
- `sns-fanout.yml` — CloudFormation (topic + 2 queues + policies + subscriptions)

## Deploy
```bash
aws cloudformation deploy \
  --template-file sns-fanout.yml \
  --stack-name sns-fanout-stack
```

## Test fan-out
```bash
# Publish to SNS — both queues receive the message
aws sns publish \
  --topic-arn arn:aws:sns:us-east-1:<account-id>:order-events \
  --message '{"orderId":"123","status":"CREATED"}'

# Check notification-queue received it
aws sqs receive-message --queue-url <notification-queue-url>

# Check analytics-queue received it
aws sqs receive-message --queue-url <analytics-queue-url>
```
