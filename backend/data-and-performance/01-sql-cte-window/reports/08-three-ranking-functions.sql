-- The three ranking functions when there are ties. The data comes from VALUES so everyone sees exactly the same.
SELECT item, cups,
       row_number() OVER (ORDER BY cups DESC) AS row_number,
       rank()       OVER (ORDER BY cups DESC) AS rank,
       dense_rank() OVER (ORDER BY cups DESC) AS dense_rank
FROM (VALUES ('Milk coffee', 120), ('Peach tea', 120), ('Bac xiu', 95), ('Flan', 40)) AS t(item, cups);
