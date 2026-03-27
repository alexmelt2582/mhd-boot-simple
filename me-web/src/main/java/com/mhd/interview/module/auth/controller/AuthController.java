package com.mhd.interview.module.auth.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.IdUtil;
import com.mhd.interview.module.auth.model.AuthLoginReqDTO;
import lombok.RequiredArgsConstructor;
import com.mhd.interview.common.enums.ErrorCodeEnum;
import com.mhd.interview.common.exception.BusinessException;
import com.mhd.interview.common.responsedata.BaseResponse;
import com.mhd.interview.common.responsedata.BaseResultUtils;
import com.mhd.interview.common.util.mybatis.MybatisPlusUtils;
import com.mhd.interview.common.constant.GlobalConstant;
import com.mhd.interview.common.enums.CommonStatusEnum;
import com.mhd.interview.holder.LoginTokenContextHolder;
import com.mhd.interview.holder.LoginUserContextHolder;
import com.mhd.interview.interceptor.AuthVO;
import com.mhd.interview.module.auth.service.AuthCaptchaService;
import com.mhd.interview.module.auth.service.AuthTokenService;
import com.mhd.interview.module.system.entity.SystemUser;
import com.mhd.interview.module.system.model.user.SystemUserVO;
import com.mhd.interview.module.system.service.SystemUserService;
import com.mhd.interview.properties.LoginProperties;
import org.springframework.util.DigestUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author zhao-hao-dong
 **/
@RestController
@RequestMapping("/api/auth")
@Validated
@RequiredArgsConstructor
public class AuthController {
    // TODO 目前限制一个用户登录功能尚未实现
    // TODO jjwt 改造尚未完成，续签、续期、令牌前缀均未实现
    // TODO 用户登录、注销的日志未实现
    private final AuthCaptchaService authCaptchaService;
    private final AuthTokenService authTokenService;
    private final LoginProperties loginProperties;
    private final SystemUserService systemUserService;

    /**
     * 获取验证码
     */
    @GetMapping("/code")
    public BaseResponse<Map<String, Object>> captcha() {
        String uuid = IdUtil.simpleUUID();
        String captcha = authCaptchaService.meCreateCaptcha(uuid);
        // 验证码信息
        Map<String, Object> imgResult = new HashMap<>(2) {{
            put("img", captcha);
            put("uuid", uuid);
        }};
        return BaseResultUtils.successOfData(imgResult);
    }

    /**
     * 登录
     */
    @PostMapping("/login")
    public BaseResponse<Map<String, Object>> login(HttpServletRequest request, @Valid @RequestBody AuthLoginReqDTO authLoginReqDTO) {
        // 判断验证码是否正确
        authCaptchaService.meValid(authLoginReqDTO.getUuid(), authLoginReqDTO.getCode());
        // 解密密码
        String decryptPassword = loginProperties.getDecryptPassword(authLoginReqDTO.getPassword());
        String encryptPassword = DigestUtils.md5DigestAsHex((loginProperties.getSalt() + decryptPassword).getBytes());
        List<SystemUser> systemUserList = MybatisPlusUtils.selectListByColumn(systemUserService, SystemUser::getUsername, authLoginReqDTO.getUsername());
        // 账号不存在
        if (CollectionUtil.isEmpty(systemUserList)) {
            throw new BusinessException(ErrorCodeEnum.CLIENT_LOGIN_USER_NOT_FOUND);
        }
        SystemUser systemUser = systemUserList.get(0);
        // 判断密码是否正确
        if (!systemUser.getPassword().equals(encryptPassword)) {
            throw new BusinessException(ErrorCodeEnum.CLIENT_LOGIN_PASSWORD);
        }
        // 判断账号状态
        if (systemUser.getStatus().equals(CommonStatusEnum.DISABLE.getStatus())) {
            throw new BusinessException(ErrorCodeEnum.CLIENT_LOGIN_USER_DISABLED);
        }
        AuthVO authVO = BeanUtil.toBean(systemUser, AuthVO.class);
        SystemUserVO systemUserVO = BeanUtil.toBean(systemUser, SystemUserVO.class);
        HashMap<String, Object> map = new HashMap<>();
        map.put(GlobalConstant.LOGIN_MAP_KEY, authVO);
        // 登陆成功，生成用户token
        String token = authTokenService.createToken(map);
        // 修改当前用户的登陆时间信息
        systemUserService.meUpdateLoginInfo(systemUser.getId());
        // 返回 token 与 用户信息
        Map<String, Object> authInfo = new HashMap<>(2) {{
            put("token", token);
            put("user", systemUserVO);
        }};
        return BaseResultUtils.successOfData(authInfo);
    }

    /**
     * 退出系统
     */
    @DeleteMapping("/logout")
    public BaseResponse<Object> logout() {
        // 将用户登陆的token删除
        String token = LoginTokenContextHolder.get();
        authTokenService.removeToken(token);
        return BaseResultUtils.success();
    }

    /**
     * 系统首页-获取登陆用户
     */
    @GetMapping("/info")
    public BaseResponse<SystemUserVO> userInfo() {
        Long userId = LoginUserContextHolder.getCurrentUserId();
        SystemUserVO systemUserVO = BeanUtil.toBean(systemUserService.meGetById(userId), SystemUserVO.class);
        return BaseResultUtils.successOfData(systemUserVO);
    }
}
