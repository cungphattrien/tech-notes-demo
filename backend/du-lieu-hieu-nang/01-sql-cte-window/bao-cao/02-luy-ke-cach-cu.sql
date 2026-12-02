-- Doanh thu lũy kế từ đầu tháng: cách "cũ", mỗi ngày lại cộng các ngày trước bằng một truy vấn con.
WITH doanh_thu_ngay AS (
    SELECT o.created_at::date AS ngay, sum(l.quantity * l.unit_price) AS doanh_thu
    FROM orders o JOIN order_lines l ON l.order_id = o.id
    WHERE o.status <> 'CANCELLED' AND o.created_at >= '2026-11-01' AND o.created_at < '2026-11-11'
    GROUP BY o.created_at::date
)
SELECT a.ngay, a.doanh_thu,
       (SELECT sum(b.doanh_thu) FROM doanh_thu_ngay b WHERE b.ngay <= a.ngay) AS luy_ke
FROM doanh_thu_ngay a
ORDER BY a.ngay;
