package com.mhd.interview.interceptor;

import lombok.Data;

import java.io.Serializable;

/**
 * @author zhao-hao-dong
 **/
@Data
public class AuthVO implements Serializable {
    private Long id;
    private String username;
}
