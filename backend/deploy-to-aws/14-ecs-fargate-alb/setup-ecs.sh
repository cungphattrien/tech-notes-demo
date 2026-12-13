#!/bin/sh
# Simulates the ECS Fargate + ALB setup of order-api with moto: network, ALB, target group, listener, cluster, task definition and a service.
# Moto stores the configuration and answers the API; it starts no containers and forwards no traffic.
Q() { aws "$@" --output text; }

echo "=== 1. Network: a VPC and two subnets in two availability zones, two security groups ==="
VPC=$(Q ec2 create-vpc --cidr-block 10.0.0.0/16 --query Vpc.VpcId)
S1=$(Q ec2 create-subnet --vpc-id $VPC --cidr-block 10.0.1.0/24 --availability-zone ap-southeast-1a --query Subnet.SubnetId)
S2=$(Q ec2 create-subnet --vpc-id $VPC --cidr-block 10.0.2.0/24 --availability-zone ap-southeast-1b --query Subnet.SubnetId)
SG_ALB=$(Q ec2 create-security-group --group-name alb --description "internet to ALB" --vpc-id $VPC --query GroupId)
SG_APP=$(Q ec2 create-security-group --group-name app --description "ALB to tasks" --vpc-id $VPC --query GroupId)
aws ec2 authorize-security-group-ingress --group-id $SG_ALB --protocol tcp --port 80 --cidr 0.0.0.0/0 > /dev/null
aws ec2 authorize-security-group-ingress --group-id $SG_APP --protocol tcp --port 8080 --source-group $SG_ALB > /dev/null
echo "subnets: $(aws ec2 describe-subnets --filters Name=vpc-id,Values=$VPC --query 'Subnets[].AvailabilityZone' --output text | tr '\t' ' ')"
SRC=$(aws ec2 describe-security-groups --group-ids $SG_APP --query 'SecurityGroups[0].IpPermissions[0].UserIdGroupPairs[0].GroupId' --output text)
[ "$SRC" = "$SG_ALB" ] && echo "app security group: port 8080 from the ALB security group only (no CIDR)"

echo
echo "=== 2. The Application Load Balancer, the target group (type ip) and the listener ==="
ALB=$(Q elbv2 create-load-balancer --name order-api-alb --subnets $S1 $S2 --security-groups $SG_ALB --scheme internet-facing --type application --query 'LoadBalancers[0].LoadBalancerArn')
TG=$(Q elbv2 create-target-group --name order-api-tg --protocol HTTP --port 8080 --vpc-id $VPC --target-type ip \
  --health-check-path /health --health-check-interval-seconds 10 --health-check-timeout-seconds 5 \
  --healthy-threshold-count 2 --unhealthy-threshold-count 3 --matcher HttpCode=200 --query 'TargetGroups[0].TargetGroupArn')
aws elbv2 create-listener --load-balancer-arn $ALB --protocol HTTP --port 80 --default-actions Type=forward,TargetGroupArn=$TG > /dev/null
aws elbv2 describe-load-balancers --names order-api-alb --query 'LoadBalancers[0].[Scheme,Type]' --output text | awk '{ print "ALB: " $1 ", " $2 }'
aws elbv2 describe-target-groups --names order-api-tg --query 'TargetGroups[0].[TargetType,Port,HealthCheckPath,HealthCheckIntervalSeconds,HealthyThresholdCount,UnhealthyThresholdCount]' --output text \
  | awk '{ print "target group: type " $1 ", port " $2 ", health check " $3 " every " $4 " s, healthy after " $5 " passes, unhealthy after " $6 " fails" }'

echo
echo "=== 3. The cluster and the task definition (task-definition.json) ==="
aws ecs create-cluster --cluster-name order-cluster > /dev/null
aws ecs register-task-definition --cli-input-json file:///work/task-definition.json > /dev/null
aws ecs describe-task-definition --task-definition order-api \
  --query 'taskDefinition.[family,revision,networkMode,cpu,memory,executionRoleArn,taskRoleArn]' --output text \
  | awk '{ print "family " $1 ":" $2 ", network mode " $3 ", cpu " $4 ", memory " $5 " MB\nexecution role: " $6 "\ntask role: " $7 }'
echo "secret injected as env var: $(aws ecs describe-task-definition --task-definition order-api --query 'taskDefinition.containerDefinitions[0].secrets[0].name' --output text) (value is an ARN, not the password)"

echo
echo "=== 4. The service: 2 tasks behind the target group ==="
aws ecs create-service --cluster order-cluster --service-name order-api --task-definition order-api --desired-count 2 --launch-type FARGATE \
  --network-configuration "awsvpcConfiguration={subnets=[$S1,$S2],securityGroups=[$SG_APP],assignPublicIp=DISABLED}" \
  --load-balancers "targetGroupArn=$TG,containerName=order-api,containerPort=8080" \
  --health-check-grace-period-seconds 90 \
  --deployment-configuration "minimumHealthyPercent=100,maximumPercent=200,deploymentCircuitBreaker={enable=true,rollback=true}" > /dev/null
aws ecs describe-services --cluster order-cluster --services order-api \
  --query 'services[0].[serviceName,status,desiredCount,runningCount,pendingCount,launchType,deploymentController.type]' --output text \
  | awk '{ print "service " $1 ": " $2 ", desired " $3 ", running " $4 ", pending " $5 " (moto starts no tasks), " $6 ", deployment controller " $7 }'
aws ecs describe-services --cluster order-cluster --services order-api --query 'services[0].loadBalancers[0].[containerName,containerPort]' --output text | awk '{ print "registered with the target group as container " $1 ", port " $2 }'
echo "the grace period and the rolling update settings were accepted by the CLI, but moto does not return them in describe-services"
