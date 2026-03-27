package com.mhd.interview.common.util.validation.inenum;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.Map;

import static java.lang.annotation.ElementType.*;

/**
 * @author zhao-hao-dong
 **/
@Target({FIELD, METHOD, PARAMETER, ANNOTATION_TYPE, TYPE_USE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = InEnumValidator.class)
@Documented
public @interface InEnum {
    /**
     * 指定枚举类。默认是 空的枚举类
     */
    Class<? extends EnumValuable> enumClass() default None.class;

    /**
     * 指定键值对，格式为 "key-value"，多个键值对用英文,逗号分隔
     */
    String[] keyValuePairs() default {};

    /**
     * 指定校验类型：KEY 或 VALUE。默认是 KEY，
     * 如果是 KEY, 则校验传入的值是否在符合的 KEY 中，
     * 如果是 VALUE，则校验传入的值是否在符合的 VALUE 中
     */
    ValidationType type() default ValidationType.KEY;

    /**
     * 是否允许多个值，如果为 true，则字段值可以是多个，用分隔符分隔
     */
    boolean allowMultiple() default false;

    /**
     * 分隔符，默认为逗号
     */
    String delimiter() default ",";

    /**
     * 校验失败时的错误消息
     */
    String message() default "字段值不合法";

    /**
     * 校验类型枚举
     */
    enum ValidationType {
        KEY, VALUE
    }

    /**
     * 空的枚举类，用于默认值
     */
    enum None implements EnumValuable {
        ;

        @Override
        public Map<String, String> getAllKeyValueMap() {
            return null;
        }

        @Override
        public Map<String, String> getAllValueKeyMap() {
            return null;
        }
    }

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
