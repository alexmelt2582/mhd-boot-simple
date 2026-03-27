package com.mhd.interview.module.test;

import lombok.extern.slf4j.Slf4j;
import com.mhd.interview.quartz.core.handler.JobHandler;
import org.springframework.stereotype.Component;

/**
 * @author zhao-hao-dong
 **/
@Component
@Slf4j
public class TestJob implements JobHandler {
    @Override
    public String execute(String params) throws Exception {
        log.info("TestJob");
        return "";
    }
}
