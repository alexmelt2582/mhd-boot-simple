package com.mhd.interview.properties;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author zhao-hao-dong
 **/
@Data
@Component
@ConfigurationProperties(prefix = "mhd.jjwt")
@NoArgsConstructor
@AllArgsConstructor
public class JwtProperties {
    /**
     * 前端登录请求头key
     */
    private String tokenKey;
    /**
     * 令牌过期时间 此处单位/毫秒
     */
    private Long tokenExpireTime;
    /**
     * 必须使用最少88位的Base64对该令牌进行编码
     */
    private String base64Secret;
    /**
     * token 续期检查
     */
    private Long detect;
    /**
     * 续期时间
     */
    private Long renew;
    /**
     * 拦截器放行路径
     */
    private List<String> excludePathPatterns;
    /**
     * 拦截器拦截路径
     */
    private List<String> includePathPatterns;
}
