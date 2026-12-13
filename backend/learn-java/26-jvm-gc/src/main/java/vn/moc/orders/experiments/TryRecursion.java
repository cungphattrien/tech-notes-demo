package vn.moc.orders.experiments;

// Every method call takes one frame on the thread's stack. A recursive call with no stopping point fills the stack.
public class TryRecursion {

    static int depth = 0;

    // Count the layers of a combo nested inside a combo... but forget the stop condition.
    static int countClasses(int cls) {
        depth = cls;
        return countClasses(cls + 1) + 1;
    }

    public static void main(String[] args) {
        try {
            countClasses(1);
        } catch (StackOverflowError e) {
            System.out.println("StackOverflowError at depth " + depth);
        }
    }
}
