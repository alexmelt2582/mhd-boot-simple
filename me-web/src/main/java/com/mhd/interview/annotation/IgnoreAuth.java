package com.mhd.interview.annotation;

import java.lang.annotation.*;

/**
 * 忽略 Token 验证
 *
 * @author zhao-hao-dong
 **/
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface IgnoreAuth {

}
