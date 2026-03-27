package com.mhd.interview.common.util.validation.inarray;

import com.mhd.interview.common.util.validation.ValidationUtils;
import lombok.Data;
import com.mhd.interview.common.enums.CommonStatusEnum;

/**
 * @author zhao-hao-dong
 **/
public class TextInArray {
    public static void main(String[] args) {
        SourceObject1 source1 = new SourceObject1();
        source1.setRole(3);
        ValidationUtils.validate(source1);

        SourceObject2 source2 = new SourceObject2();
        source2.setRole(3);
        ValidationUtils.validate(source2);

        SourceObject3 source3 = new SourceObject3();
        source3.setRole((byte) 0);
        ValidationUtils.validate(source3);

        SourceObject4 source4 = new SourceObject4();
        source4.setRole("开启");
        ValidationUtils.validate(source4);
    }
}

@Data
class SourceObject1 {
    @InArray(arrayClass = CommonStatusEnum.class, values = {3}, message = "Role must be 1 or 2")
    private int role;
}

@Data
class SourceObject2 {
    @InArray(arrayClass = CommonStatusEnum.class, values = {3}, message = "Role must be 1 or 2")
    private Integer role;
}

@Data
class SourceObject3 {
    @InArray(arrayClass = CommonStatusEnum.class, message = "Role must be 1 or 2")
    private Byte role;
}

@Data
class SourceObject4 {
    @InArray(arrayClass = CommonStatusEnum.class, message = "Role must be 1 or 2")
    private String role;
}