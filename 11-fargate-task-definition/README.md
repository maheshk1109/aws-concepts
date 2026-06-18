# 11 — Fargate Task Definition for Spring Boot Service

## What this covers
- Writing an ECS Fargate task definition
- CPU and memory combinations
- Container image, ports, environment variables, CloudWatch logging

## Valid CPU/Memory combinations
```
CPU   Memory
256   512MB – 2GB
512   1GB   – 4GB
1024  2GB   – 8GB
2048  4GB   – 16GB
4096  8GB   – 30GB
```

## Files
- `infra/task-definition.yml` — CloudFormation

## Deploy
```bash
aws cloudformation deploy \
  --template-file infra/task-definition.yml \
  --stack-name fargate-task-stack \
  --parameter-overrides ImageUri=<ecr-image-uri>
```

## Push image to ECR first
```bash
aws ecr get-login-password | docker login --username AWS --password-stdin <account-id>.dkr.ecr.us-east-1.amazonaws.com

docker build -t delivery-app .
docker tag delivery-app:latest <account-id>.dkr.ecr.us-east-1.amazonaws.com/delivery-app:latest
docker push <account-id>.dkr.ecr.us-east-1.amazonaws.com/delivery-app:latest
```
