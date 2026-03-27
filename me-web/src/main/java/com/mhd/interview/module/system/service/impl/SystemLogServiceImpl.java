package com.mhd.interview.module.system.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import com.mhd.interview.common.enums.ErrorCodeEnum;
import com.mhd.interview.common.exception.BusinessException;
import com.mhd.interview.common.responsedata.PageParam;
import com.mhd.interview.common.responsedata.PageResponse;
import com.mhd.interview.common.responsedata.PageResultUtils;
import com.mhd.interview.common.util.date.DateUtils;
import com.mhd.interview.common.util.mybatis.LambdaQueryWrapperX;
import com.mhd.interview.common.util.mybatis.MybatisPlusUtils;
import com.mhd.interview.common.util.validation.ValidationUtils;
import com.mhd.interview.easyexcel.core.config.ExportConfig;
import com.mhd.interview.easyexcel.core.util.ExcelUtils;
import com.mhd.interview.module.system.entity.SystemLog;
import com.mhd.interview.module.system.mapper.SystemLogMapper;
import com.mhd.interview.module.system.model.log.SystemLogExcelDTO;
import com.mhd.interview.module.system.model.log.SystemLogQueryReqDTO;
import com.mhd.interview.module.system.model.log.SystemLogSaveReqDTO;
import com.mhd.interview.module.system.service.SystemLogService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Validator;
import java.io.Serializable;
import java.util.List;

/**
 * @author zhao-hao-dong
 **/
@Service
@RequiredArgsConstructor
public class SystemLogServiceImpl extends ServiceImpl<SystemLogMapper, SystemLog>
        implements SystemLogService {
    private final Validator validator;

    @Override
    public PageResponse<SystemLog> meGetPage(PageParam pageParam, SystemLogQueryReqDTO queryReqDTO) {
        if (pageParam == null && queryReqDTO == null) {
            throw new BusinessException(ErrorCodeEnum.SELECT_ERROR, "查询参数不能为空");
        }
        ValidationUtils.validate(validator, pageParam);
        ValidationUtils.validate(validator, queryReqDTO);
        Page<SystemLog> mpPage = MybatisPlusUtils.buildPage(pageParam, queryReqDTO);
        LambdaQueryWrapperX<SystemLog> queryWrapperX = new LambdaQueryWrapperX<>();
        queryWrapperX
                .likeIfPresent(SystemLog::getOperateModule, queryReqDTO.getOperateModule())
                .likeIfPresent(SystemLog::getOperateDescription, queryReqDTO.getOperateDescription())
                .eqIfPresent(SystemLog::getOperateResult, queryReqDTO.getOperateResult())
                .likeIfPresent(SystemLog::getRequestIp, queryReqDTO.getRequestIp());
        Page<SystemLog> page = this.page(mpPage, queryWrapperX);
        return PageResultUtils.success(page.getRecords(), page.getTotal());
    }

    @Override
    public SystemLog meGetById(Serializable id) {
        if (id == null) {
            throw new BusinessException(ErrorCodeEnum.SELECT_ERROR, "ID不能为空");
        }
        return this.getById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void meAdd(SystemLogSaveReqDTO saveReqDTO) {
        if (saveReqDTO == null) {
            throw new BusinessException(ErrorCodeEnum.ADD_ERROR, "新增参数不能为空");
        }
        ValidationUtils.validate(validator, saveReqDTO);
        SystemLog systemLog = BeanUtil.toBean(saveReqDTO, SystemLog.class)
                .setId(null)
                .setCreateTime(DateUtils.getCurrentDate());
        this.save(systemLog);
    }

    @Override
    public void meExport(HttpServletResponse response, SystemLogQueryReqDTO systemLogQueryReqDTO) {
        if (response == null || systemLogQueryReqDTO == null) {
            throw new BusinessException(ErrorCodeEnum.FILE_EXPORT_ERROR, "导出参数不能为空");
        }
        ValidationUtils.validate(validator, systemLogQueryReqDTO);
        LambdaQueryWrapperX<SystemLog> queryWrapperX = new LambdaQueryWrapperX<>();
        queryWrapperX
                .likeIfPresent(SystemLog::getOperateModule, systemLogQueryReqDTO.getOperateModule())
                .likeIfPresent(SystemLog::getOperateDescription, systemLogQueryReqDTO.getOperateDescription())
                .eqIfPresent(SystemLog::getOperateResult, systemLogQueryReqDTO.getOperateResult())
                .likeIfPresent(SystemLog::getRequestIp, systemLogQueryReqDTO.getRequestIp());
        List<SystemLog> systemLogList = this.list(queryWrapperX);
        List<SystemLogExcelDTO> systemLogExcelDTOList = BeanUtil.copyToList(systemLogList, SystemLogExcelDTO.class);
        ExportConfig<SystemLogExcelDTO> exportSheetConfig = ExportConfig.<SystemLogExcelDTO>builder()
                .modelClass(SystemLogExcelDTO.class)
                .sheetName("操作日志")
                .data(systemLogExcelDTOList)
                .build();
        ExcelUtils.exportExcel(response, exportSheetConfig, "操作日志");
    }
}
