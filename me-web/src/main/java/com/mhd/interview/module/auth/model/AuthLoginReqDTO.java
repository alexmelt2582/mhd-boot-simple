package com.mhd.interview.module.auth.model;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * @author zhao-hao-dong
 **/
@Data
public class AuthLoginReqDTO implements Serializable {
    @NotBlank(message = "用户名不能为空")
    private String username;
    @NotBlank(message = "密码不能为空")
    private String password;
    @NotBlank(message = "验证码不能为空")
    private String code;
    @NotBlank(message = "uuid不能为空")
    private String uuid;
}
