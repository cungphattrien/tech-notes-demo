package vn.moc.cache;

import java.io.Serializable;
import java.util.List;

/** Kết quả báo cáo: top 3 món bán nhiều nhất trong một tháng. Cần Serializable vì Redis cache mặc định lưu bằng tuần tự hóa Java. */
record TopMon(String thang, List<MonBan> mon) implements Serializable {

    record MonBan(String ten, long soLy) implements Serializable {}
}
