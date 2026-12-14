#!/bin/sh
# Simulates, with moto, the DNS and HTTPS part of order-api: a hosted zone, a certificate with DNS validation, an alias record to the ALB,
# an HTTPS listener with the certificate and a redirect from port 80 to 443. Moto stores the configuration; it serves no DNS and no TLS.
Q() { aws "$@" --output text; }
DOMAIN=api.moc-shop.example

echo "=== 1. An ALB to point at (a short version of part 14) ==="
VPC=$(Q ec2 create-vpc --cidr-block 10.0.0.0/16 --query Vpc.VpcId)
S1=$(Q ec2 create-subnet --vpc-id $VPC --cidr-block 10.0.1.0/24 --availability-zone ap-southeast-1a --query Subnet.SubnetId)
S2=$(Q ec2 create-subnet --vpc-id $VPC --cidr-block 10.0.2.0/24 --availability-zone ap-southeast-1b --query Subnet.SubnetId)
SG=$(Q ec2 create-security-group --group-name alb --description alb --vpc-id $VPC --query GroupId)
ALB=$(Q elbv2 create-load-balancer --name order-api-alb --subnets $S1 $S2 --security-groups $SG --query 'LoadBalancers[0].LoadBalancerArn')
TG=$(Q elbv2 create-target-group --name order-api-tg --protocol HTTP --port 8080 --vpc-id $VPC --target-type ip --health-check-path /health --query 'TargetGroups[0].TargetGroupArn')
ALB_DNS=$(Q elbv2 describe-load-balancers --names order-api-alb --query 'LoadBalancers[0].DNSName')
ALB_ZONE=$(Q elbv2 describe-load-balancers --names order-api-alb --query 'LoadBalancers[0].CanonicalHostedZoneId')
echo "ALB DNS name: $ALB_DNS"

echo
echo "=== 2. A hosted zone for the domain ==="
ZONE=$(Q route53 create-hosted-zone --name moc-shop.example --caller-reference zone-1 --query 'HostedZone.Id' | sed 's#/hostedzone/##')
echo "zone: moc-shop.example"
echo "records after creation: $(aws route53 list-resource-record-sets --hosted-zone-id $ZONE --query 'ResourceRecordSets[].[Type]' --output text | tr '\n' ' ')(NS and SOA are created by Route 53)"

echo
echo "=== 3. Request a certificate and prove we own the domain with DNS ==="
CERT=$(Q acm request-certificate --domain-name $DOMAIN --validation-method DNS --query CertificateArn)
sleep 1
echo "status right after the request: $(Q acm describe-certificate --certificate-arn $CERT --query Certificate.Status)"
RR=$(aws acm describe-certificate --certificate-arn $CERT --query 'Certificate.DomainValidationOptions[0].ResourceRecord.[Name,Type,Value]' --output text)
VNAME=$(echo "$RR" | awk '{print $1}'); VTYPE=$(echo "$RR" | awk '{print $2}'); VVALUE=$(echo "$RR" | awk '{print $3}')
echo "ACM asks for this DNS record: type $VTYPE, name $VNAME"
cat > /tmp/validation.json <<JSON
{"Changes":[{"Action":"UPSERT","ResourceRecordSet":{"Name":"$VNAME","Type":"$VTYPE","TTL":300,"ResourceRecords":[{"Value":"$VVALUE"}]}}]}
JSON
aws route53 change-resource-record-sets --hosted-zone-id $ZONE --change-batch file:///tmp/validation.json > /dev/null
echo "added the validation record to the zone"
for i in 1 2 3 4 5 6 7 8 9 10; do
  STATUS=$(Q acm describe-certificate --certificate-arn $CERT --query Certificate.Status)
  [ "$STATUS" = ISSUED ] && break
  sleep 1
done
echo "status after the validation record exists: $STATUS (moto flips it after a few seconds; real ACM checks the DNS itself)"

echo
echo "=== 4. Point the domain at the ALB with an alias record ==="
cat > /tmp/alias.json <<JSON
{"Changes":[{"Action":"UPSERT","ResourceRecordSet":{"Name":"$DOMAIN","Type":"A","AliasTarget":{"HostedZoneId":"$ALB_ZONE","DNSName":"$ALB_DNS","EvaluateTargetHealth":true}}}]}
JSON
aws route53 change-resource-record-sets --hosted-zone-id $ZONE --change-batch file:///tmp/alias.json > /dev/null
aws route53 list-resource-record-sets --hosted-zone-id $ZONE --query "ResourceRecordSets[?Name=='$DOMAIN.'].[Type,AliasTarget.DNSName,AliasTarget.EvaluateTargetHealth]" --output text \
  | awk '{ print "record " $1 " (alias) -> " $2 ", evaluate target health: " $3 }'

echo
echo "=== 5. The ALB listeners: HTTPS with the certificate, and HTTP that redirects ==="
aws elbv2 create-listener --load-balancer-arn $ALB --protocol HTTPS --port 443 --certificates CertificateArn=$CERT \
  --ssl-policy ELBSecurityPolicy-TLS13-1-2-2021-06 --default-actions Type=forward,TargetGroupArn=$TG > /dev/null
aws elbv2 create-listener --load-balancer-arn $ALB --protocol HTTP --port 80 \
  --default-actions 'Type=redirect,RedirectConfig={Protocol=HTTPS,Port=443,StatusCode=HTTP_301}' > /dev/null
aws elbv2 describe-listeners --load-balancer-arn $ALB --query 'Listeners[].[Port,Protocol,DefaultActions[0].Type]' --output text | sort -n \
  | awk '{ print "listener " $1 " " $2 " -> " $3 }'
echo "certificate on the 443 listener is the one issued for $DOMAIN: $([ "$(aws elbv2 describe-listeners --load-balancer-arn $ALB --query 'Listeners[?Port==`443`].Certificates[0].CertificateArn' --output text)" = "$CERT" ] && echo yes || echo no)"
echo "redirect on port 80: $(aws elbv2 describe-listeners --load-balancer-arn $ALB --query 'Listeners[?Port==`80`].DefaultActions[0].RedirectConfig.[Protocol,Port,StatusCode]' --output text)"
