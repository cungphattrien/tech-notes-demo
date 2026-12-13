import java.math.BigDecimal;
import java.math.RoundingMode;

public class MoneyWithBigDecimal {
    public static void main(String[] args) {
        BigDecimal a = new BigDecimal("0.1");
        BigDecimal b = new BigDecimal("0.2");
        System.out.println("BigDecimal(\"0.1\") + BigDecimal(\"0.2\") = " + a.add(b));
        System.out.println("new BigDecimal(0.1) = " + new BigDecimal(0.1));

        BigDecimal orderPrice = new BigDecimal("99999");
        BigDecimal discount = orderPrice.multiply(new BigDecimal("0.10"));
        System.out.println("10% discount on 99999 = " + discount);
        System.out.println("Rounded to the dong    = " + discount.setScale(0, RoundingMode.HALF_UP));
    }
}
