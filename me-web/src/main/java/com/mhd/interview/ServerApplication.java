package com.mhd.interview;

import com.ulisesbocchio.jasyptspringbootstarter.JasyptSpringBootAutoConfiguration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.quartz.QuartzAutoConfiguration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Server 启动类
 *
 * @author zhao-hao-dong
 **/
@SpringBootApplication(exclude = {QuartzAutoConfiguration.class, JasyptSpringBootAutoConfiguration.class})
@EnableTransactionManagement
@EnableAsync
@Slf4j
public class ServerApplication implements CommandLineRunner {
    @Value("${server.port}")
    private Integer serverPort;

    public static void main(String[] args) {
        SpringApplication.run(ServerApplication.class, args);
    }

    @Override
    public void run(String... args) {
        log.info("mhd-interview-guide start succeeded, Index >> http://127.0.0.1:{}/", serverPort);
    }
}
