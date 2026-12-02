-- MVCC: UPDATE không sửa tại chỗ mà tạo phiên bản dòng mới. ctid là vị trí vật lý, xmin là transaction tạo ra phiên bản đó.
\echo '--- Trước khi sửa'
SELECT ctid, xmin, xmax, mon, so_luong FROM ton_kho WHERE mon = 'Cà phê sữa';
\echo '--- Transaction đang chạy có mã:'
BEGIN;
SELECT txid_current() AS ma_transaction;
UPDATE ton_kho SET so_luong = so_luong - 1 WHERE mon = 'Cà phê sữa';
COMMIT;
\echo '--- Sau khi sửa'
SELECT ctid, xmin, xmax, mon, so_luong FROM ton_kho WHERE mon = 'Cà phê sữa';
