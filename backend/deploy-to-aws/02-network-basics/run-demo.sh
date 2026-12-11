#!/usr/bin/env bash
# Runs on your machine (Git Bash on Windows: MSYS_NO_PATHCONV is set so the /certs path is not rewritten).
export MSYS_NO_PATHCONV=1
K() { docker compose exec -T client bash /scripts/client.sh "$1"; }
for p in ip dns tcp; do echo "################ $p"; K $p; done

echo "################ 3-step handshake (tcpdump on server, curl from client)"
# tcpdump runs for 3 seconds in the background to catch the packets of one request to port 8080
docker compose exec -T server timeout 4 tcpdump -nn -l -i eth0 'tcp port 8080' > /tmp/tcpdump-moc.txt 2>/dev/null &
sleep 1
docker compose exec -T client curl -s -o /dev/null http://server:8080/health
wait
sed -E 's/^[0-9:.]+ IP //; s/, seq [0-9:]+//; s/, ack [0-9]+//; s/, win [0-9]+//; s/, options \[[^]]*\]//' /tmp/tcpdump-moc.txt | head -10
echo

for p in steps tls; do echo "################ $p"; K $p; done
