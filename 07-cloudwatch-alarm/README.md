# 07 — CloudWatch Alarm on SQS DLQ Depth

## What this covers
- Creating a CloudWatch alarm that fires when first message lands in DLQ
- Sending alert email via SNS

## Key concept
```
Metric : ApproximateNumberOfMessagesVisible on DLQ
Threshold : >= 1  →  alarm fires on the VERY FIRST message
Period : 60s      →  checked every minute
OKAction          →  also notifies when DLQ drains back to 0
```

## Files
- `cloudwatch-alarm.yml` — CloudFormation

## Deploy
```bash
aws cloudformation deploy \
  --template-file cloudwatch-alarm.yml \
  --stack-name dlq-alarm-stack \
  --parameter-overrides AlertEmail=you@example.com
```

## Test
```bash
# Force a message into DLQ by making consumer fail 3 times
# Then check alarm state
aws cloudwatch describe-alarms --alarm-names order-dlq-has-messages
```
