package com.mhd.interview.email.config;

import com.mhd.interview.email.core.DefaultEmailServiceImpl;
import com.mhd.interview.email.core.EmailService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;

/**
 * Email自动配置类。
 *
 * @author zhao-hao-dong
 **/
@Configuration
@Slf4j
public class EmailAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public EmailService mailService(JavaMailSender javaMailSender) {
        return new DefaultEmailServiceImpl(javaMailSender);
    }
}
