package com.mhd.interview.operatelog.core.annotation;

import com.mhd.interview.operatelog.core.enums.OperateTypeEnum;

import java.lang.annotation.*;

/**
 * 操作日志注解
 *
 * @author zhao-hao-dong
 **/
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface OperateLog {
    // ========== 模块字段 ==========

    /**
     * 操作模块
     */
    String module() default "";

    /**
     * 操作描述
     */
    String description() default "";

    /**
     * 操作分类
     * <p>
     * 实际并不是数组，因为枚举不能设置 null 作为默认值
     */
    OperateTypeEnum[] type() default {};

    // ========== 开关字段 ==========

    /**
     * 是否记录操作日志。默认开启
     */
    boolean enable() default true;

    /**
     * 是否记录方法参数。默认记录
     */
    boolean logArgs() default true;

    /**
     * 是否记录方法结果的数据。默认不记录结果
     */
    boolean logResultData() default false;
}
