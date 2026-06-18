# 06 — Complete Flow: SNS → SQS → Lambda

## What this covers
- End-to-end event-driven flow
- Spring service publishes → SNS fans out → SQS buffers → Lambda processes

## Flow
```
Spring Boot Service
      │ SnsTemplate.send()
      ▼
SNS: order-events
      │ subscription
      ▼
SQS: order-queue  ──(on failure)──► SQS: order-dlq
      │ EventSourceMapping (BatchSize=10)
      ▼
Lambda: order-processor
  ReportBatchItemFailures enabled
```

## Files
- `flow.yml` — CloudFormation for the entire flow

## Deploy
```bash
aws cloudformation deploy \
  --template-file flow.yml \
  --stack-name sns-sqs-lambda-stack \
  --capabilities CAPABILITY_IAM
```

## Test end-to-end
```bash
# Publish to SNS
aws sns publish \
  --topic-arn arn:aws:sns:us-east-1:<account-id>:order-events \
  --message '{"orderId":"123","customerId":"c1","status":"CREATED"}'

# Check Lambda logs in CloudWatch
aws logs tail /aws/lambda/order-processor --follow
```
