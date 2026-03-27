package com.mhd.interview.common.util.object;

import cn.hutool.core.bean.BeanUtil;
import com.mhd.interview.common.responsedata.PageResponse;
import com.mhd.interview.common.util.collection.CollectionUtils;

import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/**
 * Bean 工具类
 * <p>
 * 1. 默认使用  hutool 的工具类，此处重新编写是方便后续替换其他转换类
 * 2. 针对复杂的对象转换，可以搜参考 AuthConvert 实现，通过 mapstruct + default 配合实现
 *
 * @author zhao-hao-dong
 **/
public class BeanUtils {

    public static <T> T toBean(Object source, Class<T> targetClass) {
        return BeanUtil.toBean(source, targetClass);
    }

    public static <T> T toBean(Object source, Class<T> targetClass, Consumer<T> peek) {
        T target = toBean(source, targetClass);
        if (target != null) {
            peek.accept(target);
        }
        return target;
    }

    public static <S, T> List<T> toBean(List<S> source, Class<T> targetType) {
        if (source == null || source.isEmpty()) {
            return Collections.emptyList();
        }
        return CollectionUtils.convertList(source, s -> toBean(s, targetType));
    }

    public static <S, T> List<T> toBean(List<S> source, Class<T> targetType, Consumer<T> peek) {
        List<T> list = toBean(source, targetType);
        if (list != null && !list.isEmpty()) {
            list.forEach(peek);
        }
        return list;
    }

    public static <S, T> PageResponse<T> toBean(PageResponse<S> source, Class<T> targetType) {
        return toBean(source, targetType, null);
    }

    public static <S, T> PageResponse<T> toBean(PageResponse<S> source, Class<T> targetType, Consumer<T> peek) {
        if (source == null) {
            return null;
        }
        List<T> list = toBean(source.getList(), targetType);
        if (peek != null) {
            list.forEach(peek);
        }
        return new PageResponse<>(list, source.getTotal());
    }

    public static void copyProperties(Object source, Object target) {
        if (source == null || target == null) {
            return;
        }
        BeanUtil.copyProperties(source, target, false);
    }
}