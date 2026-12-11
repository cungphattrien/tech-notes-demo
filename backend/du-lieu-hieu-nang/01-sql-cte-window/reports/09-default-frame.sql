-- Two orders on 1 Nov (100,000 and 50,000), one order on 2 Nov (70,000).
-- The default_frame column uses the default frame, rows_frame declares ROWS.
SELECT day, amount,
       sum(amount) OVER (ORDER BY day)                                                  AS default_frame,
       sum(amount) OVER (ORDER BY day ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW) AS rows_frame
FROM (VALUES (DATE '2026-11-01', 100000), (DATE '2026-11-01', 50000), (DATE '2026-11-02', 70000)) AS t(day, amount);
