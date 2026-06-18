# 01 — SQS Standard Queue + DLQ

## What this covers
- Creating a Standard SQS queue with a Dead Letter Queue
- Configuring VisibilityTimeout correctly so messages don't retry prematurely

## Key concept
```
VisibilityTimeout >= consumer processing time × maxReceiveCount
Example: 30s × 3 = 90s
```

## Files
- `sqs-queues.yml` — CloudFormation template

## Deploy to AWS
```bash
aws cloudformation deploy \
  --template-file sqs-queues.yml \
  --stack-name sqs-dlq-stack
```

## Test it
```bash
# Send a message
aws sqs send-message \
  --queue-url https://sqs.us-east-1.amazonaws.com/<account-id>/order-queue \
  --message-body "test order"

# Receive it
aws sqs receive-message \
  --queue-url https://sqs.us-east-1.amazonaws.com/<account-id>/order-queue

# Check DLQ depth (after 3 failed deliveries)
aws cloudwatch get-metric-statistics \
  --namespace AWS/SQS \
  --metric-name ApproximateNumberOfMessagesVisible \
  --dimensions Name=QueueName,Value=order-dlq \
  --start-time 2024-01-01T00:00:00Z \
  --end-time 2024-12-31T00:00:00Z \
  --period 60 \
  --statistics Sum
```
