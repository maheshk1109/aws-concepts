# 13 — Target Tracking Auto Scaling on ECS + SSM Parameter Wiring

## What this covers
- Target tracking scaling policy on ECS service (CPU + Memory)
- SSM parameter for desired count — change task count without redeploying stack

## How target tracking works
```
CPU > 60%  → auto scaling adds tasks (scale out)
CPU < 60%  → auto scaling removes tasks after ScaleInCooldown (scale in)

ScaleOutCooldown = 60s   (aggressive — scale out fast)
ScaleInCooldown  = 300s  (conservative — avoid flapping)
```

## SSM Parameter wiring
```bash
# Change desired count at runtime without touching CloudFormation
aws ssm put-parameter \
  --name /delivery/ecs/desired-count \
  --value "4" \
  --overwrite
```

## Files
- `infra/autoscaling.yml` — CloudFormation (CPU + Memory target tracking + SSM param)

## Deploy
```bash
aws cloudformation deploy \
  --template-file infra/autoscaling.yml \
  --stack-name ecs-autoscaling-stack \
  --parameter-overrides \
    ClusterName=delivery-cluster \
    ServiceName=delivery-service
```

## Monitor scaling activity
```bash
aws application-autoscaling describe-scaling-activities \
  --service-namespace ecs \
  --resource-id service/delivery-cluster/delivery-service
```
