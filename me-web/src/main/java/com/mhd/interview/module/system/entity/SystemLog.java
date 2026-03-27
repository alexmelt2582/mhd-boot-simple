package com.mhd.interview.module.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 系统-日志表
 *
 * @author zhao-hao-dong
 * @since 2025-05-19
 */
@TableName(value = "system_log")
@Data
public class SystemLog implements Serializable {
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    @TableField(value = "user_id")
    private Long userId;

    /**
     * 操作描述
     */
    @TableField(value = "operate_description")
    private String operateDescription;

    /**
     * 操作类型：1 查询 2 新增 3 修改 4 删除 5 导出 6 导入 0 其他
     */
    @TableField(value = "operate_type")
    private Integer operateType;

    /**
     * 操作模块
     */
    @TableField(value = "operate_module")
    private String operateModule;

    /**
     * 操作结果： 0 成功 1 失败
     */
    @TableField(value = "operate_result")
    private Integer operateResult;

    /**
     * 请求方法
     */
    @TableField(value = "request_method")
    private String requestMethod;

    /**
     * 请求参数
     */
    @TableField(value = "request_params")
    private String requestParams;

    /**
     * 请求IP
     */
    @TableField(value = "request_ip")
    private String requestIp;

    /**
     * 请求地址
     */
    @TableField(value = "request_address")
    private String requestAddress;

    /**
     * 请求浏览器
     */
    @TableField(value = "request_browser")
    private String requestBrowser;

    /**
     * 请求结果
     */
    @TableField(value = "request_result")
    private String requestResult;

    /**
     * 请求耗时，单位毫秒
     */
    @TableField(value = "duration")
    private Long duration;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private LocalDateTime createTime;

    /**
     * 操作异常信息
     */
    @TableField(value = "operate_exception_detail")
    private byte[] operateExceptionDetail;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}