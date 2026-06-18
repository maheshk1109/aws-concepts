# 08 — Lambda Handler for SQS Trigger using aws-lambda-java-events

## What this covers
- Writing a Lambda function triggered by SQS
- Using `SQSEvent` and `SQSMessage` from `aws-lambda-java-events`

## Key concept
```
Lambda runtime → deserializes SQS trigger payload → SQSEvent
SQSEvent.getRecords() → List<SQSMessage>  (one per message in batch)
Each SQSMessage has: messageId, body, attributes, eventSourceArn
```

## Files
- `src/.../OrderSqsHandler.java` — Lambda handler
- `pom.xml` — aws-lambda-java-core + aws-lambda-java-events + shade plugin

## Build fat JAR for deployment
```bash
mvn clean package
# Output: target/lambda-sqs-handler-0.0.1-SNAPSHOT.jar
```

## Deploy
```bash
aws lambda create-function \
  --function-name order-sqs-handler \
  --runtime java21 \
  --handler com.example.lambda.OrderSqsHandler::handleRequest \
  --role arn:aws:iam::<account-id>:role/lambda-execution-role \
  --zip-file fileb://target/lambda-sqs-handler-0.0.1-SNAPSHOT.jar \
  --memory-size 512 \
  --timeout 30
```
