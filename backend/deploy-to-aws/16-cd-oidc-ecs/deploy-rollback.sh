#!/bin/sh
# Simulates with moto what the workflow does to the ECS service (register a new task definition revision, point the service at it)
# and what a manual rollback is (point the service back at the old revision). Moto starts no tasks, so nothing here shows tasks becoming healthy.
Q() { aws "$@" --output text; }
OLD_IMAGE=123456789012.dkr.ecr.ap-southeast-1.amazonaws.com/order-api:sha-abc1234
NEW_IMAGE=123456789012.dkr.ecr.ap-southeast-1.amazonaws.com/order-api:sha-def5678
image_of() { Q ecs describe-task-definition --task-definition "$1" --query 'taskDefinition.containerDefinitions[0].image' | sed 's#.*/##'; }
service_revision() { Q ecs describe-services --cluster order-cluster --services order-api --query 'services[0].taskDefinition' | sed 's#.*/##'; }

echo "=== 1. The state before the deploy: revision 1 of the task definition, a service with 2 tasks ==="
VPC=$(Q ec2 create-vpc --cidr-block 10.0.0.0/16 --query Vpc.VpcId)
S1=$(Q ec2 create-subnet --vpc-id $VPC --cidr-block 10.0.1.0/24 --availability-zone ap-southeast-1a --query Subnet.SubnetId)
S2=$(Q ec2 create-subnet --vpc-id $VPC --cidr-block 10.0.2.0/24 --availability-zone ap-southeast-1b --query Subnet.SubnetId)
SG=$(Q ec2 create-security-group --group-name app --description app --vpc-id $VPC --query GroupId)
aws ecs create-cluster --cluster-name order-cluster > /dev/null
aws ecs register-task-definition --cli-input-json file:///work/task-definition.json > /dev/null
aws ecs create-service --cluster order-cluster --service-name order-api --task-definition order-api:1 --desired-count 2 --launch-type FARGATE \
  --network-configuration "awsvpcConfiguration={subnets=[$S1,$S2],securityGroups=[$SG],assignPublicIp=DISABLED}" \
  --deployment-configuration "minimumHealthyPercent=100,maximumPercent=200,deploymentCircuitBreaker={enable=true,rollback=true}" > /dev/null
echo "service runs revision: $(service_revision)  (image $(image_of order-api:1))"

echo
echo "=== 2. The deploy: register revision 2 with the new image, point the service at it ==="
sed "s#$OLD_IMAGE#$NEW_IMAGE#" /work/task-definition.json > /tmp/rendered.json
aws ecs register-task-definition --cli-input-json file:///tmp/rendered.json > /dev/null
aws ecs update-service --cluster order-cluster --service order-api --task-definition order-api:2 > /dev/null
echo "service runs revision: $(service_revision)  (image $(image_of order-api:2))"

echo
echo "=== 3. The rollback: point the service back at revision 1 ==="
aws ecs update-service --cluster order-cluster --service order-api --task-definition order-api:1 > /dev/null
echo "service runs revision: $(service_revision)  (image $(image_of order-api:1))"

echo
echo "=== 4. What is left in the registry afterwards ==="
for r in 1 2; do echo "revision $r: image $(image_of order-api:$r), status $(Q ecs describe-task-definition --task-definition order-api:$r --query 'taskDefinition.status')"; done
