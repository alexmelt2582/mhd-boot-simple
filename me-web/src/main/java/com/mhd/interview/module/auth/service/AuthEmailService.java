package com.mhd.interview.module.auth.service;

/**
 * @author zhao-hao-dong
 **/
public interface AuthEmailService {

    /**
     * 生成图片验证码
     */
    void meCreate(String uuid, String email);

    /**
     * 验证码效验，并删除
     *
     * @param uuid uuid
     * @param code 验证码
     */
    void meValid(String uuid, String code);
}