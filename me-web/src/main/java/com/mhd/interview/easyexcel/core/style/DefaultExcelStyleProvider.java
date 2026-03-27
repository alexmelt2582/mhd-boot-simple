package com.mhd.interview.easyexcel.core.style;

import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;

/**
 * 默认Excel样式提供器
 * 提供简洁美观的默认样式
 *
 * @author zhao-hao-dong
 * @since 2025-06-27
 */
public class DefaultExcelStyleProvider implements ExcelStyleProvider {

    @Override
    public WriteCellStyle getHeaderStyle() {
        WriteCellStyle headerStyle = new WriteCellStyle();
        // 字体设置
        WriteFont headerFont = new WriteFont();
        headerFont.setFontName("宋体");
        headerFont.setFontHeightInPoints((short) 12);
        headerFont.setBold(false);
        headerStyle.setWriteFont(headerFont);
        // 对齐方式
        headerStyle.setHorizontalAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        // 背景色
        headerStyle.setFillPatternType(FillPatternType.NO_FILL); // 不适用背景色
        headerStyle.setFillForegroundColor((short) 22); // 浅蓝色
        // 边框
        setBorders(headerStyle);
        // 自动换行
        headerStyle.setWrapped(true);
        return headerStyle;
    }

    @Override
    public WriteCellStyle getContentStyle() {
        WriteCellStyle contentStyle = new WriteCellStyle();
        // 字体设置
        WriteFont contentFont = new WriteFont();
        contentFont.setFontName("宋体");
        contentFont.setFontHeightInPoints((short) 11);
        contentStyle.setWriteFont(contentFont);
        // 对齐方式
        contentStyle.setHorizontalAlignment(HorizontalAlignment.LEFT);
        contentStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        // 边框
        setBorders(contentStyle);
        // 自动换行
        contentStyle.setWrapped(true);
        return contentStyle;
    }

    /**
     * 设置边框样式
     */
    private void setBorders(WriteCellStyle cellStyle) {
        cellStyle.setBorderTop(BorderStyle.THIN);
        cellStyle.setBorderBottom(BorderStyle.THIN);
        cellStyle.setBorderLeft(BorderStyle.THIN);
        cellStyle.setBorderRight(BorderStyle.THIN);
    }
}
