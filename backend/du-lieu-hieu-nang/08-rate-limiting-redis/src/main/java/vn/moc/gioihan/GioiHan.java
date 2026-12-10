package vn.moc.gioihan;

/** Một cách giới hạn tốc độ: hỏi "request này có được qua không?" cho một khóa (API key hoặc địa chỉ người gọi). */
public interface GioiHan {

    /**
     * @param choPhep  true nếu request được qua
     * @param daDung   số request đang tính trong cửa sổ hiện tại (kể cả request này nếu được qua)
     * @param choMs    nếu bị chặn: số mili giây nên chờ trước khi thử lại (0 nếu được qua hoặc không biết)
     */
    record KetQua(boolean choPhep, long daDung, long choMs) {}

    KetQua thu(String khoa);
}
