package com.mhd.interview.easyexcel.core.exception;

import lombok.Getter;
import com.mhd.interview.easyexcel.core.config.ValidationError;

import java.util.List;

/**
 * @author zhao-hao-dong
 * @since 2025-06-27
 */
@Getter
public class EasyExcelValidateException extends RuntimeException {

    String message;

    private List<ValidationError> errors;

    public EasyExcelValidateException() {
    }

    public EasyExcelValidateException(String message) {
        this.message = message;
    }

    public EasyExcelValidateException(String message, List<ValidationError> errors) {
        this.message = message;
        this.errors = errors;
    }
}