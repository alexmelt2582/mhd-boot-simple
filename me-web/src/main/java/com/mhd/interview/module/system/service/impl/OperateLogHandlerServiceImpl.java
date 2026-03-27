package com.mhd.interview.module.system.service.impl;

import cn.hutool.core.bean.BeanUtil;
import lombok.extern.slf4j.Slf4j;
import com.mhd.interview.operatelog.core.service.OperateLogHandlerService;
import com.mhd.interview.operatelog.core.vo.OperateLogVO;
import com.mhd.interview.module.system.model.log.SystemLogSaveReqDTO;
import com.mhd.interview.module.system.service.SystemLogService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;

/**
 * @author zhao-hao-dong
 **/
@Service
@Slf4j
public class OperateLogHandlerServiceImpl implements OperateLogHandlerService {
    @Resource
    private SystemLogService systemLogService;

    @Override
    public void handleLog(OperateLogVO logObject) {
        SystemLogSaveReqDTO systemLogSaveReqDTO = BeanUtil.toBean(logObject, SystemLogSaveReqDTO.class);
        log.info("[operateLog] {}", systemLogSaveReqDTO);
        systemLogService.meAdd(systemLogSaveReqDTO);
    }
}
