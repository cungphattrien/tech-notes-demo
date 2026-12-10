#!/bin/sh
# Dựng mạng cho order-api: VPC 10.0.0.0/16, một subnet public (cho ALB), hai subnet private (cho app và database),
# cổng internet, hai bảng định tuyến và ba security group nối nhau.
Q() { aws "$@" --output text; }

echo "=== 1. VPC và các subnet ==="
VPC=$(Q ec2 create-vpc --cidr-block 10.0.0.0/16 --query Vpc.VpcId)
PUB=$(Q ec2 create-subnet --vpc-id $VPC --cidr-block 10.0.1.0/24 --availability-zone ap-southeast-1a --query Subnet.SubnetId)
APP=$(Q ec2 create-subnet --vpc-id $VPC --cidr-block 10.0.11.0/24 --availability-zone ap-southeast-1a --query Subnet.SubnetId)
DB=$(Q ec2 create-subnet --vpc-id $VPC --cidr-block 10.0.21.0/24 --availability-zone ap-southeast-1a --query Subnet.SubnetId)
aws ec2 describe-subnets --filters Name=vpc-id,Values=$VPC --query 'Subnets[].[CidrBlock,AvailabilityZone]' --output text | sort

echo
echo "=== 2. Subnet vượt ngoài VPC hoặc chồng lên subnet khác thì bị từ chối ==="
aws ec2 create-subnet --vpc-id $VPC --cidr-block 192.168.0.0/24 2>&1 | tail -1
aws ec2 create-subnet --vpc-id $VPC --cidr-block 10.0.1.128/25 2>&1 | tail -1

echo
echo "=== 3. Cổng internet và bảng định tuyến: subnet nào là public? ==="
IGW=$(Q ec2 create-internet-gateway --query InternetGateway.InternetGatewayId)
aws ec2 attach-internet-gateway --internet-gateway-id $IGW --vpc-id $VPC
RT_PUB=$(Q ec2 create-route-table --vpc-id $VPC --query RouteTable.RouteTableId)
RT_PRI=$(Q ec2 create-route-table --vpc-id $VPC --query RouteTable.RouteTableId)
aws ec2 create-route --route-table-id $RT_PUB --destination-cidr-block 0.0.0.0/0 --gateway-id $IGW > /dev/null
aws ec2 associate-route-table --route-table-id $RT_PUB --subnet-id $PUB > /dev/null
aws ec2 associate-route-table --route-table-id $RT_PRI --subnet-id $APP > /dev/null
aws ec2 associate-route-table --route-table-id $RT_PRI --subnet-id $DB > /dev/null
for S in $PUB $APP $DB; do
  CIDR=$(Q ec2 describe-subnets --subnet-ids $S --query 'Subnets[0].CidrBlock')
  RT=$(Q ec2 describe-route-tables --filters Name=association.subnet-id,Values=$S --query 'RouteTables[0].RouteTableId')
  DEN=$(Q ec2 describe-route-tables --route-table-ids $RT --query "RouteTables[0].Routes[?DestinationCidrBlock=='0.0.0.0/0'].GatewayId")
  if [ -n "$DEN" ]; then echo "$CIDR: có đường 0.0.0.0/0 tới $DEN => public"; else echo "$CIDR: không có đường ra internet => private"; fi
done

echo
echo "=== 4. Security group nối nhau: internet -> ALB -> app -> database ==="
SG_ALB=$(Q ec2 create-security-group --group-name sg-alb --description alb --vpc-id $VPC --query GroupId)
SG_APP=$(Q ec2 create-security-group --group-name sg-app --description app --vpc-id $VPC --query GroupId)
SG_DB=$(Q ec2 create-security-group --group-name sg-db --description db --vpc-id $VPC --query GroupId)
aws ec2 authorize-security-group-ingress --group-id $SG_ALB --protocol tcp --port 443 --cidr 0.0.0.0/0 > /dev/null
aws ec2 authorize-security-group-ingress --group-id $SG_APP --protocol tcp --port 8080 --source-group $SG_ALB > /dev/null
aws ec2 authorize-security-group-ingress --group-id $SG_DB --protocol tcp --port 5432 --source-group $SG_APP > /dev/null
for G in sg-alb sg-app sg-db; do
  ID=$(Q ec2 describe-security-groups --filters Name=group-name,Values=$G Name=vpc-id,Values=$VPC --query 'SecurityGroups[0].GroupId')
  aws ec2 describe-security-groups --group-ids $ID --query 'SecurityGroups[0].IpPermissions[0].[FromPort,IpRanges[0].CidrIp,UserIdGroupPairs[0].GroupId]' --output text \
    | awk -v g=$G -v alb=$SG_ALB -v app=$SG_APP '{ nguon=$2; if ($2=="None") nguon=($3==alb?"sg-alb":($3==app?"sg-app":$3)); print g ": cho cổng " $1 " từ " nguon }'
done
