package com.mhd.interview.module.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.mhd.interview.common.responsedata.PageParam;
import com.mhd.interview.common.responsedata.PageResponse;
import com.mhd.interview.module.system.entity.SystemLog;
import com.mhd.interview.module.system.model.log.SystemLogQueryReqDTO;
import com.mhd.interview.module.system.model.log.SystemLogSaveReqDTO;

import jakarta.servlet.http.HttpServletResponse;
import java.io.Serializable;

/**
 * @author zhao-hao-dong
 **/
public interface SystemLogService extends IService<SystemLog> {
    /**
     * 分页查询列表
     */
    PageResponse<SystemLog> meGetPage(PageParam pageParam, SystemLogQueryReqDTO queryReqDTO);

    /**
     * 查询单个数据
     */
    SystemLog meGetById(Serializable id);

    /**
     * 新增
     */
    void meAdd(SystemLogSaveReqDTO systemLogSaveReqDTO);

    /**
     * 导出数据
     */
    void meExport(HttpServletResponse response, SystemLogQueryReqDTO queryReqDTO);
}
