package com.mhd.interview.module.auth.service.impl;

import cn.hutool.core.util.StrUtil;
import com.wf.captcha.base.Captcha;
import lombok.RequiredArgsConstructor;
import com.mhd.interview.common.enums.ErrorCodeEnum;
import com.mhd.interview.common.exception.BusinessException;
import com.mhd.interview.common.constant.RedisConstant;
import com.mhd.interview.common.enums.EasyCaptchaTypeEnum;
import com.mhd.interview.module.auth.service.AuthCaptchaService;
import com.mhd.interview.properties.CaptchaProperties;
import com.mhd.interview.common.util.RedisUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

/**
 * @author zhao-hao-dong
 **/
@Service
@RequiredArgsConstructor
public class AuthCaptchaServiceImpl implements AuthCaptchaService {

    private final CaptchaProperties captchaProperties;
    private final RedisUtils redisUtils;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String meCreateCaptcha(String uuid) {
        if (StrUtil.isBlank(uuid)) {
            throw new BusinessException(ErrorCodeEnum.CLIENT_BAD_PARAMETERS);
        }
        // 获取运算的结果
        Captcha captcha = captchaProperties.getCaptcha();
        //当验证码类型为 arithmetic时且长度 >= 2 时，captcha.text()的结果有几率为浮点型
        String captchaValue = captcha.text();
        if (captcha.getCharType() - 1 == EasyCaptchaTypeEnum.ARITHMETIC.ordinal() && captchaValue.contains(".")) {
            captchaValue = captchaValue.split("\\.")[0];
        }
        // 存储验证码到 Redis
        String redisKey = RedisConstant.CAPTCHA.getKey(uuid);
        boolean success = redisUtils.set(redisKey, captchaValue, captchaProperties.getExpiration(), TimeUnit.MINUTES);
        if (!success) {
            throw new BusinessException(ErrorCodeEnum.SYSTEM_ERROR, "验证码存储失败");
        }
        return captcha.toBase64();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void meValid(String uuid, String code) {
        if (StrUtil.isBlank(uuid) || StrUtil.isBlank(code)) {
            throw new BusinessException(ErrorCodeEnum.PARAM_ERROR, "校验验证码参数失败");
        }
        String redisKey = RedisConstant.CAPTCHA.getKey(uuid);
        // 检查验证码是否存在
        if (!redisUtils.hasKey(redisKey)) {
            throw new BusinessException(ErrorCodeEnum.LOGIN_ERROR, "验证码不存在或已过期");
        }
        // 获取存储的验证码
        String storedCode = redisUtils.getStr(redisKey);
        if (StrUtil.isBlank(storedCode)) {
            throw new BusinessException(ErrorCodeEnum.LOGIN_ERROR, "验证码不存在或已过期");
        }
        // 删除验证码（无论验证成功与否都删除，防止重复使用）
        redisUtils.del(redisKey);
        // 判断验证码是否正确，忽略大小写
        if (!storedCode.equalsIgnoreCase(code)) {
            throw new BusinessException(ErrorCodeEnum.LOGIN_ERROR, "验证码错误");
        }
    }
}




