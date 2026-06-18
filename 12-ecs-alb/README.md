# 12 — ECS Service Behind ALB

## What this covers
- ECS Fargate service in private subnets
- ALB in public subnets routing to tasks
- Security groups locked so only ALB can reach tasks
- Health check via `/actuator/health`

## Architecture
```
Internet
    │
    ▼
ALB (public subnets)          SG: allow port 80 from 0.0.0.0/0
    │
    ▼
ECS Tasks (private subnets)   SG: allow port 8080 from ALB SG only
    │
    ▼
RDS / DynamoDB (private)
```

## Files
- `infra/ecs-alb.yml` — CloudFormation

## Deploy
```bash
aws cloudformation deploy \
  --template-file infra/ecs-alb.yml \
  --stack-name ecs-alb-stack \
  --capabilities CAPABILITY_IAM \
  --parameter-overrides \
    VpcId=vpc-xxxx \
    PublicSubnets=subnet-aaa,subnet-bbb \
    PrivateSubnets=subnet-ccc,subnet-ddd \
    TaskDefinitionArn=arn:aws:ecs:...
```

## Test health check
```bash
# Get ALB DNS
aws cloudformation describe-stacks \
  --stack-name ecs-alb-stack \
  --query "Stacks[0].Outputs[?OutputKey=='ALBDns'].OutputValue"

curl http://<alb-dns>/actuator/health
```
