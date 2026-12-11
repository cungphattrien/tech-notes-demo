#!/bin/sh
# Mô phỏng các bước dựng một EC2 chạy order-api: bucket chứa bản build, role cho EC2 chỉ đọc bucket đó,
# cặp khóa SSH, security group, rồi run-instances kèm user-data.
Q() { aws "$@" --output text; }
BUCKET=moc-order-api-ban-dung

echo "=== 1. S3: bucket chứa bản build và tải jar lên ==="
aws s3api create-bucket --bucket $BUCKET --create-bucket-configuration LocationConstraint=ap-southeast-1 > /dev/null
aws s3 cp --only-show-errors /artifact/order-api-0.0.1-SNAPSHOT.jar s3://$BUCKET/order-api.jar
aws s3 ls s3://$BUCKET

echo
echo "=== 2. IAM: role cho EC2 chỉ được đọc bucket đó, bọc trong instance profile ==="
aws iam create-role --role-name order-api-ec2 --assume-role-policy-document file:///work/vai-tro-ec2.json > /dev/null
aws iam put-role-policy --role-name order-api-ec2 --policy-name doc-jar --policy-document file:///work/chinh-sach-doc-jar.json
aws iam create-instance-profile --instance-profile-name order-api-ec2 > /dev/null
aws iam add-role-to-instance-profile --instance-profile-name order-api-ec2 --role-name order-api-ec2
echo "role gắn trong instance profile: $(Q iam get-instance-profile --instance-profile-name order-api-ec2 --query 'InstanceProfile.Roles[0].RoleName')"

echo
echo "=== 3. Mạng, khóa SSH và máy ảo ==="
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
  | awk '{ print "loại máy: " $1 "\ntrạng thái: " $2 "\ncặp khóa: " $3 "\ninstance profile: " $4 "\nnằm đúng subnet đã chọn: " $5 }'
echo "user-data đã gắn vào máy: $(Q ec2 describe-instance-attribute --instance-id $ID --attribute userData --query UserData.Value | base64 -d | head -1)"
