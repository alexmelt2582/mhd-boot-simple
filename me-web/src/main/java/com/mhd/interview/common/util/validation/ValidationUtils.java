package com.mhd.interview.common.util.validation;

import cn.hutool.core.collection.CollUtil;
import jakarta.validation.*;
import org.hibernate.validator.HibernateValidator;
import org.hibernate.validator.HibernateValidatorConfiguration;
import org.hibernate.validator.messageinterpolation.ParameterMessageInterpolator;

import java.util.Set;

/**
 * Valid 对象校验工具类
 *
 * @author zhao-hao-dong
 **/
public class ValidationUtils {
    private ValidationUtils() {
    }

    public static ValidatorFactory getValidateFactory() {
        // ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        HibernateValidatorConfiguration configure = Validation.byProvider(HibernateValidator.class).configure();
        // 方式一：使用 EL 表达式，pom 文件中需要额外引入 jakarta.el-api 和 jakarta.el
        // failFast 为 true 时，校验到第一个错误就会停止校验，为 false 时会校验完所有属性
        //return configure.failFast(false).buildValidatorFactory();

        // 方式二：不使用 EL 表达式，使用 ParameterMessageInterpolator
        // failFast 为 true 时，校验到第一个错误就会停止校验，为 false 时会校验完所有属性
        return configure
                .failFast(false)
                .messageInterpolator(new ParameterMessageInterpolator())
                .buildValidatorFactory();
    }

    public static void validate(Object object) {
        if (object == null) {
            throw new IllegalArgumentException("object cannot be null");
        }
        try (ValidatorFactory factory = getValidateFactory()) {
            Validator validator = factory.getValidator();
            Set<ConstraintViolation<Object>> constraintViolations = validator.validate(object);
            if (CollUtil.isNotEmpty(constraintViolations)) {
                throw new ConstraintViolationException(constraintViolations);
            }
        }
    }

    public static void validate(Validator validator, Object object) {
        if (validator == null || object == null) {
            throw new IllegalArgumentException("object cannot be null");
        }
        Set<ConstraintViolation<Object>> constraintViolations = validator.validate(object);
        if (CollUtil.isNotEmpty(constraintViolations)) {
            throw new ConstraintViolationException(constraintViolations);
        }
    }

    public static void validateByGroup(Object object, Class<?>... groups) {
        if (object == null) {
            throw new IllegalArgumentException("object cannot be null");
        }
        try (ValidatorFactory factory = getValidateFactory()) {
            Validator validator = factory.getValidator();
            Set<ConstraintViolation<Object>> constraintViolations = validator.validate(object, groups);
            if (CollUtil.isNotEmpty(constraintViolations)) {
                throw new ConstraintViolationException(constraintViolations);
            }
        }
    }

    public static void validateByGroup(Validator validator, Object object, Class<?>... groups) {
        if (validator == null || object == null) {
            throw new IllegalArgumentException("object cannot be null");
        }
        Set<ConstraintViolation<Object>> constraintViolations = validator.validate(object, groups);
        if (CollUtil.isNotEmpty(constraintViolations)) {
            throw new ConstraintViolationException(constraintViolations);
        }
    }
}
