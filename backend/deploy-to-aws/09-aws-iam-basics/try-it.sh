#!/bin/sh
# Prepare with the temporary "admin" key (moto does not check the first 5 commands), then use the key of the read-only user.
export AWS_ACCESS_KEY_ID=admin AWS_SECRET_ACCESS_KEY=admin
echo "=== 1. Preparation (5 commands) ==="
aws s3api create-bucket --bucket moc-dish-photos --create-bucket-configuration LocationConstraint=ap-southeast-1 > /dev/null
aws iam create-user --user-name minh-photo-reader > /dev/null
POLICY_ARN=$(aws iam create-policy --policy-name read-only-moc-dish-photos --policy-document file:///work/s3-read-policy.json --query Policy.Arn --output text)
aws iam attach-user-policy --user-name minh-photo-reader --policy-arn "$POLICY_ARN"
KEY=$(aws iam create-access-key --user-name minh-photo-reader --query 'AccessKey.[AccessKeyId,SecretAccessKey]' --output text)
echo "created the bucket, the user, the policy $POLICY_ARN and one access key"
export AWS_ACCESS_KEY_ID=$(echo $KEY | cut -d' ' -f1) AWS_SECRET_ACCESS_KEY=$(echo $KEY | cut -d' ' -f2)
echo "this lesson tries with: $AWS_ACCESS_KEY_ID"
echo "dish photo" > /tmp/photo.txt
echo
echo "=== 2. Use the key of the read-only user ==="
echo "--- sts get-caller-identity"
aws sts get-caller-identity
echo "--- s3 ls s3://moc-dish-photos (read is allowed)"
aws s3 ls s3://moc-dish-photos && echo "OK, the bucket can be read (it is empty)"
echo "--- s3 cp to the bucket (write is not allowed)"
aws s3 cp /tmp/photo.txt s3://moc-dish-photos/photo.txt 2>&1 | tail -2
echo "--- iam list-users (IAM is not allowed)"
aws iam list-users 2>&1 | tail -2
