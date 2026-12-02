#!/usr/bin/env bash
# Chạy các kịch bản trong container moc-giaodich-db (cần `docker compose up -d` xong và đợi vài giây).
# Kịch bản một phiên: chạy thẳng file .sql. Kịch bản hai phiên: file .a.sql và .b.sql chạy song song, mỗi dòng output
# có nhãn [A] hoặc [B]; pg_sleep trong file canh thứ tự các bước.
PSQL="docker exec -i moc-giaodich-db psql -U moc -d moc -X -q"
dat_lai() { $PSQL < thu/00-dat-lai.sql > /dev/null; }

mot_phien() { echo "=================== $1"; dat_lai; $PSQL < "thu/$1.sql" 2>&1; echo; }
hai_phien() {
  echo "=================== $1"; dat_lai
  $PSQL < "thu/$1.a.sql" 2>&1 | sed -u 's/^/[A] /' &
  sleep 0.3
  $PSQL < "thu/$1.b.sql" 2>&1 | sed -u 's/^/[B] /' &
  wait
  echo
}
kiem_tra() { echo '--- Kết quả cuối'; $PSQL -c "SELECT so_luong AS ton_banh_flan FROM ton_kho WHERE mon = 'Bánh flan'" -c "SELECT id, khach, mon, so_luong FROM don_hang ORDER BY id"; echo; }

mot_phien 01-nguyen-tu
mot_phien 02-mvcc
hai_phien 03-doc-ban-tam
hai_phien 04-read-committed
hai_phien 05-repeatable-read
hai_phien 06-ban-lo; kiem_tra
hai_phien 07-ban-lo-rr; kiem_tra
