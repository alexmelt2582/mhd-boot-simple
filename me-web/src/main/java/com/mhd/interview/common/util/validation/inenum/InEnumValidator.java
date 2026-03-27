package com.mhd.interview.common.util.validation.inenum;

import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zhao-hao-dong
 **/
@Slf4j
public class InEnumValidator implements ConstraintValidator<InEnum, String> {
    private Map<String, String> realKeyValueMap;
    private InEnum.ValidationType validationType;
    private boolean allowMultiple;
    private String delimiter;

    @Override
    public void initialize(InEnum enumValue) {
        List<Map<String, String>> handlerMap = InEnumConvert.getHandlerMap(enumValue.enumClass(), enumValue.keyValuePairs());
        realKeyValueMap = handlerMap.get(0);
        this.validationType = enumValue.type();
        this.allowMultiple = enumValue.allowMultiple();
        this.delimiter = enumValue.delimiter();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // 如果是空值，直接返回 true
        if (StrUtil.isBlank(value)) {
            return true;
        }
        Collection<String> validValues;
        // 判断 校验类型是 KEY 还是 VALUE
        if (validationType == InEnum.ValidationType.KEY) {
            validValues = realKeyValueMap.keySet();
        } else {
            validValues = realKeyValueMap.values();
        }
        if (allowMultiple) {
            List<String> valueList = Arrays.stream(value.split(delimiter)).collect(Collectors.toList());
            return validValues.containsAll(valueList);
        } else {
            return validValues.contains(value);
        }
    }
}
