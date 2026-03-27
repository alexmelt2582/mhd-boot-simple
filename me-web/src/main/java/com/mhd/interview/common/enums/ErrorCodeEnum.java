package com.mhd.interview.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 错误码枚举类
 *
 * @author zhao-hao-dong
 **/
@Getter
@AllArgsConstructor
public enum ErrorCodeEnum {
    /**
     * 错误
     */
    ERROR_999("999", "服务器未知错误"),

    /**
     * OK：操作成功
     */
    SUCCESS("200", "操作成功"),
    FAIL("-1", "操作失败"),

    /**
     * 客户端
     */
    CLIENT_BAD_PARAMETERS("A0001", "客户端参数错误"),
    CLIENT_LOGIN_PASSWORD("A0002","密码错误"),
    CLIENT_LOGIN_USER_NOT_FOUND("A0003","当前账号不存在"),
    CLIENT_LOGIN_USER_DISABLED("A0004","账号已禁用，请联系管理员"),

    /**
     * 内部配置
     */
    SERVER_CAPTCHA("C0001", "验证码配置信息错误！正确配置查看 EasyCaptchaTypeEnum "),
    // ----------------系统错误 100-000-001 到 100-000-999 ----------------
    BAD_REQUEST("400", "请求参数不正确"),
    UNAUTHORIZED("401", "账号未登录"),
    FORBIDDEN("403", "没有该操作权限"),
    NOT_FOUND("404", "请求未找到"),
    METHOD_NOT_ALLOWED("405", "请求方法不正确"),
    TOO_MANY_REQUESTS("50001", "请求过于频繁，请稍后重试"),
    REPEATED_REQUESTS("50002", "重复请求，请稍后重试"),
    DEMO_DENY("50003", "演示模式，禁止写操作"),
    SYSTEM_ERROR("50000", "系统未知异常"),
    // ----------------增删改查相关 100-100-001 到 100-100-999 ----------------
    ADD_ERROR("100_100_001", "新增失败"),
    DELETE_ERROR("100_100_002", "删除失败"),
    UPDATE_ERROR("100_100_003", "修改失败"),
    SELECT_ERROR("100_100_004", "查询失败"),
    // ----------------文件上传下载相关 100-200-001 到 100-200-999 ----------------
    FILE_UPLOAD_ERROR("100_200_001", "文件上传失败"),
    FILE_DOWNLOAD_ERROR("100_200_002", "文件下载失败"),
    FILE_IMPORT_ERROR("100_200_003", "文件导入失败"),
    FILE_EXPORT_ERROR("100_200_004", "文件导出失败"),
    FILE_IMPORT_VALID_ERROR("100_200_005", "文件导入校验失败"),
    // ----------------用户登录相关 100-300-001 到 100-300-999 ----------------
    LOGIN_ERROR("100_300_001", "用户登录失败"),
    TOKEN_ERROR("100_300_002", "token错误"),
    REGISTER_ERROR("100_300_003", "用户注册失败"),
    CAPTCHA_ERROR("100_300_004", "验证码错误"),
    // ----------------定时任务相关 100-400-001 到 100-400-999 ----------------
    QUARTZ_ERROR("100_400_001", "定时任务操作失败"),
    // ----------------校验相关 100-500-001 到 100-500-999 ----------------
    PARAM_ERROR("100_500_002", "参数错误"),
    ;
    /**
     * 状态码
     */
    private final String code;

    /**
     * 信息
     */
    private final String message;
}
