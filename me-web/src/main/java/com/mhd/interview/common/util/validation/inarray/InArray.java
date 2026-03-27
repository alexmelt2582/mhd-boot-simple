package com.mhd.interview.common.util.validation.inarray;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.*;

/**
 * @author zhao-hao-dong
 **/
@Target({FIELD, METHOD, PARAMETER, ANNOTATION_TYPE, TYPE_USE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = InArrayValidator.class)
@Documented
public @interface InArray {
    /**
     * 指定数组类。默认是 空的数组类
     */

    Class<? extends ArrayValuable<?>> arrayClass() default None.class;

    /**
     * 允许传入的整数列表。Short 或者 String 其他类型只可以传递枚举值判断
     */
    int[] values() default {};

    String message() default "字段值不合法";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    /**
     * 空的枚举类，用于默认值
     */
    enum None implements ArrayValuable<Integer> {
        ;

        @Override
        public Integer[] array() {
            return new Integer[0];
        }
    }
}
