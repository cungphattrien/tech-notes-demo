-- So hai cách tính lũy kế trên doanh thu 359 ngày có bán: truy vấn con và window function. Đo bằng \timing.
\timing on
CREATE TEMP TABLE dt_ngay AS
SELECT o.created_at::date AS ngay, sum(l.quantity * l.unit_price) AS doanh_thu
FROM orders o JOIN order_lines l ON l.order_id = o.id
WHERE o.status <> 'CANCELLED'
GROUP BY o.created_at::date;

SELECT count(*) AS so_ngay, max(luy_ke) AS luy_ke_cuoi
FROM (SELECT a.ngay, (SELECT sum(b.doanh_thu) FROM dt_ngay b WHERE b.ngay <= a.ngay) AS luy_ke FROM dt_ngay a) t;

SELECT count(*) AS so_ngay, max(luy_ke) AS luy_ke_cuoi
FROM (SELECT ngay, sum(doanh_thu) OVER (ORDER BY ngay) AS luy_ke FROM dt_ngay) t;
