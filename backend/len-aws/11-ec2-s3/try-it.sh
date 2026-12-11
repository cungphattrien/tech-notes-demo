#!/bin/sh
# Simulates the steps that build an EC2 instance running order-api: a bucket for the build, a role for EC2 that can only read that bucket,
# an SSH key pair, a security group, then run-instances with user-data.
Q() { aws "$@" --output text; }
BUCKET=moc-order-api-releases

echo "=== 1. S3: a bucket for the build, and upload the jar ==="
aws s3api create-bucket --bucket $BUCKET --create-bucket-configuration LocationConstraint=ap-southeast-1 > /dev/null
aws s3 cp --only-show-errors /artifact/order-api-0.0.1-SNAPSHOT.jar s3://$BUCKET/order-api.jar
aws s3 ls s3://$BUCKET

echo
echo "=== 2. IAM: a role for EC2 that can only read that bucket, wrapped in an instance profile ==="
aws iam create-role --role-name order-api-ec2 --assume-role-policy-document file:///work/ec2-trust-policy.json > /dev/null
aws iam put-role-policy --role-name order-api-ec2 --policy-name read-jar --policy-document file:///work/jar-read-policy.json
aws iam create-instance-profile --instance-profile-name order-api-ec2 > /dev/null
aws iam add-role-to-instance-profile --instance-profile-name order-api-ec2 --role-name order-api-ec2
echo "role inside the instance profile: $(Q iam get-instance-profile --instance-profile-name order-api-ec2 --query 'InstanceProfile.Roles[0].RoleName')"

echo
echo "=== 3. Network, SSH key and virtual machine ==="
VPC=$(Q ec2 create-vpc --cidr-block 10.0.0.0/16 --query Vpc.VpcId)
SUB=$(Q ec2 create-subnet --vpc-id $VPC --cidr-block 10.0.11.0/24 --query Subnet.SubnetId)
SG=$(Q ec2 create-security-group --group-name sg-app --description app --vpc-id $VPC --query GroupId)
aws ec2 authorize-security-group-ingress --group-id $SG --protocol tcp --port 8080 --cidr 10.0.1.0/24 > /dev/null
aws ec2 create-key-pair --key-name order-api --query KeyFingerprint --output text > /dev/null
ID=$(Q ec2 run-instances --image-id ami-12345678 --instance-type t3.micro --key-name order-api \
      --subnet-id $SUB --security-group-ids $SG --iam-instance-profile Name=order-api-ec2 \
      --user-data file:///work/user-data.sh --query 'Instances[0].InstanceId')
aws ec2 describe-instances --instance-ids $ID \
  --query 'Reservations[0].Instances[0].[InstanceType,State.Name,KeyName,IamInstanceProfile.Arn,SubnetId==`'$SUB'`]' --output text \
  | awk '{ print "instance type: " $1 "\nstate: " $2 "\nkey pair: " $3 "\ninstance profile: " $4 "\nin the chosen subnet: " $5 }'
echo "user-data attached to the instance: $(Q ec2 describe-instance-attribute --instance-id $ID --attribute userData --query UserData.Value | base64 -d | head -1)"
