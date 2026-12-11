#!/bin/sh
# Run after `docker compose up -d` has finished and the app has started. Needs curl.
APP=http://localhost:8083
MAIL=http://localhost:8026
call()         { curl -s -o /dev/null -w "%{http_code} %{time_total}" -X POST "$1"; }
count_mails()  { curl -s $MAIL/api/v1/messages | sed 's/.*"messages_count":\([0-9]*\).*/\1/'; }
count_queue()  { docker exec moc-email-rabbit rabbitmqctl list_queues -q name messages | grep "^$1\s" | cut -f2; }

curl -s -X DELETE $MAIL/api/v1/messages > /dev/null
echo "=== 1. Send the email inside the request (the email server is slow, 2 seconds) ==="
set -- $(call "$APP/api/orders/sync?email=an@moc.vn&item=milk-coffee")
echo "sync: HTTP $1, the customer waits $2 seconds"
echo
echo "=== 2. Put the job in the queue and answer right away ==="
set -- $(call "$APP/api/orders/async?email=binh@moc.vn&item=peach-tea")
echo "async: HTTP $1, the customer waits $2 seconds"
sleep 4
echo "mails in Mailpit after 4 seconds: $(count_mails) (1 mail from the sync way, 1 mail from the queue)"
echo
echo "=== 3. The email fails the first two times, then works (retry): the retry saves it ==="
set -- $(call "$APP/api/orders/async?email=retry@moc.vn&item=bread")
echo "HTTP $1, the customer waits $2 seconds"
sleep 12
echo "mails in Mailpit: $(count_mails); queue email.send.dead: $(count_queue email.send.dead)"
echo
echo "=== 4. The email always fails (fail): after 3 attempts it goes to the dead queue ==="
set -- $(call "$APP/api/orders/async?email=fail@moc.vn&item=milk-tea")
echo "HTTP $1, the customer waits $2 seconds"
sleep 20
echo "queue email.send: $(count_queue email.send); queue email.send.dead: $(count_queue email.send.dead); mails in Mailpit: $(count_mails)"
echo
echo "=== 5. Look at the message in the dead queue (ack_requeue_true: the message stays after we look at it) ==="
curl -s -u guest:guest -H "content-type: application/json" -X POST http://localhost:15674/api/queues/%2F/email.send.dead/get \
  -d '{"count":1,"ackmode":"ack_requeue_true","encoding":"auto"}' \
  | sed 's/.*"x-first-death-queue":"\([^"]*\)".*"x-first-death-reason":"\([^"]*\)".*"payload":"\([^"]*\)".*/content: \3 | original queue: \1 | reason: \2/'
