package com.example.lambda;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;

// Basic Lambda handler — SQSEvent is provided by aws-lambda-java-events library.
// Lambda runtime deserializes the SQS trigger payload into SQSEvent automatically.
// Each SQSEvent contains a list of SQSMessage records (one per message in the batch).
public class OrderSqsHandler implements RequestHandler<SQSEvent, Void> {

    @Override
    public Void handleRequest(SQSEvent event, Context context) {
        for (SQSEvent.SQSMessage message : event.getRecords()) {
            context.getLogger().log("MessageId : " + message.getMessageId());
            context.getLogger().log("Body      : " + message.getBody());
            context.getLogger().log("Queue     : " + message.getEventSourceArn());

            processMessage(message, context);
        }
        return null;
    }

    private void processMessage(SQSEvent.SQSMessage message, Context context) {
        context.getLogger().log("Processing: " + message.getBody());
        // business logic here
    }
}
