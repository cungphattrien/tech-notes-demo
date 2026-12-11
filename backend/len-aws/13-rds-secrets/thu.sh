#!/bin/sh
# Dựng bằng AWS CLI trên moto: một DB instance RDS và hai secret. Không có database RDS nào được tạo.
echo "=== 1. RDS: DB instance riêng tư, để RDS tự quản lý mật khẩu bản chủ ==="
aws rds create-db-instance --db-instance-identifier order-db --engine postgres --db-instance-class db.t4g.micro \
  --allocated-storage 20 --master-username moc --manage-master-user-password --no-publicly-accessible > /dev/null
aws rds describe-db-instances --db-instance-identifier order-db \
  --query 'DBInstances[0].[DBInstanceStatus,Engine,DBInstanceClass,PubliclyAccessible,MultiAZ,Endpoint.Address]' --output text \
  | awk '{ print "trạng thái: " $1 " (do moto trả lời)\nengine: " $2 "\nloại máy: " $3 "\ncông khai: " $4 "\nmulti-AZ: " $5 "\nendpoint: " $6 }'
ARN=$(aws rds describe-db-instances --db-instance-identifier order-db --query 'DBInstances[0].MasterUserSecret.SecretArn' --output text)
echo "secret do RDS tạo: $(echo "$ARN" | sed 's/-[A-Za-z0-9]*$//' | cut -c1-80)..."

echo
echo "=== 2. Secrets Manager: secret của ứng dụng (mật khẩu của db thật trong Docker) ==="
aws secretsmanager create-secret --name order-api/db \
  --secret-string "{\"username\":\"moc\",\"password\":\"$DB_PASSWORD\",\"host\":\"db\",\"port\":\"5432\",\"dbname\":\"moc\"}" > /dev/null
aws secretsmanager describe-secret --secret-id order-api/db --query '[Name,ARN]' --output text | awk '{ print "tên: " $1 }'
echo "các trường trong secret: $(aws secretsmanager get-secret-value --secret-id order-api/db --query SecretString --output text | grep -o '"[a-z]*":' | tr -d '":' | tr '\n' ' ')"
echo "độ dài mật khẩu trong secret: $(aws secretsmanager get-secret-value --secret-id order-api/db --query SecretString --output text | sed 's/.*"password":"\([^"]*\)".*/\1/' | tr -d '\n' | wc -c) ký tự (không in giá trị)"
