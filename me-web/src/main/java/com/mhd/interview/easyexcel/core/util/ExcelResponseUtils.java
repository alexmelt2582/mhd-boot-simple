package com.mhd.interview.easyexcel.core.util;

import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import com.mhd.interview.common.enums.ErrorCodeEnum;
import com.mhd.interview.common.exception.BusinessException;

import jakarta.servlet.http.HttpServletResponse;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Excel响应工具类
 * 统一处理HTTP响应头设置
 *
 * @author zhao-hao-dong
 * @since 2025-06-27
 */
@Slf4j
public class ExcelResponseUtils {

    private ExcelResponseUtils() {
        // 工具类不允许实例化
    }

    /**
     * 设置Excel文件响应头
     *
     * @param response HTTP响应对象
     * @param fileName 文件名（包含扩展名）
     */
    public static void setExcelResponse(HttpServletResponse response, String fileName) {
        validateParameters(response, fileName);
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());

            String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8);
            String contentDisposition = String.format("attachment; filename=%s; filename*=UTF-8''%s",
                    encodedFileName, encodedFileName);
            response.setHeader("Content-Disposition", contentDisposition);
        } catch (Exception e) {
            log.error("设置Excel响应头失败: {}", e.getMessage(), e);
            throw new BusinessException(ErrorCodeEnum.FILE_EXPORT_ERROR, "设置Excel响应头失败");
        }
    }

    /**
     * 设置CSV文件响应头
     *
     * @param response HTTP响应对象
     * @param fileName 文件名（包含扩展名）
     */
    public static void setCsvResponse(HttpServletResponse response, String fileName) {
        validateParameters(response, fileName);
        try {
            response.setContentType("text/csv");
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());

            String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8);
            String contentDisposition = String.format("attachment; filename=%s; filename*=UTF-8''%s",
                    encodedFileName, encodedFileName);
            response.setHeader("Content-Disposition", contentDisposition);

            log.debug("设置CSV响应头成功: {}", fileName);
        } catch (Exception e) {
            log.error("设置CSV响应头失败: {}", e.getMessage(), e);
            throw new BusinessException(ErrorCodeEnum.FILE_EXPORT_ERROR, "设置CSV响应头失败");
        }
    }

    /**
     * 验证参数
     */
    public static void validateParameters(HttpServletResponse response, String fileName) {
        if (response == null) {
            throw new BusinessException(ErrorCodeEnum.FILE_EXPORT_ERROR, "HTTP响应对象不能为空");
        }
        if (StrUtil.isBlank(fileName)) {
            throw new BusinessException(ErrorCodeEnum.FILE_EXPORT_ERROR, "文件名不能为空");
        }
    }
}
