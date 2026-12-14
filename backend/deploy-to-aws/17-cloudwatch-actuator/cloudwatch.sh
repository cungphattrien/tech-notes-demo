#!/bin/sh
# Simulates with moto what the awslogs driver and a custom metric do in CloudWatch, then creates an alarm and reads everything back.
# Moto stores what it is given; it does not evaluate alarms or run Logs Insights queries. Nothing here proves how real CloudWatch behaves.
Q() { aws "$@" --output text; }
GROUP=/ecs/order-api
NOW_MS=$(( $(date +%s) * 1000 ))

echo "=== 1. Logs: a log group with 30 days of retention, and the real log line of the app put into it ==="
aws logs create-log-group --log-group-name $GROUP
aws logs put-retention-policy --log-group-name $GROUP --retention-in-days 30
aws logs create-log-stream --log-group-name $GROUP --log-stream-name ecs/order-api/task-a
MESSAGE=$(cat /work/app-log-line.json)
aws logs put-log-events --log-group-name $GROUP --log-stream-name ecs/order-api/task-a \
  --log-events "[{\"timestamp\": $NOW_MS, \"message\": $(printf '%s' "$MESSAGE" | sed 's/\\/\\\\/g; s/"/\\"/g; s/^/"/; s/$/"/')}]" > /dev/null
echo "retention of the group: $(Q logs describe-log-groups --log-group-name-prefix $GROUP --query 'logGroups[0].retentionInDays') days"
echo "events found by the filter pattern \"created\": $(Q logs filter-log-events --log-group-name $GROUP --filter-pattern created --query 'length(events)')"
echo "message of the first event:"
Q logs filter-log-events --log-group-name $GROUP --query 'events[0].message'

echo
echo "=== 2. A custom metric: OrdersCreated, 12 orders in this minute ==="
aws cloudwatch put-metric-data --namespace Moc/OrderApi --metric-name OrdersCreated --dimensions Service=order-api --value 12 --unit Count
echo "read back (Sum over the last 5 minutes): $(Q cloudwatch get-metric-statistics --namespace Moc/OrderApi --metric-name OrdersCreated --dimensions Name=Service,Value=order-api \
  --start-time $(date -u -d '-5 minutes' +%Y-%m-%dT%H:%M:%SZ) --end-time $(date -u -d '+1 minute' +%Y-%m-%dT%H:%M:%SZ) --period 60 --statistics Sum --query 'Datapoints[0].Sum')"

echo
echo "=== 3. An alarm: 2 or more 5xx responses from the targets in 3 of 3 minutes ==="
aws cloudwatch put-metric-alarm --alarm-name order-api-5xx --namespace AWS/ApplicationELB --metric-name HTTPCode_Target_5XX_Count \
  --dimensions Name=LoadBalancer,Value=app/order-alb/0123456789abcdef --statistic Sum --period 60 --evaluation-periods 3 --datapoints-to-alarm 3 \
  --threshold 2 --comparison-operator GreaterThanOrEqualToThreshold --treat-missing-data notBreaching
Q cloudwatch describe-alarms --alarm-names order-api-5xx --query 'MetricAlarms[0].[AlarmName,Statistic,Period,EvaluationPeriods,DatapointsToAlarm,Threshold,ComparisonOperator,TreatMissingData,StateValue]'
echo "(moto does not evaluate alarms: the state below stays as it was created)"
echo "state: $(Q cloudwatch describe-alarms --alarm-names order-api-5xx --query 'MetricAlarms[0].StateValue')"
aws cloudwatch set-alarm-state --alarm-name order-api-5xx --state-value ALARM --state-reason "set by hand in the lab"
echo "state after set-alarm-state by hand: $(Q cloudwatch describe-alarms --alarm-names order-api-5xx --query 'MetricAlarms[0].StateValue')"
