package com.jwtian.smartbt;

import com.jieli.bluetooth.rcsp.JL_BluetoothRcspBase;
import java.util.StringTokenizer;
import java.util.Vector;

/* loaded from: classes.dex */
public class BytesUtils {
    public static char byte2char(byte b) {
        if (b < 32 || b > 126) {
            return '*';
        }
        return (char) b;
    }

    public static byte char2hex(char c) {
        return (byte) (c >= 'a' ? c - 'W' : c >= 'A' ? c - '7' : c - '0');
    }

    public static char hex2char(byte b) {
        int i;
        if (b <= 9) {
            i = b + 48;
        } else {
            if (b > 15) {
                return (char) b;
            }
            i = b + 55;
        }
        return (char) i;
    }

    public static boolean isExpectedBlock(byte b, byte b2) {
        return (b & 2) == 2 ? b2 == 1 : b2 == 0;
    }

    private BytesUtils() {
    }

    public static byte[] macAddressToByteArray(String str) {
        StringTokenizer stringTokenizer;
        if (str == null) {
            return null;
        }
        if (str.contains(".")) {
            stringTokenizer = new StringTokenizer(str, ".");
        } else {
            stringTokenizer = new StringTokenizer(str, ":");
        }
        byte[] bArr = new byte[6];
        for (int i = 0; i < 6; i++) {
            bArr[i] = Integer.valueOf(Integer.parseInt(stringTokenizer.nextToken(), 16)).byteValue();
        }
        return bArr;
    }

    public static String byteArrayToString(byte[] bArr) {
        return byteArrayToString(bArr, 0, bArr.length);
    }

    public static String byteArrayToString(byte[] bArr, int i, int i2) {
        if (bArr == null) {
            return "[null]";
        }
        if (bArr.length == 0) {
            return "[empty]";
        }
        if (bArr.length < i2) {
            return "[overflow]";
        }
        String str = "";
        for (int i3 = i; i3 < i + i2; i3++) {
            str = str + byteToString(bArr[i3]) + " ";
        }
        return str;
    }

    public static byte[] appendToByteArray(byte[] bArr, byte[] bArr2) {
        return appendToByteArray(bArr, bArr2, 0, bArr2 != null ? bArr2.length : 0);
    }

    public static byte[] appendToByteArray(byte[] bArr, byte[] bArr2, int i, int i2) {
        if (bArr2 == null || bArr2.length == 0) {
            return bArr;
        }
        int length = bArr != null ? bArr.length : 0;
        if (i2 < 0 || i < 0 || bArr2.length < i2 + i) {
            throw new ArrayIndexOutOfBoundsException();
        }
        byte[] bArr3 = new byte[length + i2];
        if (length > 0) {
            System.arraycopy(bArr, 0, bArr3, 0, length);
        }
        System.arraycopy(bArr2, i, bArr3, length, i2);
        return bArr3;
    }

    public static byte[] subByteArray(byte[] bArr, int i, int i2) {
        return appendToByteArray(null, bArr, i, i2);
    }

    public static String byteToString(int i) {
        String strSubstring;
        String hexString = Integer.toHexString(i);
        if (hexString.length() == 1) {
            strSubstring = "0" + hexString;
        } else {
            strSubstring = hexString.substring(hexString.length() - 2);
        }
        return "0x" + strSubstring.toUpperCase();
    }

    public static String BytesToString(byte[] bArr) {
        return BytesToString(bArr, 0, bArr.length);
    }

    public static String BytesToString(byte[] bArr, int i, int i2) {
        String str = "";
        if (bArr.length < i2) {
            i2 = bArr.length;
        }
        while (i < i2) {
            str = (str + String.valueOf(hex2char((byte) ((bArr[i] & 240) >> 4)))) + String.valueOf(hex2char((byte) (bArr[i] & 15)));
            i++;
        }
        return str;
    }

    public static byte[] StringToBytes(String str) {
        return StringToBytes(str, 0, str.length());
    }

    public static byte[] StringToBytes(String str, int i, int i2) {
        int i3 = (i2 + i) - 1;
        byte[] bArrAppendToByteArray = new byte[0];
        if (str.length() <= i3) {
            str.length();
        }
        while (i3 >= i) {
            if (i3 == i) {
                bArrAppendToByteArray = appendToByteArray(new byte[]{(byte) (char2hex(str.charAt(i3)) & 15)}, bArrAppendToByteArray);
            } else {
                bArrAppendToByteArray = appendToByteArray(new byte[]{(byte) ((char2hex(str.charAt(i3)) & 15) | ((char2hex(str.charAt(i3 - 1)) << 4) & (-16)))}, bArrAppendToByteArray);
            }
            i3 -= 2;
        }
        return bArrAppendToByteArray;
    }

