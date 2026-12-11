#!/bin/sh
# Simulates ECR with moto: creates a repository for order-api with immutable tags and scan on push, attaches a lifecycle policy,
# gets a login token, pushes the same manifest twice to try immutable tags.
Q() { aws "$@" --output text; }

echo "=== 1. Create the repository: immutable tags, scan on push ==="
aws ecr create-repository --repository-name order-api --image-tag-mutability IMMUTABLE \
  --image-scanning-configuration scanOnPush=true --query 'repository.[repositoryName,repositoryUri,imageTagMutability,imageScanningConfiguration.scanOnPush]' --output text \
  | awk '{ print "name: " $1 "\nURI: " $2 "\ntags: " $3 "\nscan on push: " $4 }'

echo
echo "=== 2. Lifecycle policy: clean up old images ==="
aws ecr put-lifecycle-policy --repository-name order-api --lifecycle-policy-text file:///work/lifecycle-policy.json > /dev/null
aws ecr get-lifecycle-policy --repository-name order-api --query lifecyclePolicyText --output text | grep -o '"description": "[^"]*"'

echo
echo "=== 3. Login token for docker ==="
TOKEN=$(Q ecr get-login-password)
[ -n "$TOKEN" ] && echo "got a token (value hidden; on real ECR you use it with: docker login --username AWS --password-stdin <registry>)"

echo
echo "=== 4. Push tag v1 twice: the second push must be rejected because tags are immutable ==="
aws ecr put-image --repository-name order-api --image-tag v1 --image-manifest file:///work/manifest.json --query image.imageId.imageTag --output text
aws ecr put-image --repository-name order-api --image-tag v1 --image-manifest file:///work/manifest.json 2>&1 | tail -1 | cut -c1-260
