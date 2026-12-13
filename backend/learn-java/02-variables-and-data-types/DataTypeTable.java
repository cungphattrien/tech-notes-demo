public class DataTypeTable {
    public static void main(String[] args) {
        System.out.println("byte    " + Byte.BYTES + " bytes   from " + Byte.MIN_VALUE + " to " + Byte.MAX_VALUE);
        System.out.println("short   " + Short.BYTES + " bytes   from " + Short.MIN_VALUE + " to " + Short.MAX_VALUE);
        System.out.println("int     " + Integer.BYTES + " bytes   from " + Integer.MIN_VALUE + " to " + Integer.MAX_VALUE);
        System.out.println("long    " + Long.BYTES + " bytes   from " + Long.MIN_VALUE + " to " + Long.MAX_VALUE);
        System.out.println("float   " + Float.BYTES + " bytes   maximum about " + Float.MAX_VALUE);
        System.out.println("double  " + Double.BYTES + " bytes   maximum about " + Double.MAX_VALUE);
        System.out.println("char    " + Character.BYTES + " bytes   one Unicode character, for example 'ộ'");
        System.out.println("boolean is only true or false");
    }
}
