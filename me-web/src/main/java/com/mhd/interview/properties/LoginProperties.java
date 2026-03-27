package com.mhd.interview.properties;

import cn.hutool.core.util.StrUtil;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.mhd.interview.common.enums.ErrorCodeEnum;
import com.mhd.interview.common.exception.BusinessException;
import com.mhd.interview.common.util.encrypt.RsaUtils;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author zhao-hao-dong
 **/
@Data
@Component
@ConfigurationProperties(prefix = "mhd.login")
@NoArgsConstructor
@AllArgsConstructor
public class LoginProperties {
    /**
     * 账号单用户 登录
     */
    private boolean singleLogin = false;
    /**
     * 后端登陆密码私钥
     */
    private String privateKey;
    /**
     * 数据库存储密码加密盐
     */
    private String salt;
    /**
     * 注册用户原始密码
     */
    private String resetPassword;

    public String getDecryptPassword(String password) {
        if (StrUtil.isBlank(privateKey)) {
            return password;
        }
        try {
            return RsaUtils.decryptByPrivateKey(privateKey, password);
        } catch (Exception e) {
            throw new BusinessException(ErrorCodeEnum.CLIENT_LOGIN_PASSWORD);
        }
    }
}
