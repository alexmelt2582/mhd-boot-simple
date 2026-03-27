package com.mhd.interview.common.util.validation.inarray;

import cn.hutool.core.util.ArrayUtil;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @author zhao-hao-dong
 **/
public class InArrayValidator implements ConstraintValidator<InArray, Object> {
    private List<Object> valueList;

    @Override
    public void initialize(InArray constraintAnnotation) {
        Class<? extends ArrayValuable<?>> arrayClass = constraintAnnotation.arrayClass();
        boolean arrayFlag = arrayClass == null || arrayClass == InArray.None.class;
        boolean valueFlag = ArrayUtil.isEmpty(constraintAnnotation.values());
        if (arrayFlag && valueFlag) {
            throw new IllegalArgumentException("请提供一个合法的数组类或一个数组，非 int 类型必须提供一个数组类");
        }
        valueList = new ArrayList<>();
        if (!arrayFlag) {
            ArrayValuable<?> arrayValuable = arrayClass.getEnumConstants()[0];
            valueList.addAll(Arrays.asList(arrayValuable.array()));
        }
        if (!valueFlag) {
            for (int value : constraintAnnotation.values()) {
                valueList.add(value);
            }
        }
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext constraintValidatorContext) {
        // 如果值为 null，直接返回 true
        if (value == null) {
            return true;
        }
        return valueList.contains(value);
    }
}
