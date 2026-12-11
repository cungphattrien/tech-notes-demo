#!/bin/bash
# Runs inside the moc-linux container (see the README): every step prints the command, then the real result.
# Run: docker run --rm -v "$PWD/run-demo.sh:/home/moc/run-demo.sh:ro" moc-linux bash run-demo.sh
cd ~
l() { echo; echo "\$ $*"; eval "$@"; }

echo "=== 1. Where am I, what is around here ==="
l whoami
l pwd
l ls -la moc-app
l cd moc-app '&&' pwd '&&' cd ..

echo; echo "=== 2. Run the application in the background, write the log to a file ==="
l mkdir -p logs
l 'java moc-app/MocServer.java > logs/app.log 2>&1 &'
sleep 4
l cat logs/app.log
l curl -s localhost:8080/health
echo
for i in 1 2 3 4 5 6 7 8 9 10 11 12 13 14 15 16 17 18 19 20 21 22 23; do curl -s -o /dev/null localhost:8080/orders/$i; done
for i in 13 13 13 99 7 7; do curl -s -o /dev/null localhost:8080/orders/$i; done

echo; echo "=== 3. Read the log ==="
l wc -l logs/app.log
l head -n 3 logs/app.log
l tail -n 3 logs/app.log
l grep ERROR logs/app.log
l grep -c ERROR logs/app.log
l grep -n WARN logs/app.log
l grep -v INFO logs/app.log
l "awk '{print \$2}' logs/app.log | sort | uniq -c | sort -rn"
l "grep 'GET /orders/' logs/app.log | awk '{print \$4}' | sort | uniq -c | sort -rn | head -n 3"

echo; echo "=== 3b. Watch the log live ==="
( sleep 1; curl -s -o /dev/null localhost:8080/orders/13; sleep 1; curl -s -o /dev/null localhost:8080/orders/5 ) &
l 'timeout 4 tail -n 0 -f logs/app.log'
echo "(tail -f runs until timeout cuts it after 4 seconds; in real life you press Ctrl+C)"

echo; echo "=== 4. Processes and ports ==="
l 'ps aux | grep [M]ocServer'
l 'ss -tlnp | grep 8080'
l 'java moc-app/MocServer.java 2>&1 | head -n 4'
l 'PORT=8081 java moc-app/MocServer.java > logs/app2.log 2>&1 &'
sleep 4
l 'ss -tln | grep -E "8080|8081"'
l 'ps -eo pid,etime,args | grep [M]ocServer'

echo; echo "=== 5. Permissions ==="
cat > deploy.sh <<'EOS'
#!/bin/bash
echo "deploying..."
EOS
l ls -l deploy.sh
l ./deploy.sh
l chmod +x deploy.sh
l ls -l deploy.sh
l ./deploy.sh
l 'echo "secret-key" > key.pem && chmod 600 key.pem && ls -l key.pem'
l ls /root
l 'ls -l /etc/shadow; cat /etc/shadow'

echo; echo "=== 6. Stop the processes ==="
PID1=$(pgrep -f 'MocServer.java$' | head -n 1)
PID2=$(pgrep -f 'MocServer.java' | tail -n 1)
echo "PID of port 8080: $PID1, PID of port 8081: $PID2"
l "kill $PID1"
sleep 2
l tail -n 3 logs/app.log
l "kill -9 $PID2"
sleep 1
l tail -n 2 logs/app2.log
l 'ps aux | grep [M]ocServer; echo "remaining: $(pgrep -fc MocServer)"'

echo; echo "=== 7. Exit codes and chaining commands ==="
l 'grep -q ERROR logs/app.log; echo "has ERROR: exit code $?"'
l 'grep -q FATAL logs/app.log; echo "has FATAL: exit code $?"'
l 'grep -q FATAL logs/app.log && echo "alarm" || echo "no FATAL"'

echo; echo "=== 8. Find files and disk usage ==="
l 'find ~ -name "*.log"'
l 'du -sh logs moc-app'
l 'df -h / | tail -n 1'
l 'echo $PORT; export PORT=8082; echo $PORT; env | grep ^PORT'
