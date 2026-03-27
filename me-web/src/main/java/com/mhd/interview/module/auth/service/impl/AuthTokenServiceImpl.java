package com.mhd.interview.module.auth.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.mhd.interview.common.enums.ErrorCodeEnum;
import com.mhd.interview.common.exception.BusinessException;
import com.mhd.interview.common.util.date.DateUtils;
import com.mhd.interview.common.util.jwt.JwtUtils;
import com.mhd.interview.common.util.mybatis.MybatisPlusUtils;
import com.mhd.interview.module.auth.entity.AuthToken;
import com.mhd.interview.module.auth.mapper.AuthTokenMapper;
import com.mhd.interview.module.auth.service.AuthTokenService;
import com.mhd.interview.properties.JwtProperties;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * @author zhao-hao-dong
 **/
@Service
public class AuthTokenServiceImpl extends ServiceImpl<AuthTokenMapper, AuthToken>
        implements AuthTokenService {
    @Resource
    private JwtProperties jwtProperties;

    @Override
    public AuthToken validToken(String token) {
        List<AuthToken> authTokenList = MybatisPlusUtils.selectListByColumn(this, AuthToken::getToken, token);
        if (CollUtil.isEmpty(authTokenList)) {
            return null;
        }
        AuthToken authToken = authTokenList.get(0);
        // 判断token是否过期
        if (DateUtils.isTimeExpired(authToken.getExpireTime())) {
            return null;
        }
        return authToken;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String createToken(Map<String, Object> map) {
        // 生成token过期时间
        LocalDateTime expireTime = DateUtils.getAfterMillisDate(jwtProperties.getTokenExpireTime());
        // 生成token
        String token;
        try {
            token = JwtUtils.generateToken(map, expireTime, jwtProperties.getBase64Secret());
        } catch (Exception e) {
            throw new BusinessException(ErrorCodeEnum.TOKEN_ERROR);
        }
        AuthToken authToken = new AuthToken()
                .setToken(token)
                .setExpireTime(expireTime)
                .setUpdateTime(DateUtils.getCurrentDate());
        this.save(authToken);
        return token;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeToken(String token) {
        MybatisPlusUtils.deleteByColumn(this, AuthToken::getToken, token);
    }
}
