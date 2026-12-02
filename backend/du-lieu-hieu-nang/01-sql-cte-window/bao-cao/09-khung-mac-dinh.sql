-- Hai đơn cùng ngày 01/11 (100.000 và 50.000), một đơn ngày 02/11 (70.000).
-- Cột mac_dinh dùng khung mặc định, cột theo_dong khai báo ROWS.
SELECT ngay, tien,
       sum(tien) OVER (ORDER BY ngay)                                                  AS mac_dinh,
       sum(tien) OVER (ORDER BY ngay ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW) AS theo_dong
FROM (VALUES (DATE '2026-11-01', 100000), (DATE '2026-11-01', 50000), (DATE '2026-11-02', 70000)) AS t(ngay, tien);
