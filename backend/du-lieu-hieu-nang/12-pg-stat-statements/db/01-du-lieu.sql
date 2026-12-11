CREATE EXTENSION IF NOT EXISTS pg_stat_statements;

CREATE TABLE orders (
    id            BIGSERIAL PRIMARY KEY,
    customer_name TEXT      NOT NULL,
    status        TEXT      NOT NULL,
    total         BIGINT    NOT NULL,
    created_at    TIMESTAMP NOT NULL
);

-- 1.000.000 đơn, sinh bằng công thức (không dùng random) nên ai chạy cũng ra đúng một dữ liệu:
-- 3000 khách, 4 trạng thái, trải đều trong 365 ngày.
INSERT INTO orders (customer_name, status, total, created_at)
SELECT 'Khách ' || (g * 7919 % 3000),
       (ARRAY['NEW', 'PAID', 'DONE', 'CANCELLED'])[1 + (g % 4)],
       15000 + (g * 31 % 120000),
       TIMESTAMP '2026-01-01' + (g % 525600) * INTERVAL '1 minute'
FROM generate_series(1::bigint, 1000000::bigint) AS g;

ANALYZE orders;