    public static byte[] addPadding(byte[] bArr) {
        int length = bArr == null ? 0 : bArr.length;
        if (length >= 23) {
            return appendToByteArray(new byte[]{0}, bArr);
        }
        if (length == 22) {
            return appendToByteArray(new byte[]{2}, bArr);
        }
        int i = 23 - length;
        byte[] bArr2 = new byte[i];
        bArr2[0] = 1;
        bArr2[i - 1] = 1;
        return appendToByteArray(bArr2, bArr);
    }

    public static byte[] removePadding(byte[] bArr) {
        int length = bArr == null ? 0 : bArr.length;
        byte b = bArr[0];
        if (b == 0 || b == 2) {
            return subByteArray(bArr, 1, length - 1);
        }
        int i = 1;
        while (bArr[i] == 0) {
            i++;
        }
        return subByteArray(bArr, i + 1, (length - i) - 1);
    }

    public static Vector dataToBlockVector(byte[] bArr, int i) {
        return dataToBlockVector(bArr, i, true, true);
    }

    public static Vector dataToBlockVector(byte[] bArr, int i, boolean z, boolean z2) {
        int i2;
        int i3;
        Vector vector = new Vector();
        int length = bArr == null ? 0 : bArr.length;
        if (length == 0 && z) {
            vector.addElement(new byte[]{0});
            return vector;
        }
        if (length == 0) {
            vector.addElement(new byte[0]);
            return vector;
        }
        if ((i < 2) && z) {
            throw new IllegalArgumentException("block size should be >= 2 when using the chaining indicator");
        }
        if (i < 1) {
            throw new IllegalArgumentException("block size should be >= 1");
        }
        int i4 = 0;
        while (length > 0) {
            if (z) {
                i2 = length >= i ? i : length + 1;
                i3 = i2 - 1;
            } else {
                i2 = length >= i ? i : length;
                i3 = i2;
            }
            byte[] bArr2 = new byte[i2];
            System.arraycopy(bArr, i4, bArr2, i2 - i3, i3);
            i4 += i3;
            length -= i3;
            if (z) {
                bArr2[0] = 1;
            }
            vector.addElement(bArr2);
        }
        if (z) {
            ((byte[]) vector.lastElement())[0] = 0;
            if (z2) {
                for (int i5 = 0; i5 < vector.size(); i5++) {
                    ((byte[]) vector.elementAt(i5))[0] = (byte) (((byte[]) vector.elementAt(i5))[0] | ((i5 % 2) << 1));
                }
            }
        }
        return vector;
    }

    public static byte[] blockVectorToData(Vector vector) {
        return blockVectorToData(vector, true);
    }

    public static byte[] blockVectorToData(Vector vector, boolean z) {
        if (vector == null || vector.size() == 0) {
            throw new IllegalArgumentException("invalid block vector");
        }
        byte[] bArrAppendToByteArray = new byte[0];
        for (int i = 0; i < vector.size(); i++) {
            byte[] bArrSubByteArray = (byte[]) vector.elementAt(i);
            if (z) {
                bArrSubByteArray = subByteArray(bArrSubByteArray, 1, bArrSubByteArray.length - 1);
            }
            bArrAppendToByteArray = appendToByteArray(bArrAppendToByteArray, bArrSubByteArray);
        }
        return bArrAppendToByteArray;
    }

    public static int getBlockNumber(byte[] bArr) {
        if (bArr == null || bArr.length == 0) {
            return -1;
        }
        return (bArr[0] & 2) == 2 ? 1 : 0;
    }

    public static boolean isChained(byte[] bArr) {
        return (bArr == null || bArr.length == 0 || (bArr[0] & 1) != 1) ? false : true;
    }

    public static boolean isEndBlock(byte[] bArr) {
        return (bArr == null || bArr.length == 0 || (bArr[0] & 4) != 4) ? false : true;
    }

    public static boolean isEmptyBlock(byte[] bArr) {
        return (bArr == null || bArr.length == 0 || (bArr[0] & 8) != 8) ? false : true;
    }

    public static boolean isNullBlock(byte[] bArr) {
        return bArr == null || bArr.length == 0;
    }

    public static boolean isDummyBlock(byte[] bArr) {
        return (bArr == null || bArr.length == 0 || (bArr[0] & JL_BluetoothRcspBase.JL_COMMAND_EQ_CONTROL) != 136) ? false : true;
    }

    public static boolean arrayCompare(byte[] bArr, byte[] bArr2) {
        int length;
        if (bArr == bArr2) {
            return true;
        }
        if (bArr == null || bArr2 == null || bArr2.length != (length = bArr.length)) {
            return false;
        }
        for (int i = 0; i < length; i++) {
            if (bArr[i] != bArr2[i]) {
                return false;
            }
        }
        return true;
    }

    public static int byteArrayToInt(byte[] bArr, int i) {
        int i2 = 0;
        for (int i3 = 0; i3 < 4; i3++) {
            i2 += (bArr[i3 + i] & 255) << ((3 - i3) * 8);
        }
        return i2;
    }
}
