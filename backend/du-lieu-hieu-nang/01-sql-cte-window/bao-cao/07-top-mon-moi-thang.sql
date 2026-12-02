-- Top 2 món bán nhiều ly nhất mỗi tháng (09-11/2026): xếp hạng trong một CTE, lọc ở truy vấn ngoài.
WITH theo_thang AS (
    SELECT date_trunc('month', o.created_at)::date AS thang, m.name, sum(l.quantity) AS so_ly
    FROM order_lines l
    JOIN menu_items m ON m.id = l.menu_item_id
    JOIN orders o ON o.id = l.order_id
    WHERE o.status <> 'CANCELLED' AND o.created_at >= '2026-09-01' AND o.created_at < '2026-12-01'
    GROUP BY 1, m.name
), xep_hang AS (
    SELECT thang, name, so_ly,
           rank() OVER (PARTITION BY thang ORDER BY so_ly DESC) AS hang
    FROM theo_thang
)
SELECT thang, hang, name, so_ly
FROM xep_hang
WHERE hang <= 2
ORDER BY thang, hang;
