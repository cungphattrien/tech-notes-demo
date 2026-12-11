# Part 3 (stage 3): Transactions, isolation levels and MVCC on PostgreSQL

Series: Backend optimisation: database, cache and queues (`toi-uu-backend`). This part is self-contained and does not need `order-api`.
Two small tables so every row is easy to see: `stock` (exactly 1 flan left) and `sold_orders`. The data of the Moc shop is illustrative.

## Run

```bash
docker compose up -d        # PostgreSQL 17 on port 5442, loads db/*.sql on first start
# wait until the log shows "ready to accept connections" for the second time
docker logs moc-transaction-db 2>&1 | grep -c "ready to accept connections"
bash run-all.sh             # runs 01 → 07 (on Git Bash for Windows set MSYS_NO_PATHCONV=1 first)
```

A one-session scenario is `experiments/NN-name.sql` (01, 02). A two-session scenario is the pair `experiments/NN-name.a.sql` and `experiments/NN-name.b.sql` (03 to 07):
`run-all.sh` runs the two files in parallel, labels every output line `[A]`/`[B]`, and `pg_sleep` in the files keeps the steps in order.
To do it by hand, open two windows with `docker exec -it moc-transaction-db psql -U moc -d moc` and type the steps in the order of the file.
`experiments/00-reset.sql` puts the data back to the start and runs before every scenario. `sample-output.txt` is the output of one run
(the transaction ids and ctid values in scenario 02 differ every time). Clean up: `docker compose down -v`.
