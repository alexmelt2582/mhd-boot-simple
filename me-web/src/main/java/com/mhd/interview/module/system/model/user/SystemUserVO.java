package com.mhd.interview.module.system.model.user;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * @author zhao-hao-dong
 **/
@Data
public class SystemUserVO implements Serializable {
    private Long id;
    private String username;
    private String nickName;
    private String remark;
    private String email;
    private String mobile;
    private Integer gender;
    private String avatar;
    private Integer status;
    private String loginIp;
    private LocalDateTime loginTime;
    private Long creator;
    private LocalDateTime createTime;
    private Long updater;
    private LocalDateTime updateTime;
    private Set<Long> roles;
}