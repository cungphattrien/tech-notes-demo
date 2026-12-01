package vn.moc.donhang.thunghiem;

// Luồng pha chế chạy tới khi được báo "đóng cửa". Luồng chính đặt cờ sau 100 ms.
public class ThuVolatile {

    static boolean dongCua = false;              // thử thêm volatile vào đây rồi chạy lại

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
        phaChe.join(2000);                        // chờ tối đa 2 giây
        System.out.println("sau 2 giây, luồng pha chế còn chạy? " + phaChe.isAlive());
        System.exit(0);                           // dừng cả chương trình, kể cả khi luồng kia còn chạy
    }
}
