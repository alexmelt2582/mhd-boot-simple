package com.mhd.interview.module.auth.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mhd.interview.module.auth.entity.AuthToken;

import java.util.Map;

/**
 * @author zhao-hao-dong
 **/
public interface AuthTokenService extends IService<AuthToken> {
    /**
     * 判断传入的 token 是否正确
     * 正确：返回 token 对象
     * 错误：返回 null
     */
    AuthToken validToken(String token);

    /**
     * 生成token，并保存到数据库
     *
     * @param map token中包含的参数
     */
    String createToken(Map<String, Object> map);

    /**
     * 删除token
     *
     * @param token token
     */
    void removeToken(String token);
}
