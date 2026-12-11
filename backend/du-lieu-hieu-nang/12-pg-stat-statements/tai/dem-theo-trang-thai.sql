SELECT status, count(*) FROM orders WHERE created_at >= TIMESTAMP '2026-12-01' GROUP BY status;
