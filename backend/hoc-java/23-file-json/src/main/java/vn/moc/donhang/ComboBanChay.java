package vn.moc.donhang;

import java.util.Set;

// Một combo (tập món gọi cùng nhau) và số đơn có combo đó.
// Thành phần mon là một Set: record chỉ làm trường final, KHÔNG làm Set bên trong bất biến.
// Vì vậy compact constructor chép nó bằng Set.copyOf: ai giữ Set gốc rồi sửa cũng không ảnh hưởng record.
public record ComboBanChay(Set<String> mon, int soDon) {

    public ComboBanChay {
        mon = Set.copyOf(mon);
        if (mon.isEmpty()) {
            throw new IllegalArgumentException("Combo phải có ít nhất một món");
        }
    }
}
