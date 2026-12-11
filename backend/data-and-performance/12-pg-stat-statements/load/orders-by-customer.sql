\set cid random(0, 2999)
SELECT id, status, total FROM orders WHERE customer_name = 'Customer ' || :cid ORDER BY created_at DESC LIMIT 20;
