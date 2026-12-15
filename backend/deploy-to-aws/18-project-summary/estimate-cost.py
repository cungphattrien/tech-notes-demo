"""
Monthly list price of the order-api architecture from parts 10-16 of the series, read from AWS's public price list files.
Prices come from https://pricing.us-east-1.amazonaws.com (the "bulk" price list files, region ap-southeast-1, on-demand).
Usage quantities are ASSUMPTIONS written below, not measurements: change them and run again.
Not included: free tier or credits, taxes, data transfer out to the internet, support plans, the domain name itself.
"""
import os
import sys
import urllib.request

import ijson

REGION = "ap-southeast-1"
BASE = "https://pricing.us-east-1.amazonaws.com/offers/v1.0/aws"
HOURS = 730  # hours in a month, the convention AWS uses on its price pages

# --- assumptions (the architecture is the one built in the series; the volumes are guesses for a quiet shop) ---
TASKS, VCPU, MEMORY_GB = 2, 0.5, 1.0  # task-definition.json of part 14: cpu 512, memory 1024, two tasks
ALB_COUNT, ALB_LCU = 1, 1.0           # one application load balancer, 1 LCU on average
NAT_COUNT, NAT_GB = 1, 5.0            # one NAT gateway for both subnets; 5 GB/month of image pulls and API calls
RDS_CLASS, RDS_GB = "db.t4g.micro", 20  # part 13: db.t4g.micro, 20 GB, single AZ, PostgreSQL
SECRETS = 1                           # the master password secret that RDS manages
LOG_GB = 1.0                          # 1 GB of logs ingested per month, kept 30 days (about 1 GB stored)
ECR_GB = 2.0                          # a few image versions
HOSTED_ZONES = 1


def fetch(offer, region=True):
    url = f"{BASE}/{offer}/current/{REGION + '/' if region else ''}index.json"
    path = f"/prices/{offer}.json"  # kept in a Docker volume, so a second run does not download 380 MB again
    if not os.path.exists(path):
        print(f"downloading {url}", file=sys.stderr)
        urllib.request.urlretrieve(url, path)
    return path


def price_list(offer, wanted, region=True):
    """wanted: {key: (usagetype, {attribute: value}, optional range filter)} -> {key: (price, unit, description)}"""
    path = fetch(offer, region)
    skus = {}
    with open(path, "rb") as f:
        meta = {}
        for k, v in ijson.kvitems(f, "products"):
            attrs = v.get("attributes", {})
            for key, (usagetype, extra) in wanted.items():
                if attrs.get("usagetype") == usagetype and all(attrs.get(a, v.get(a)) == b for a, b in extra.items()):
                    skus.setdefault(key, []).append((k, v.get("productFamily")))
    found = {}
    with open(path, "rb") as f:
        for sku, terms in ijson.kvitems(f, "terms.OnDemand"):
            for key, candidates in skus.items():
                if any(sku == c[0] for c in candidates):
                    for term in terms.values():
                        for dim in term["priceDimensions"].values():
                            usd = float(dim["pricePerUnit"]["USD"])
                            if usd > 0 and key not in found:  # the first non-free tier of the price list
                                found[key] = (usd, dim["unit"], dim["description"])
    with open(path, "rb") as f:
        published = next(ijson.items(f, "publicationDate"))
    return found, published


lines = []
published = {}


def add(label, quantity, unit_text, price):
    lines.append((label, quantity, unit_text, price, quantity * price))


ecs, published["AmazonECS"] = price_list("AmazonECS", {"vcpu": ("APS1-Fargate-vCPU-Hours:perCPU", {}), "mem": ("APS1-Fargate-GB-Hours", {})})
elb, published["AWSELB"] = price_list("AWSELB", {"alb": ("APS1-LoadBalancerUsage", {"productFamily": "Load Balancer-Application"}), "lcu": ("APS1-LCUUsage", {"productFamily": "Load Balancer-Application"})})
sm, published["AWSSecretsManager"] = price_list("AWSSecretsManager", {"secret": ("APS1-AWSSecretsManager-Secret", {})})
cw, published["AmazonCloudWatch"] = price_list("AmazonCloudWatch", {"ingest": ("APS1-DataProcessing-Bytes", {"productFamily": "Data Payload"}), "store": ("APS1-TimedStorage-ByteHrs", {})})
ecr, published["AmazonECR"] = price_list("AmazonECR", {"store": ("APS1-TimedStorage-ByteHrs", {})})
ec2, published["AmazonEC2"] = price_list("AmazonEC2", {"nat_h": ("APS1-NatGateway-Hours", {}), "nat_gb": ("APS1-NatGateway-Bytes", {})})
rds, published["AmazonRDS"] = price_list("AmazonRDS", {
    "db": (f"APS1-InstanceUsage:{RDS_CLASS}", {"databaseEngine": "PostgreSQL", "deploymentOption": "Single-AZ"}),
    "disk": ("APS1-RDS:GP3-Storage", {"databaseEngine": "PostgreSQL", "deploymentOption": "Single-AZ"}),
})
r53, published["AmazonRoute53"] = price_list("AmazonRoute53", {"zone": ("HostedZone", {})}, region=False)

add(f"ECS Fargate vCPU ({TASKS} tasks x {VCPU} vCPU)", TASKS * VCPU * HOURS, "vCPU-hours", ecs["vcpu"][0])
add(f"ECS Fargate memory ({TASKS} tasks x {MEMORY_GB:g} GB)", TASKS * MEMORY_GB * HOURS, "GB-hours", ecs["mem"][0])
add("Application Load Balancer, hours", ALB_COUNT * HOURS, "hours", elb["alb"][0])
add("Application Load Balancer, LCU", ALB_COUNT * ALB_LCU * HOURS, "LCU-hours", elb["lcu"][0])
add("NAT gateway, hours", NAT_COUNT * HOURS, "hours", ec2["nat_h"][0])
add("NAT gateway, data processed", NAT_GB, "GB", ec2["nat_gb"][0])
add(f"RDS PostgreSQL {RDS_CLASS}, single AZ", HOURS, "hours", rds["db"][0])
add(f"RDS storage gp3 {RDS_GB} GB", RDS_GB, "GB-months", rds["disk"][0])
add("Secrets Manager secret", SECRETS, "secrets", sm["secret"][0])
add("CloudWatch Logs ingestion", LOG_GB, "GB", cw["ingest"][0])
add("CloudWatch Logs storage", LOG_GB, "GB-months", cw["store"][0])
add("ECR storage", ECR_GB, "GB-months", ecr["store"][0])
add("Route 53 hosted zone", HOSTED_ZONES, "zones", r53["zone"][0])

print(f"Region {REGION}, on-demand list prices, {HOURS} hours a month")
print("Price list publication dates: " + ", ".join(f"{k} {v[:10]}" for k, v in published.items()))
print()
total = 0.0
for label, quantity, unit, price, cost in lines:
    print(f"{label:<48} {quantity:>9.2f} {unit:<10} x {price:<10.4f} = {cost:>8.2f} USD")
    total += cost
print(f"{'TOTAL per month':<48} {'':>9} {'':<10}   {'':<10}   {total:>8.2f} USD")
nat = sum(cost for label, *_rest, cost in lines if label.startswith("NAT"))
print()
print(f"Of which the NAT gateway: {nat:.2f} USD. Without it: {total - nat:.2f} USD")
print(f"Of which the two Fargate tasks: {sum(c for l, *_r, c in lines if l.startswith('ECS')):.2f} USD")
print(f"Of which the database (instance + storage): {sum(c for l, *_r, c in lines if l.startswith('RDS')):.2f} USD")
