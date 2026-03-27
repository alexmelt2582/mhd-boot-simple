package com.mhd.interview.config;

import cn.hutool.core.collection.CollectionUtil;
import com.mhd.interview.interceptor.TokenInterceptor;
import com.mhd.interview.properties.JwtProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import jakarta.annotation.Resource;
import java.util.List;

/**
 * @author zhao-hao-dong
 **/
@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class TokenConfig implements WebMvcConfigurer {
    @Resource
    private JwtProperties jwtProperties;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        List<String> includePath = jwtProperties.getIncludePathPatterns();
        if (CollectionUtil.isNotEmpty(includePath)) {
            registry
                    .addInterceptor(tokenInterceptor())
                    .addPathPatterns(includePath)
                    .excludePathPatterns(jwtProperties.getExcludePathPatterns())
                    .order(1);
        }
        WebMvcConfigurer.super.addInterceptors(registry);
    }

    @Bean
    public TokenInterceptor tokenInterceptor() {
        return new TokenInterceptor();
    }
}