package vn.moc.donhang.thunghiem;

// Hai luồng cùng tăng một biến đếm 100.000 lần. Mong đợi 200.000.
public class ThuDemCong {

    static int soDon = 0;

    public static void main(String[] args) throws InterruptedException {
        for (int lan = 1; lan <= 3; lan++) {
            soDon = 0;
            Thread quay = new Thread(() -> {
                for (int i = 0; i < 100_000; i++) {
                    soDon++;
                }
            });
            Thread web = new Thread(() -> {
                for (int i = 0; i < 100_000; i++) {
                    soDon++;
                }
            });
            quay.start();
            web.start();
            quay.join();          // chờ luồng quay chạy xong
            web.join();
            System.out.println("lần " + lan + ": " + soDon);
        }
    }
}
