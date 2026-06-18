# 05 — Publish Structured Event to SNS using SnsTemplate

## What this covers
- Publishing a Java object as JSON to SNS using Spring Cloud AWS `SnsTemplate`
- Adding message attributes (used for SNS filter policies)

## Key concept
```
SnsTemplate.send(topicArn, message)
  → serializes payload to JSON automatically
  → message attributes become SNS message attributes
  → all subscribed SQS queues receive the message (fan-out)
```

## Files
- `src/.../OrderEventPublisher.java` — publisher service
- `pom.xml` — Spring Cloud AWS SNS

## application.properties
```properties
spring.cloud.aws.region.static=us-east-1
aws.sns.order-topic-arn=arn:aws:sns:us-east-1:<account-id>:order-events
```

## Run locally
```bash
export AWS_ACCESS_KEY_ID=<your-key>
export AWS_SECRET_ACCESS_KEY=<your-secret>
mvn spring-boot:run
```
