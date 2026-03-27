package com.mhd.interview.common.util.exception;

import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * 异常工具类
 *
 * @author zhao-hao-dong
 **/
public class ThrowableUtils {
    private ThrowableUtils() {
    }

    /**
     * 获取堆栈信息
     *
     * @param throwable 异常对象
     * @return 异常信息
     */
    public static String getStackTrace(Throwable throwable) {
        StringWriter sw = new StringWriter();
        try (PrintWriter pw = new PrintWriter(sw)) {
            throwable.printStackTrace(pw);
            return sw.toString();
        }
    }
}
