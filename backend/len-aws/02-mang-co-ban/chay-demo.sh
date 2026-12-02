#!/usr/bin/env bash
# Chạy trên máy bạn (Git Bash trên Windows: đã đặt MSYS_NO_PATHCONV để đường dẫn /certs không bị đổi).
export MSYS_NO_PATHCONV=1
K() { docker compose exec -T khach bash /kich-ban/khach.sh "$1"; }
for p in ip dns tcp; do echo "################ $p"; K $p; done

echo "################ bắt tay 3 bước (tcpdump trên may-chu, curl từ khach)"
# tcpdump chạy 3 giây ở nền để bắt gói tin của một request tới cổng 8080
docker compose exec -T may-chu timeout 4 tcpdump -nn -l -i eth0 'tcp port 8080' > /tmp/tcpdump-moc.txt 2>/dev/null &
sleep 1
docker compose exec -T khach curl -s -o /dev/null http://may-chu:8080/health
wait
sed -E 's/^[0-9:.]+ IP //; s/, seq [0-9:]+//; s/, ack [0-9]+//; s/, win [0-9]+//; s/, options \[[^]]*\]//' /tmp/tcpdump-moc.txt | head -10
echo

for p in buoc tls; do echo "################ $p"; K $p; done
