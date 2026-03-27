package com.mhd.interview.common.util.validation.inenum;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjectUtil;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author zhao-hao-dong
 **/
@Slf4j
public class InEnumConvert {
    private InEnumConvert() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * 将 源对象中含有 EnumValue 注解的字段值转换为目标对象中相同的字段值
     * 根据 源类型 进行转化
     * 示例：源对象注解上是 1-男 2-女。转化类型是 KEY，源对象值是 1，则目标对象值转化后是男
     *
     * @param source     源对象
     * @param target     目标对象
     * @param sourceType 转换类型（KEY 或 VALUE）
     */
    public static void convert(Object source, Object target, InEnum.ValidationType sourceType) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("源对象和目标对象不能为空");
        }
        // 获取源对象和目标对象的类
        Class<?> sourceClass = source.getClass();
        Class<?> targetClass = target.getClass();
        // 遍历源对象的所有字段
        for (Field sourceField : sourceClass.getDeclaredFields()) {
            // 检查字段是否有 EnumValue 注解
            if (!sourceField.isAnnotationPresent(InEnum.class)) {
                continue;
            }
            // 获取注解
            InEnum enumValue = sourceField.getAnnotation(InEnum.class);
            // 获取字段的值
            sourceField.setAccessible(true); // 确保可以访问私有字段
            Object sourceValue = null;
            try {
                sourceValue = sourceField.get(source);
            } catch (IllegalAccessException e) {
                throw new IllegalArgumentException("源对象无法访问字段: " + sourceField.getName(), e);
            }
            // 获取目标对象的相同字段
            Field targetField = null;
            try {
                targetField = targetClass.getDeclaredField(sourceField.getName());
            } catch (NoSuchFieldException e) {
                // 如果目标对象没有这个字段，跳过
                continue;
            }
            // 确保目标字段可以访问
            targetField.setAccessible(true);
            // 转换值
            Object transformedValue = transformValue(sourceField, targetField, sourceValue, enumValue, sourceType);
            // 将转换后的值赋给目标对象的字段
            try {
                targetField.set(target, transformedValue);
            } catch (IllegalAccessException e) {
                throw new IllegalArgumentException("目标对象无法访问字段: " + targetField.getName(), e);
            }
        }
    }

    /**
     * 根据注解和类型转换值
     *
     * @param sourceField 源字段
     * @param targetField 目标字段
     * @param value       原始值
     * @param enumValue   注解
     * @param sourceType  转换类型（KEY 或 VALUE）
     * @return 转换后的值
     */
    private static Object transformValue(Field sourceField, Field targetField, Object value, InEnum enumValue, InEnum.ValidationType sourceType) {
        if (ObjectUtil.isEmpty(value)) {
            return null;
        }
        // 源和目标都必须是 String 类型
        String sourceFieldType = sourceField.getType().getSimpleName();
        String targetFieldType = targetField.getType().getSimpleName();
        if (!sourceFieldType.equals("String") || !targetFieldType.equals("String")) {
            throw new IllegalArgumentException("源和目标字段必须是 String 类型");
        }
        List<Map<String, String>> handlerMap = getHandlerMap(enumValue.enumClass(), enumValue.keyValuePairs());
        Map<String, String> realKeyValueMap = handlerMap.get(0);
        Map<String, String> realValueKeyMap = handlerMap.get(1);
        // 处理多个值
        if (enumValue.allowMultiple()) {
            return handleMultipleValues(String.valueOf(value), enumValue.delimiter(), sourceType, realKeyValueMap, realValueKeyMap);
        }
        // 如果不是多个值，则直接获取对应的值
        else {
            return handleSingleValue(String.valueOf(value), sourceType, realKeyValueMap, realValueKeyMap);
        }
    }

    /**
     * 根据传入的 enumClass 和 keyValuePairs 获取 keyValueMap 和 valueKeyMap
     *
     * @param enumClass     枚举类，必须实现 EnumKeyValuePair 接口
     * @param keyValuePairs 键值对，格式为 "key-value"，多个键值对用英文,逗号分隔
     * @return 列表 [keyValueMap, valueKeyMap]
     */
    public static List<Map<String, String>> getHandlerMap(Class<? extends EnumValuable> enumClass, String[] keyValuePairs) {
        boolean enumFlag = enumClass == null || enumClass == InEnum.None.class;
        boolean keyValueFlag = ArrayUtil.isEmpty(keyValuePairs);
        if (enumFlag && keyValueFlag) {
            throw new IllegalArgumentException("请提供一个合法的枚举类或一个String[]键值对");
        }
        Map<String, String> realKeyValueMap = new HashMap<>();
        Map<String, String> realValueKeyMap = new HashMap<>();
        if (!keyValueFlag) {
            for (String pair : keyValuePairs) {
                try {
                    String[] parts = pair.split("-");
                    realKeyValueMap.put(parts[0], parts[1]);
                    realValueKeyMap.put(parts[1], parts[0]);
                } catch (Exception e) {
                    log.error("键值对格式错误，必须是 key-value 格式", e);
                    throw e;
                }
            }
        }
        if (!enumFlag) {
            try {
                EnumValuable enumKeyValuePair = enumClass.getEnumConstants()[0];
                Map<String, String> allKeyValueMap = enumKeyValuePair.getAllKeyValueMap();
                Map<String, String> allValueKeyMap = enumKeyValuePair.getAllValueKeyMap();
                if (MapUtil.isNotEmpty(allKeyValueMap)) {
                    realKeyValueMap.putAll(allKeyValueMap);
                }
                if (MapUtil.isNotEmpty(allValueKeyMap)) {
                    realValueKeyMap.putAll(allValueKeyMap);
                }
            } catch (Exception e) {
                log.error("处理枚举类 {} 异常", enumClass);
                throw e;
            }
        }
        return Arrays.asList(realKeyValueMap, realValueKeyMap);
    }

    private static String handleMultipleValues(String value, String delimiter, InEnum.ValidationType sourceType, Map<String, String> realKeyValueMap, Map<String, String> realValueKeyMap) {
        StringBuilder result = new StringBuilder();
        String[] values = value.split(delimiter);
        for (int i = 0; i < values.length; i++) {
            if (sourceType == InEnum.ValidationType.KEY) {
                result.append(realKeyValueMap.get(values[i]));
            } else {
                result.append(realValueKeyMap.get(values[i]));
            }
            if (i != values.length - 1) {
                result.append(delimiter);
            }
        }
        return result.toString();
    }

    private static String handleSingleValue(String value, InEnum.ValidationType sourceType, Map<String, String> realKeyValueMap, Map<String, String> realValueKeyMap) {
        if (sourceType == InEnum.ValidationType.KEY) {
            if (!realKeyValueMap.containsKey(value)) {
                throw new IllegalArgumentException("字段值" + value + "无效");
            }
            return realKeyValueMap.get(value);
        } else {
            if (!realValueKeyMap.containsKey(value)) {
                throw new IllegalArgumentException("字段值" + value + "无效");
            }
            return realValueKeyMap.get(value);
        }
    }
}
