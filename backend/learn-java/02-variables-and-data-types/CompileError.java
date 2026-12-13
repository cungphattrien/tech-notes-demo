// This file is DELIBERATELY not compilable, so you can see the compiler error message.
public class CompileError {
    public static void main(String[] args) {
        long totalAmount = 35000L * 3;
        int amount = totalAmount;
        System.out.println(amount);
    }
}
