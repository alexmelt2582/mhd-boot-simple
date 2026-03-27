package com.mhd.interview.common.enums;

import com.mhd.interview.common.util.validation.inarray.ArrayValuable;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author zhao-hao-dong
 **/
@Getter
@AllArgsConstructor
public enum MenuTypeEnum implements ArrayValuable<Integer> {
    DIR(0, "目录"),
    MENU(1, "菜单"),
    BUTTON(2, "按钮");
    private final Integer code;
    private final String description;

    public static final List<Integer> codeList = Arrays.stream(MenuTypeEnum.values())
            .map(MenuTypeEnum::getCode).collect(Collectors.toList());

    @Override
    public Integer[] array() {
        return codeList.toArray(Integer[]::new);
    }
}
