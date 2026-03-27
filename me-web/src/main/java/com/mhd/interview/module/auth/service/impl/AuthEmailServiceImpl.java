package com.mhd.interview.module.auth.service.impl;

import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.template.Template;
import cn.hutool.extra.template.TemplateConfig;
import cn.hutool.extra.template.TemplateEngine;
import cn.hutool.extra.template.TemplateUtil;
import lombok.RequiredArgsConstructor;
import com.mhd.interview.common.enums.ErrorCodeEnum;
import com.mhd.interview.common.exception.BusinessException;
import com.mhd.interview.email.core.EmailService;
import com.mhd.interview.common.constant.RedisConstant;
import com.mhd.interview.module.auth.service.AuthEmailService;
import com.mhd.interview.common.util.RedisUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * @author zhao-hao-dong
 **/
@Service
@RequiredArgsConstructor
public class AuthEmailServiceImpl
        implements AuthEmailService {

    private final EmailService emailService;
    private final RedisUtils redisUtils;

    @Override
    public void meCreate(String uuid, String email) {
        if (StrUtil.isBlank(uuid) || StrUtil.isBlank(email)) {
            throw new BusinessException(ErrorCodeEnum.CLIENT_BAD_PARAMETERS);
        }
        TemplateEngine engine = TemplateUtil.createEngine(new TemplateConfig("template", TemplateConfig.ResourceMode.CLASSPATH));
        Template template = engine.getTemplate("email.ftl");
        String code = RandomUtil.randomNumbers(6);
        String content = template.render(Map.of("code", code));
        emailService.sendHtmlMail("2779495512@qq.com,ZZ Music", email, "注册验证码", content, null);
        // 存储验证码到 Redis
        String redisKey = RedisConstant.EMAIL.getKey(uuid);
        boolean success = redisUtils.set(redisKey, code, 5L, TimeUnit.MINUTES);
        if (!success) {
            throw new BusinessException(ErrorCodeEnum.SYSTEM_ERROR, "验证码存储失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void meValid(String uuid, String code) {
        if (StrUtil.isBlank(uuid) || StrUtil.isBlank(code)) {
            throw new BusinessException(ErrorCodeEnum.CLIENT_BAD_PARAMETERS);
        }
        String redisKey = RedisConstant.EMAIL.getKey(uuid);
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
