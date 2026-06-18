# 10 — ReportBatchItemFailures on SQS-triggered Lambda

## What this covers
- Handling partial batch failures in a Lambda triggered by SQS
- Only failed messages retry — successful ones are deleted from SQS

## Without vs With
```
WITHOUT ReportBatchItemFailures:
  Batch of 10 → 1 fails → Lambda throws → ALL 10 retry → duplicates

WITH ReportBatchItemFailures:
  Batch of 10 → 1 fails → return that messageId → only 1 retries → 9 deleted
```

## Files
- `src/.../BatchFailureHandler.java` — handler returning `SQSBatchResponse`
- `infra/batch-failures.yml` — CloudFormation with `FunctionResponseTypes: [ReportBatchItemFailures]`
- `pom.xml`

## Test failure path
```bash
# Send a normal message — succeeds
aws sqs send-message --queue-url <queue-url> --message-body '{"orderId":"1"}'

# Send a failing message — retries, then goes to DLQ
aws sqs send-message --queue-url <queue-url> --message-body 'FAIL-order-2'

# Send both in same batch to test partial failure
# Watch CloudWatch logs — only FAIL message retries
aws logs tail /aws/lambda/batch-failure-handler --follow
```

## Build + Deploy
```bash
mvn clean package

aws lambda update-function-code \
  --function-name batch-failure-handler \
  --zip-file fileb://target/lambda-batch-failures-0.0.1-SNAPSHOT.jar
```
