#!/usr/bin/env bash
# Every number quoted when telling the project story must point at a line in a sample output of this demo repository.
# This checks that each quoted string still exists in the file it came from. Run: bash trace-numbers.sh
set -u
cd "$(dirname "$0")/.."   # backend/deploy-to-aws
DATA=../data-and-performance
missing=0
check() {   # check "<claim>" "<file>" "<exact text in that file>"
  if line=$(grep -n -F -m1 -- "$3" "$2" 2>/dev/null); then
    printf 'ok       %-58s %s:%s\n' "$1" "$2" "${line%%:*}"
  else
    printf 'MISSING  %-58s %s  (looked for: %s)\n' "$1" "$2" "$3"; missing=1
  fi
}
check "image built from a JDK, copied jar: 648 MB"         04-docker-spring-boot/sample-output.txt      "order-api:1   4dfde518a252        648MB"
check "image built inside the image: 830 MB"               04-docker-spring-boot/sample-output.txt      "order-api:2   48b55a8f5346        830MB"
check "multi-stage image: 513 MB"                          05-docker-multi-stage/sample-output.txt      "order-api:two-stage         a2aa01d58653        513MB"
check "Spring Boot starts in about 2 s (task-a)"           14-ecs-fargate-alb/sample-output.txt         "task-a: Started OrderApiApplication in 2.199 seconds"
check "killing one task: 9 of 285 requests failed"         14-ecs-fargate-alb/sample-output.txt         "requests after the kill: 285, failed: 9"
check "the task takes traffic again after 7 s"             14-ecs-fargate-alb/sample-output.txt         "task-b receives traffic again after 7 s"
check "Redis down: readiness answers 503"                  17-cloudwatch-actuator/try-it-output.txt     "/actuator/health/readiness         503"
# liveness answers 200 both before and after Redis is stopped, so look only at the "Redis stopped" part of the output
if sed -n '/=== 2\./,/=== 3\./p' 17-cloudwatch-actuator/try-it-output.txt | grep -q -F "/actuator/health/liveness          200"; then
  printf 'ok       %-58s %s\n' "Redis down: liveness still answers 200" "17-cloudwatch-actuator/try-it-output.txt (part 2)"
else
  printf 'MISSING  Redis down: liveness still answers 200\n'; missing=1
fi
check "cache hit rate with a per-dish key: 99.0%"          $DATA/16-micrometer-cache-queue/sample-output.txt "menu-by-item           hit 19801, miss 200, hit rate 99.0%"
check "cache hit rate with a per-dish-and-customer key"    $DATA/16-micrometer-cache-queue/sample-output.txt "hit rate 14.5%"
check "queue depth after 10 s of 300 in, 200 out: 1009"    $DATA/16-micrometer-cache-queue/sample-output.txt "t=10s  depth 1009.0"
check "monthly estimate"                                   18-project-summary/cost-output.txt           "TOTAL per month"
check "NAT gateway share of the estimate"                  18-project-summary/cost-output.txt           "Of which the NAT gateway: 43.37 USD"
exit $missing
