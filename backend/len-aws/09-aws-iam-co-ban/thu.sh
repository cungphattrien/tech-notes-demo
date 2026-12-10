#!/bin/sh
# Chuẩn bị bằng khóa tạm của "quản trị" (moto không kiểm tra 6 lệnh đầu), rồi dùng khóa của người dùng chỉ được đọc.
export AWS_ACCESS_KEY_ID=quan-tri AWS_SECRET_ACCESS_KEY=quan-tri
echo "=== 1. Chuẩn bị (6 lệnh) ==="
aws s3api create-bucket --bucket moc-anh-mon --create-bucket-configuration LocationConstraint=ap-southeast-1 > /dev/null
aws iam create-user --user-name minh-doc-anh > /dev/null
POLICY_ARN=$(aws iam create-policy --policy-name chi-doc-moc-anh-mon --policy-document file:///work/chinh-sach-doc-s3.json --query Policy.Arn --output text)
aws iam attach-user-policy --user-name minh-doc-anh --policy-arn "$POLICY_ARN"
KEY=$(aws iam create-access-key --user-name minh-doc-anh --query 'AccessKey.[AccessKeyId,SecretAccessKey]' --output text)
echo "đã tạo bucket, người dùng, chính sách $POLICY_ARN và một access key"
export AWS_ACCESS_KEY_ID=$(echo $KEY | cut -d' ' -f1) AWS_SECRET_ACCESS_KEY=$(echo $KEY | cut -d' ' -f2)
echo "bài này thử với: $AWS_ACCESS_KEY_ID"
echo "ảnh món" > /tmp/anh.txt
echo
echo "=== 2. Dùng khóa của người dùng chỉ được đọc ==="
echo "--- sts get-caller-identity"
aws sts get-caller-identity
echo "--- s3 ls s3://moc-anh-mon (được phép đọc)"
aws s3 ls s3://moc-anh-mon && echo "OK, bucket đọc được (đang rỗng)"
echo "--- s3 cp lên bucket (không được phép ghi)"
aws s3 cp /tmp/anh.txt s3://moc-anh-mon/anh.txt 2>&1 | tail -2
echo "--- iam list-users (không được phép dùng IAM)"
aws iam list-users 2>&1 | tail -2
