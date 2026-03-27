package com.mhd.interview.common.enums;

import com.mhd.interview.common.util.validation.inarray.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 通用状态枚举
 */
@Getter
@AllArgsConstructor
public enum CommonStatusEnum implements ArrayValuable<Integer> {

    ENABLE(0, "开启"),
    DISABLE(1, "关闭");

    /**
     * 状态值
     */
    private final Integer status;
    /**
     * 状态名
     */
    private final String name;

    public static final List<Integer> statusList = Arrays.stream(CommonStatusEnum.values())
            .map(CommonStatusEnum::getStatus).collect(Collectors.toList());

    @Override
    public Integer[] array() {
        return statusList.toArray(Integer[]::new);
    }
}
