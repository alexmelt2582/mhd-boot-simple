package com.mhd.interview.module.system.model.role;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author zhao-hao-dong
 **/
@Data
public class SystemRoleVO implements Serializable {
    private Long id;
    private String name;
    private Long creator;
    private LocalDateTime createTime;
    private Long updater;
    private LocalDateTime updateTime;
}