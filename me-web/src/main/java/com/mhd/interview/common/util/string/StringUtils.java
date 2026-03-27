package com.mhd.interview.common.util.string;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * String工具类，字符串进制转换，字符转换
 *
 * @author zhao-hao-dong
 **/
public class StringUtils {
    private static final char[] HEX_CHAR = {'0', '1', '2', '3', '4', '5',
            '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};

    private StringUtils() {
    }

    /**
     * byte[]转为16进制字符串
     *
     * @param bytes byte[]数组
     * @return 16进制字符串
     */
    public static String bytesToHexStr(byte[] bytes) {
        char[] buf = new char[bytes.length * 2];
        int index = 0;
        for (byte b : bytes) { // 利用位运算进行转换，可以看作方法一的变种
            buf[index++] = HEX_CHAR[b >>> 4 & 0xf];
            buf[index++] = HEX_CHAR[b & 0xf];
        }
        return new String(buf);
    }

    /**
     * 16进制字符串转换为byte[]
     *
     * @param str 16进制字符串
     * @return byte[]
     */
    public static byte[] hexStrToBytes(String str) {
        if (str == null || str.trim().isEmpty()) {
            return new byte[0];
        }
        byte[] bytes = new byte[str.length() / 2];
        for (int i = 0; i < str.length() / 2; i++) {
            String subStr = str.substring(i * 2, i * 2 + 2);
            bytes[i] = (byte) Integer.parseInt(subStr, 16);
        }
        return bytes;
    }


    /**
     * 字符串转为16进制字符串
     *
     * @param str 字符串
     * @return 16进制字符串
     */
    public static String strToHexStr(String str) {
        StringBuilder sb = new StringBuilder();
        byte[] bs = str.getBytes();
        int bit;
        for (byte b : bs) {
            bit = (b & 0x0f0) >> 4;
            sb.append(HEX_CHAR[bit]);
            bit = b & 0x0f;
            sb.append(HEX_CHAR[bit]);
        }
        return sb.toString().trim();
    }

    /**
     * 字符串转为固定长度的16进制字符串，不足位数右侧补充c字符
     *
     * @param str 字符串
     * @param len 固定长度
     * @param c   补足的字符
     * @return 16进制字符串
     */
    public static String strToHexStrByRight(String str, int len, String c) {
        StringBuilder sb = new StringBuilder();
        byte[] bs = str.getBytes();
        int bit;
        for (byte b : bs) {
            bit = (b & 0x0f0) >> 4;
            sb.append(HEX_CHAR[bit]);
            bit = b & 0x0f;
            sb.append(HEX_CHAR[bit]);
        }
        while (sb.length() < len) {
            sb.append(c);
        }
        return sb.toString();
    }

    /**
     * 16进制字符串，不足位数左侧补充c字符
     *
     * @param str 字符串
     * @param len 固定长度
     * @param c   补足的字符
     * @return 16进制字符串
     */
    public static String hexStrByLeft(String str, int len, String c) {
        if (null == str) {
            str = "";
        }
        StringBuilder strBuilder = new StringBuilder(str);
        while (strBuilder.length() < len) {
            strBuilder.insert(0, c);
        }
        str = strBuilder.toString();
        return str;
    }

    /**
     * 16进制字符串，不足位数右侧补充c字符
     *
     * @param str 字符串
     * @param len 固定长度
     * @param c   补足的字符
     * @return 16进制字符串
     */
    public static String hexStrByRight(String str, int len, String c) {
        if (null == str) {
            str = "";
        }
        StringBuilder strBuilder = new StringBuilder(str);
        while (strBuilder.length() < len) {
            strBuilder.insert(0, c);
        }
        str = strBuilder.toString();
        return str;
    }

    /**
     * 16进制字符串转为字符串
     *
     * @param hexStr 16进制字符串
     * @return 字符串
     */
    public static String hexStrToStr(String hexStr) {
        //能被16整除,肯定可以被2整除
        byte[] array = new byte[hexStr.length() / 2];
        try {
            for (int i = 0; i < array.length; i++) {
                array[i] = (byte) (0xff & Integer.parseInt(hexStr.substring(i * 2, i * 2 + 2), 16));
            }
            hexStr = new String(array, StandardCharsets.UTF_8);
        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
        return hexStr;
    }

    /**
     * 将inputStream流数据转换为byte[]数据
     *
     * @param in inputStream流
     * @return byte[]数据
     */
    public static byte[] doRead(InputStream in) throws IOException {
        byte[] b = new byte[1024];
        int i = in.read(b);
        byte[] newByte = new byte[i];
        for (int j = 0; j < i; j++) {
            newByte[j] = b[j];
        }
        return newByte;
    }

    /**
     * 将byte[]写入outputStream流
     *
     * @param out      outputStream流
     * @param response 待写入的byte[]
     */
    public static void doWrite(OutputStream out, byte[] response) throws IOException {
        out.write(response);
        out.flush();
    }

    public static void main(String[] args) {
        String req = "0000004600000002000000033133353030303030303030000000000000000000000132303132303432343132313231323230313230343234313231323133333200003235300001";
        System.out.println(hexStrToStr(req.substring(24, 66)).trim());
        System.out.println(hexStrToStr(req.substring(24, 66)).trim());
    }
}
