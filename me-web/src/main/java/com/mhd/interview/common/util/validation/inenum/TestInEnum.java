package com.mhd.interview.common.util.validation.inenum;

import lombok.Data;

/**
 * @author zhao-hao-dong
 **/
public class TestInEnum {
    public static void main(String[] args) {
        SourceObject1 source11 = new SourceObject1();
        source11.setRole("1");
        TargetObject1 target11 = new TargetObject1();
        InEnumConvert.convert(source11, target11, InEnum.ValidationType.KEY);
        System.out.println("SourceObject1 to TargetObject1: " + target11);

        SourceObject1 source12 = new SourceObject1();
        source12.setRole("User");
        TargetObject1 target12 = new TargetObject1();
        InEnumConvert.convert(source12, target12, InEnum.ValidationType.VALUE);
        System.out.println("SourceObject1 to TargetObject1: " + target12);

        //SourceObject2 source21 = new SourceObject2();
        //source21.setRole("2");
        //TargetObject2 target2 = new TargetObject2();
        //InEnumConvert.convert(source21, target2, InEnum.ValidationType.KEY);
        //System.out.println("SourceObject2 to TargetObject2: " + target2.getRole());

        SourceObject2 source22 = new SourceObject2();
        source22.setRole("User");
        TargetObject2 target22 = new TargetObject2();
        InEnumConvert.convert(source22, target22, InEnum.ValidationType.VALUE);
        System.out.println("SourceObject2 to TargetObject2: " + target22);

        SourceObject3 source31 = new SourceObject3();
        source31.setRole(1);
        TargetObject3 target31 = new TargetObject3();
        InEnumConvert.convert(source31, target31, InEnum.ValidationType.KEY);
        System.out.println("SourceObject2 to TargetObject2: " + target31);

    }
}

@Data
class SourceObject1 {
    @InEnum(keyValuePairs = {"1-Admin", "2-User"}, type = InEnum.ValidationType.KEY)
    private String role;
}

@Data
class TargetObject1 {
    private String role;
}

@Data
class SourceObject2 {
    @InEnum(keyValuePairs = {"1-Admin", "2-User"}, type = InEnum.ValidationType.KEY)
    private String role;
}

@Data
class TargetObject2 {
    private int role;
}

@Data
class SourceObject3 {
    @InEnum(keyValuePairs = {"1-Admin", "2-User"}, type = InEnum.ValidationType.KEY)
    private int role;
}

@Data
class TargetObject3 {
    private int role;
}