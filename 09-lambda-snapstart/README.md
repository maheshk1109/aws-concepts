# 09 — Lambda SnapStart with CRaC

## What this covers
- Enabling SnapStart on a Java Lambda to eliminate cold start latency
- Implementing CRaC lifecycle hooks for safe snapshot/restore

## Cold start comparison
```
Without SnapStart:  JVM boot → class load → init → handle  (~2000-5000ms)
With SnapStart:     restore snapshot → handle               (~200ms)
```

## CRaC lifecycle
```
beforeCheckpoint()  → close DB connections, sockets, file handles
                      (they are OS resources, invalid after restore)
afterRestore()      → re-open connections on the new environment
```

## What does NOT change
- Static fields and in-memory state are preserved in snapshot
- `@PostConstruct` / static initializers run ONCE at snapshot time only

## Important
- SnapStart only works on `java17` / `java21` runtimes
- Only applies to **published versions** — NOT `$LATEST`
- Must publish a new version after each deploy for SnapStart to apply

## Files
- `src/.../SnapStartHandler.java` — handler with CRaC hooks
- `infra/snapstart.yml` — CloudFormation with SnapStart config
- `pom.xml` — includes `org-crac` dependency

## Build + Deploy
```bash
mvn clean package

aws lambda update-function-code \
  --function-name snapstart-order-processor \
  --zip-file fileb://target/lambda-snapstart-0.0.1-SNAPSHOT.jar

# Publish a new version (required for SnapStart to apply)
aws lambda publish-version --function-name snapstart-order-processor
```
