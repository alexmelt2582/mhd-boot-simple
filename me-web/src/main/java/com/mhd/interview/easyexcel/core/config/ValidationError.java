package com.mhd.interview.easyexcel.core.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;

/**
 * 验证错误信息类
 * 优化原有的ImportError，提供更完整的错误信息
 *
 * @author zhao-hao-dong
 * @since 2025-06-27
 */
@Data
@Builder
public class ValidationError {

    /**
     * Sheet名称
     */
    private String sheetName;

    /**
     * 行号（从1开始）
     */
    private Integer rowIndex;

    /**
     * 字段名称
     */
    private String fieldName;

    /**
     * 字段显示名称（中文名）
     */
    private String fieldDisplayName;

    /**
     * 错误消息
     */
    private String message;

    /**
     * 错误值
     */
    private Object errorValue;

    /**
     * 错误类型
     */
    private ErrorType errorType;

    /**
     * 错误类型枚举
     */
    @AllArgsConstructor
    @Getter
    public enum ErrorType {
        VALIDATION_ERROR("验证错误"),
        HEADER_ERROR("表头错误"),
        SYSTEM_ERROR("系统错误");
        private final String description;
    }

    /**
     * 获取完整的错误描述
     */
    public String getFullErrorMessage() {
        StringBuilder sb = new StringBuilder();
        if (sheetName != null) {
            sb.append("Sheet[").append(sheetName).append("] ");
        }
        if (rowIndex != null) {
            sb.append("第").append(rowIndex).append("行 ");
        }
        if (fieldDisplayName != null) {
            sb.append("[").append(fieldDisplayName).append("] ");
        } else if (fieldName != null) {
            sb.append("[").append(fieldName).append("] ");
        }
        sb.append(message);
        if (errorValue != null) {
            sb.append("，当前值：").append(errorValue);
        }
        return sb.toString();
    }
}
