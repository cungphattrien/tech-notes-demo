package vn.moc.donhang.thunghiem;

// Như ThuVolatile, nhưng cờ là volatile: mọi lần đọc đều thấy lần ghi mới nhất của luồng khác.
public class ThuVolatileDung {

    static volatile boolean dongCua = false;

    public static void main(String[] args) throws InterruptedException {
        Thread phaChe = new Thread(() -> {
            long soLy = 0;
            while (!dongCua) {
                soLy++;
            }
            System.out.println("pha chế dừng sau " + soLy + " vòng");
        });
        phaChe.start();
        Thread.sleep(100);
        dongCua = true;
        System.out.println("đã đặt dongCua = true");
        phaChe.join(2000);
        System.out.println("sau 2 giây, luồng pha chế còn chạy? " + phaChe.isAlive());
    }
}
