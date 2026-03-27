package me.project.framework.easyexcel;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * 用户导入DTO
 *
 * @author example
 * @since 2025-06-27
 */
@Data
public class UserImportDto {
    
    @ExcelProperty(value = "用户名", index = 0)
    @NotBlank(message = "用户名不能为空")
    private String username;
    
    @ExcelProperty(value = "邮箱", index = 1)
    @Email(message = "邮箱格式不正确")
    private String email;
    
    @ExcelProperty(value = "手机号", index = 2)
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
    
    @ExcelProperty(value = "昵称", index = 3)
    @NotBlank(message = "昵称不能为空")
    private String nickname;
    
    @ExcelProperty(value = "部门", index = 4)
    private String department;
}
