#!/bin/sh
# Builds with the AWS CLI on moto: one RDS DB instance and two secrets. No RDS database is actually created.
echo "=== 1. RDS: private DB instance, let RDS manage the master password ==="
aws rds create-db-instance --db-instance-identifier order-db --engine postgres --db-instance-class db.t4g.micro \
  --allocated-storage 20 --master-username moc --manage-master-user-password --no-publicly-accessible > /dev/null
aws rds describe-db-instances --db-instance-identifier order-db \
  --query 'DBInstances[0].[DBInstanceStatus,Engine,DBInstanceClass,PubliclyAccessible,MultiAZ,Endpoint.Address]' --output text \
  | awk '{ print "status: " $1 " (answered by moto)\nengine: " $2 "\ninstance class: " $3 "\npublic: " $4 "\nmulti-AZ: " $5 "\nendpoint: " $6 }'
ARN=$(aws rds describe-db-instances --db-instance-identifier order-db --query 'DBInstances[0].MasterUserSecret.SecretArn' --output text)
echo "secret created by RDS: $(echo "$ARN" | sed 's/-[A-Za-z0-9]*$//' | cut -c1-80)..."

echo
echo "=== 2. Secrets Manager: the application's secret (the password of the real db in Docker) ==="
aws secretsmanager create-secret --name order-api/db \
  --secret-string "{\"username\":\"moc\",\"password\":\"$DB_PASSWORD\",\"host\":\"db\",\"port\":\"5432\",\"dbname\":\"moc\"}" > /dev/null
aws secretsmanager describe-secret --secret-id order-api/db --query '[Name,ARN]' --output text | awk '{ print "name: " $1 }'
echo "fields in the secret: $(aws secretsmanager get-secret-value --secret-id order-api/db --query SecretString --output text | grep -o '"[a-z]*":' | tr -d '":' | tr '\n' ' ')"
echo "password length in the secret: $(aws secretsmanager get-secret-value --secret-id order-api/db --query SecretString --output text | sed 's/.*"password":"\([^"]*\)".*/\1/' | tr -d '\n' | wc -c) characters (value not printed)"
