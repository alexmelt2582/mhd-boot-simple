package com.mhd.interview.interceptor;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.mhd.interview.common.enums.ErrorCodeEnum;
import com.mhd.interview.common.exception.BusinessException;
import com.mhd.interview.common.util.jwt.JwtUtils;
import com.mhd.interview.annotation.IgnoreAuth;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.mhd.interview.common.constant.GlobalConstant;
import com.mhd.interview.holder.LoginTokenContextHolder;
import com.mhd.interview.holder.LoginUserContextHolder;
import com.mhd.interview.module.auth.entity.AuthToken;
import com.mhd.interview.module.auth.service.AuthTokenService;
import com.mhd.interview.properties.JwtProperties;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Map;

/**
 * @author zhao-hao-dong
 **/
public class TokenInterceptor implements HandlerInterceptor {
    @Resource
    private AuthTokenService authTokenService;
    @Resource
    private JwtProperties jwtProperties;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        IgnoreAuth annotation;
        // 判断 handler 是否是 HandlerMethod 类型，如果不是，直接返回 true 放行资源
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }
        // 判断 handler 是否有 IgnoreAuth 注解，如果有，直接返回 true 放行资源
        annotation = ((HandlerMethod) handler).getMethodAnnotation(IgnoreAuth.class);
        // 从header中获取token
        String token = request.getHeader(jwtProperties.getTokenKey());
        if (StrUtil.isBlank(token)) {
            if (annotation == null) {
                throw new BusinessException(ErrorCodeEnum.LOGIN_ERROR, "用户未登陆");
            }
            return true;
        }
        // 校验token
        AuthToken authToken = authTokenService.validToken(token);
        if (authToken == null) {
            throw new BusinessException(ErrorCodeEnum.TOKEN_ERROR, "用户登陆已失效");
        }
        // 将token放入threadLocal中
        LoginTokenContextHolder.set(token);
        // 从token中查找登陆用户，并放入threadLocal中
        Map<String, Object> map = JwtUtils.extractInfo(token, jwtProperties.getBase64Secret());
        // 判断map中是否有对应的键值对
        if (CollUtil.isEmpty(map) || !map.containsKey(GlobalConstant.LOGIN_MAP_KEY)) {
            throw new BusinessException(ErrorCodeEnum.LOGIN_ERROR, "Token获取用户信息失败");
        }
        AuthVO authVO = BeanUtil.toBean(map.get(GlobalConstant.LOGIN_MAP_KEY), AuthVO.class);
        if (authVO != null) {
            LoginUserContextHolder.set(authVO);
            return true;
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 移除threadLocal中的数据
        LoginUserContextHolder.remove();
        LoginTokenContextHolder.remove();
    }
}
