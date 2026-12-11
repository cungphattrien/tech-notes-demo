-- MVCC: UPDATE does not modify in place but creates a new row version. ctid is the physical position, xmin is the transaction that created that version.
\echo '--- Before the update'
SELECT ctid, xmin, xmax, item, quantity FROM stock WHERE item = 'Milk coffee';
\echo '--- The running transaction has the id:'
BEGIN;
SELECT txid_current() AS ma_transaction;
UPDATE stock SET quantity = quantity - 1 WHERE item = 'Milk coffee';
COMMIT;
\echo '--- After the update'
SELECT ctid, xmin, xmax, item, quantity FROM stock WHERE item = 'Milk coffee';
