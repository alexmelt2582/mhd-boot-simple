package com.mhd.interview.module.system.controller;

import cn.hutool.core.bean.BeanUtil;
import com.mhd.interview.common.responsedata.*;
import com.mhd.interview.operatelog.core.annotation.OperateLog;
import com.mhd.interview.operatelog.core.enums.OperateTypeEnum;
import com.mhd.interview.module.system.entity.SystemLog;
import com.mhd.interview.module.system.model.log.SystemLogQueryReqDTO;
import com.mhd.interview.module.system.model.log.SystemLogVO;
import com.mhd.interview.module.system.service.SystemLogService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * @author zhao-hao-dong
 **/
@RestController
@RequestMapping("/api/system/log")
@Validated
public class SystemLogController {
    @Resource
    private SystemLogService systemLogService;

    /**
     * 分页查询列表
     */
    @GetMapping("/page")
    public PageResponse<SystemLogVO> page(@Valid PageParam pageParam, @Valid SystemLogQueryReqDTO systemLogQueryReqDTO) {
        PageResponse<SystemLog> systemLogList = systemLogService.meGetPage(pageParam, systemLogQueryReqDTO);
        List<SystemLogVO> systemLogVOList = BeanUtil.copyToList(systemLogList.getList(), SystemLogVO.class);
        return PageResultUtils.success(systemLogVOList, systemLogList.getTotal());
    }

    /**
     * 查询单个数据
     */
    @GetMapping("/get")
    public BaseResponse<SystemLogVO> get(@NotNull(message = "ID不能为空") Long id) {
        SystemLog systemLog = systemLogService.meGetById(id);
        SystemLogVO systemLogVO = BeanUtil.toBean(systemLog, SystemLogVO.class);
        return BaseResultUtils.successOfData(systemLogVO);
    }

    /**
     * 导出数据
     */
    @GetMapping("/download")
    @OperateLog(module = "日志管理", description = "导出日志", type = OperateTypeEnum.EXPORT)
    public void export(HttpServletResponse response, @Valid SystemLogQueryReqDTO systemLogQueryReqDTO) {
        systemLogService.meExport(response, systemLogQueryReqDTO);
    }
}
