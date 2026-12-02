#!/bin/bash
# Chạy trong container moc-linux (xem README): mỗi bước in lệnh rồi in kết quả thật.
# Chạy: docker run --rm -v "$PWD/chay-demo.sh:/home/moc/chay-demo.sh:ro" moc-linux bash chay-demo.sh
cd ~
l() { echo; echo "\$ $*"; eval "$@"; }

echo "=== 1. Đang ở đâu, có gì quanh đây ==="
l whoami
l pwd
l ls -la moc-app
l cd moc-app '&&' pwd '&&' cd ..

echo; echo "=== 2. Chạy ứng dụng nền, ghi log ra file ==="
l mkdir -p logs
l 'java moc-app/MayChuMoc.java > logs/app.log 2>&1 &'
sleep 4
l cat logs/app.log
l curl -s localhost:8080/health
echo
for i in 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23; do curl -s -o /dev/null localhost:8080/don/$i; done
for i in 13 13 13 99 7 7; do curl -s -o /dev/null localhost:8080/don/$i; done

echo; echo "=== 3. Đọc log ==="
l wc -l logs/app.log
l head -n 3 logs/app.log
l tail -n 3 logs/app.log
l grep ERROR logs/app.log
l grep -c ERROR logs/app.log
l grep -n WARN logs/app.log
l grep -v INFO logs/app.log
l "awk '{print \$2}' logs/app.log | sort | uniq -c | sort -rn"
l "grep 'GET /don/' logs/app.log | awk '{print \$4}' | sort | uniq -c | sort -rn | head -n 3"

echo; echo "=== 3b. Xem log chạy trực tiếp ==="
( sleep 1; curl -s -o /dev/null localhost:8080/don/13; sleep 1; curl -s -o /dev/null localhost:8080/don/5 ) &
l 'timeout 4 tail -n 0 -f logs/app.log'
echo "(tail -f chạy tới khi bị timeout cắt sau 4 giây; bạn ngoài đời thì bấm Ctrl+C)"

echo; echo "=== 4. Tiến trình và cổng ==="
l 'ps aux | grep [M]ayChuMoc'
l 'ss -tlnp | grep 8080'
l 'java moc-app/MayChuMoc.java 2>&1 | head -n 4'
l 'PORT=8081 java moc-app/MayChuMoc.java > logs/app2.log 2>&1 &'
sleep 4
l 'ss -tln | grep -E "8080|8081"'
l 'ps -eo pid,etime,args | grep [M]ayChuMoc'

echo; echo "=== 5. Quyền truy cập ==="
cat > deploy.sh <<'EOS'
#!/bin/bash
echo "đang deploy..."
EOS
l ls -l deploy.sh
l ./deploy.sh
l chmod +x deploy.sh
l ls -l deploy.sh
l ./deploy.sh
l 'echo "khoa-bi-mat" > khoa.pem && chmod 600 khoa.pem && ls -l khoa.pem'
l ls /root
l 'ls -l /etc/shadow; cat /etc/shadow'

echo; echo "=== 6. Tắt tiến trình ==="
PID1=$(pgrep -f 'MayChuMoc.java$' | head -n 1)
PID2=$(pgrep -f 'MayChuMoc.java' | tail -n 1)
echo "PID cổng 8080: $PID1, PID cổng 8081: $PID2"
l "kill $PID1"
sleep 2
l tail -n 3 logs/app.log
l "kill -9 $PID2"
sleep 1
l tail -n 2 logs/app2.log
l 'ps aux | grep [M]ayChuMoc; echo "còn lại: $(pgrep -fc MayChuMoc)"'

echo; echo "=== 7. Mã thoát và nối lệnh ==="
l 'grep -q ERROR logs/app.log; echo "có ERROR: mã thoát $?"'
l 'grep -q FATAL logs/app.log; echo "có FATAL: mã thoát $?"'
l 'grep -q FATAL logs/app.log && echo "báo động" || echo "không có FATAL"'

echo; echo "=== 8. Tìm file và dung lượng ==="
l 'find ~ -name "*.log"'
l 'du -sh logs moc-app'
l 'df -h / | tail -n 1'
l 'echo $PORT; export PORT=8082; echo $PORT; env | grep ^PORT'
