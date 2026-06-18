package com.example.lambda;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import org.crac.Core;
import org.crac.Resource;

// ── SnapStart + CRaC explained ────────────────────────────────────────────────
//
// Normal cold start:  JVM boots → classes load → Spring init → handle request  (~2-5s)
// With SnapStart:     snapshot taken after init → restore from snapshot → handle (~200ms)
//
// CRaC (Coordinated Restore at Checkpoint) is the JVM mechanism behind SnapStart.
// It fires two lifecycle hooks you must implement:
//
// beforeCheckpoint() — called BEFORE snapshot is taken
//   → close DB connections, sockets, file handles
//   → reason: these are OS-level resources, invalid after restore on a different machine
//
// afterRestore()     — called AFTER restore from snapshot
//   → re-open connections, re-initialize clients
//   → reason: you need fresh connections on the restored environment
//
// What does NOT change:
//   → Static fields, in-memory state are preserved in the snapshot
//   → @PostConstruct / static initializers run only once at snapshot time, NOT on restore
//
// CloudFormation config (see lambda.yml):
//   SnapStart: { ApplyOn: PublishedVersions }  ← only works on published versions, NOT $LATEST

public class SnapStartHandler implements RequestHandler<SQSEvent, Void>, Resource {

    private FakeDatabaseClient dbClient;

    public SnapStartHandler() {
        dbClient = new FakeDatabaseClient();
        dbClient.connect();

        // Register this class with CRaC so beforeCheckpoint/afterRestore are called
        Core.getGlobalContext().register(this);
    }

    @Override
    public void beforeCheckpoint(org.crac.Context<? extends Resource> context) {
        // Close connection before snapshot — stale connections won't survive restore
        dbClient.disconnect();
    }

    @Override
    public void afterRestore(org.crac.Context<? extends Resource> context) {
        // Re-open connection after restore on the new execution environment
        dbClient.connect();
    }

    @Override
    public Void handleRequest(SQSEvent event, Context context) {
        for (SQSEvent.SQSMessage message : event.getRecords()) {
            context.getLogger().log("Processing: " + message.getBody());
        }
        return null;
    }
}

// Stub to illustrate connect/disconnect lifecycle
class FakeDatabaseClient {
    void connect()    { System.out.println("DB connected"); }
    void disconnect() { System.out.println("DB disconnected"); }
}
