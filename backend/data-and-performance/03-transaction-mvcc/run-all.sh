#!/usr/bin/env bash
# Runs the scenarios in the container moc-transaction-db (run `docker compose up -d` first and wait a few seconds).
# One-session scenarios: run the .sql file directly. Two-session scenarios: the .a.sql and .b.sql files run in parallel, every output line
# is labelled [A] or [B]; pg_sleep in the files keeps the steps in order.
PSQL="docker exec -i moc-transaction-db psql -U moc -d moc -X -q"
reset() { $PSQL < experiments/00-reset.sql > /dev/null; }

one_session() { echo "=================== $1"; reset; $PSQL < "experiments/$1.sql" 2>&1; echo; }
two_sessions() {
  echo "=================== $1"; reset
  $PSQL < "experiments/$1.a.sql" 2>&1 | sed -u 's/^/[A] /' &
  sleep 0.3
  $PSQL < "experiments/$1.b.sql" 2>&1 | sed -u 's/^/[B] /' &
  wait
  echo
}
final_check() { echo '--- Final result'; $PSQL -c "SELECT quantity AS flan_stock FROM stock WHERE item = 'Flan'" -c "SELECT id, customer, item, quantity FROM sold_orders ORDER BY id"; echo; }

one_session 01-atomicity
one_session 02-mvcc
two_sessions 03-dirty-read
two_sessions 04-read-committed
two_sessions 05-repeatable-read
two_sessions 06-lost-update; final_check
two_sessions 07-lost-update-rr; final_check
