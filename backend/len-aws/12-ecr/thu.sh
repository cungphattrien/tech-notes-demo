#!/bin/sh
# Mô phỏng ECR bằng moto: tạo repository cho order-api với tag bất biến và quét khi push, gắn chính sách vòng đời,
# lấy token đăng nhập, đẩy hai manifest giả để thử tag bất biến.
Q() { aws "$@" --output text; }

echo "=== 1. Tạo repository: tag bất biến, quét khi push ==="
aws ecr create-repository --repository-name order-api --image-tag-mutability IMMUTABLE \
  --image-scanning-configuration scanOnPush=true --query 'repository.[repositoryName,repositoryUri,imageTagMutability,imageScanningConfiguration.scanOnPush]' --output text \
  | awk '{ print "tên: " $1 "\nURI: " $2 "\ntag: " $3 "\nquét khi push: " $4 }'

echo
echo "=== 2. Chính sách vòng đời: dọn image cũ ==="
aws ecr put-lifecycle-policy --repository-name order-api --lifecycle-policy-text file:///work/chinh-sach-vong-doi.json > /dev/null
aws ecr get-lifecycle-policy --repository-name order-api --query lifecyclePolicyText --output text | grep -o '"description": "[^"]*"'

echo
echo "=== 3. Token đăng nhập cho docker ==="
TOKEN=$(Q ecr get-login-password)
[ -n "$TOKEN" ] && echo "đã lấy được token (giá trị bị giấu; trên ECR thật dùng với: docker login --username AWS --password-stdin <registry>)"

echo
echo "=== 4. Đẩy tag v1 hai lần: lần hai phải bị từ chối vì tag bất biến ==="
aws ecr put-image --repository-name order-api --image-tag v1 --image-manifest file:///work/manifest.json --query image.imageId.imageTag --output text
aws ecr put-image --repository-name order-api --image-tag v1 --image-manifest file:///work/manifest.json 2>&1 | tail -1 | cut -c1-260
