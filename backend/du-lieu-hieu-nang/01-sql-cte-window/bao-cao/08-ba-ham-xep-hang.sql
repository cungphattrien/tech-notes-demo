-- Ba hàm xếp hạng khi có điểm bằng nhau. Dữ liệu tự đưa vào bằng VALUES để ai chạy cũng thấy y như vậy.
SELECT mon, so_ly,
       row_number() OVER (ORDER BY so_ly DESC) AS row_number,
       rank()       OVER (ORDER BY so_ly DESC) AS rank,
       dense_rank() OVER (ORDER BY so_ly DESC) AS dense_rank
FROM (VALUES ('Cà phê sữa', 120), ('Trà đào', 120), ('Bạc xỉu', 95), ('Bánh flan', 40)) AS t(mon, so_ly);
