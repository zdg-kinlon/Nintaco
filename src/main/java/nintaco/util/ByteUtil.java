package nintaco.util;

public class ByteUtil {

    public static int toU4(final int value) {
        return value & 0xf;
    }

    public static int getU8High(final int value) {
        return toU4(value >>> 4);
    }

    public static int toU8(final int value) {
        return value & 0xff;
    }

    public static int getU16High(final int value) {
        return toU8(value >>> 8);
    }

    public static int toU16(final int value) {
        return value & 0xffff;
    }

    public static int toU16(final int high, final int low) {
        return (toU8(high) << 8) | toU8(low);
    }

    public static byte toI8(final int value) {
        return (byte) value;
    }

    public static short toI16(final int value) {
        return (short) value;
    }


    private ByteUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated.");
    }
}
