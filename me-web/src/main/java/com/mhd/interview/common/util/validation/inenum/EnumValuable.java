package com.mhd.interview.common.util.validation.inenum;

import java.util.Map;

/**
 * @author zhao-hao-dong
 **/
public interface EnumValuable {
    /**
     * 获取枚举类中的键值对
     */
    Map<String, String> getAllKeyValueMap();

    /**
     * 获取枚举类中的值键对
     */
    Map<String, String> getAllValueKeyMap();
}
