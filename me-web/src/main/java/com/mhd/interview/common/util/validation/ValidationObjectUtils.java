package com.mhd.interview.common.util.validation;

import cn.hutool.core.util.StrUtil;

import java.util.Collection;
import java.util.regex.Pattern;

/**
 * 校验 Object 等类型非空工具类
 *
 * @author zhao-hao-dong
 **/
public class ValidationObjectUtils {
    private ValidationObjectUtils() {
    }

    public static void validObjectNotNullOrEmpty(Object... params) {
        for (int i = 0; i < params.length; i++) {
            if (params[i] == null) {
                throw new IllegalArgumentException("Parameter at index " + i + " cannot be null");
            }
            if (params[i] instanceof String && ((String) params[i]).trim().isEmpty()) {
                throw new IllegalArgumentException("Parameter at index " + i + " cannot be empty string");
            }
            if (params[i] instanceof Collection && ((Collection<?>) params[i]).isEmpty()) {
                throw new IllegalArgumentException("Parameter at index " + i + " cannot be empty collection");
            }
            // 可以继续扩展其他类型的检查
        }
    }

    public static boolean validExternalLink(String link) {
        String externalLinkRegex = "^(https?://|mailto:|tel:).*";
        Pattern pattern = Pattern.compile(externalLinkRegex, Pattern.CASE_INSENSITIVE);
        if (StrUtil.isBlank(link)) {
            return false;
        }
        return pattern.matcher(link).matches();
    }
}
