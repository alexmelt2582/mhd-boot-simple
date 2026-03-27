package me.project.framework.easyexcel;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;

import lombok.extern.slf4j.Slf4j;
import com.mhd.interview.common.util.validation.ValidationUtils;
import com.mhd.interview.easyexcel.core.config.ExportConfig;
import com.mhd.interview.easyexcel.core.config.ImportConfig;
import com.mhd.interview.easyexcel.core.config.ImportResult;
import com.mhd.interview.easyexcel.core.handler.DataProcessor;
import com.mhd.interview.easyexcel.core.handler.DataProvider;
import com.mhd.interview.easyexcel.core.util.ExcelUtils;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhao-hao-dong
 * @since 2025-06-30
 */
@Slf4j
public class TestExcelExample {
    /**
     * 导出单个 excel
     */
    @Test
    void export001() {
        MockHttpServletResponse response = new MockHttpServletResponse();
        List<UserExportDto> userExportDtos = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            UserExportDto userExportDto = new UserExportDto();
            userExportDto.setId((long) i);
            userExportDto.setUsername("name" + i);
            userExportDto.setEmail("email" + i);
            userExportDto.setPhone("phone" + i);
            userExportDto.setNickname("");
            userExportDto.setCreateTime(LocalDateTime.now());
            userExportDto.setStatus("1");
            userExportDtos.add(userExportDto);
        }
        ExportConfig<UserExportDto> exportConfig = ExportConfig.<UserExportDto>builder()
                .modelClass(UserExportDto.class)
                .sheetName("用户数据")
                .data(userExportDtos)
                .build();
        ExcelUtils.exportExcel(response, exportConfig, "test");
        // 将响应内容写入到本地文件
        try (OutputStream outputStream = new FileOutputStream("example001.xlsx")) {
            outputStream.write(response.getContentAsByteArray());
            System.out.println("File downloaded successfully.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 导出多个 excel
     */
    @Test
    void export002() {
        MockHttpServletResponse response = new MockHttpServletResponse();
        List<UserExportDto> userExportDtos1 = new ArrayList<>();
        List<UserExportDto> userExportDtos2 = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            UserExportDto userExportDto = new UserExportDto();
            userExportDto.setId((long) i);
            userExportDto.setUsername("name" + i);
            userExportDto.setEmail("email" + i);
            userExportDto.setPhone("phone" + i);
            userExportDto.setNickname("");
            userExportDto.setCreateTime(LocalDateTime.now());
            userExportDto.setStatus("1");
            userExportDtos1.add(userExportDto);
        }
        for (int i = 0; i < 20; i++) {
            UserExportDto userExportDto = new UserExportDto();
            userExportDto.setId((long) i);
            userExportDto.setUsername("name" + i);
            userExportDto.setEmail("email" + i);
            userExportDto.setPhone("phone" + i);
            userExportDto.setNickname("");
            userExportDto.setCreateTime(LocalDateTime.now());
            userExportDto.setStatus("1");
            userExportDtos2.add(userExportDto);
        }
        List<ExportConfig<?>> configs = new ArrayList<>();
        ExportConfig<UserExportDto> exportConfig1 = ExportConfig.<UserExportDto>builder()
                .modelClass(UserExportDto.class)
                .sheetName("用户数据1")
                .data(userExportDtos1)
                .build();
        configs.add(exportConfig1);
        ExportConfig<UserExportDto> exportConfig2 = ExportConfig.<UserExportDto>builder()
                .modelClass(UserExportDto.class)
                .sheetName("用户数据2")
                .data(userExportDtos2)
                .build();
        configs.add(exportConfig2);
        ExcelUtils.exportMultipleSheets(response, configs, "test");
        // 将响应内容写入到本地文件
        try (OutputStream outputStream = new FileOutputStream("example002.xlsx")) {
            outputStream.write(response.getContentAsByteArray());
            System.out.println("File downloaded successfully.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 导出 CSV 文件
     */
    @Test
    void export003() {
        MockHttpServletResponse response = new MockHttpServletResponse();
        List<UserExportDto> userExportDtos = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            UserExportDto userExportDto = new UserExportDto();
            userExportDto.setId((long) i);
            userExportDto.setUsername("name" + i);
            userExportDto.setEmail("email" + i);
            userExportDto.setPhone("phone" + i);
            userExportDto.setNickname("");
            userExportDto.setCreateTime(LocalDateTime.now());
            userExportDto.setStatus("1");
            userExportDtos.add(userExportDto);
        }
        ExcelUtils.exportCsv(response, userExportDtos, UserExportDto.class, "test");
        // 将响应内容写入到本地文件
        try (OutputStream outputStream = new FileOutputStream("example003.csv")) {
            outputStream.write(response.getContentAsByteArray());
            System.out.println("File downloaded successfully.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 大数据量导出示例
     */
    @Test
    void export004() {
        MockHttpServletResponse response = new MockHttpServletResponse();
        DataProvider<UserExportDto> dataProvider = (pageNum, pageSize) -> {
            List<UserExportDto> userExportDtos = new ArrayList<>();
            for (int i = 0; i < pageSize; i++) {
                UserExportDto userExportDto = new UserExportDto();
                userExportDto.setId((long) i);
                userExportDto.setUsername("name-" + pageNum + "-" + i);
                userExportDto.setEmail("email-" + pageNum + "-" + i);
                userExportDto.setPhone("phone-" + pageNum + "-" + i);
                userExportDto.setNickname("");
                userExportDto.setCreateTime(LocalDateTime.now());
                userExportDto.setStatus("1");
                userExportDtos.add(userExportDto);
            }
            return userExportDtos;
        };
        ExportConfig<UserExportDto> exportConfig = ExportConfig.<UserExportDto>builder()
                .modelClass(UserExportDto.class)
                .sheetName("用户数据")
                .dataProvider(dataProvider)
                .totalCount(36_0000L)
                .build();
        ExcelUtils.exportLargeDataAsync(response, exportConfig, "test");
        // 将响应内容写入到本地文件
        try (OutputStream outputStream = new FileOutputStream("example004.xlsx")) {
            outputStream.write(response.getContentAsByteArray());
            System.out.println("File downloaded successfully.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * 用户导入示例
     */
    @Test
    void import001() {
        // 读取本地 example.xlsx文件
        String filePath = "E:\\workstation\\javaProgram\\mine\\me-server\\me-web\\example.xlsx";
        try {
            // 读取本地文件
            Path path = Paths.get(filePath);
            if (!Files.exists(path)) {
                throw new IOException("文件不存在: " + filePath);
            }
            byte[] content = Files.readAllBytes(path);
            MultipartFile file =  new MockMultipartFile(
                    "file",
                    path.getFileName().toString(),
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    content
            );
            importUsers001(file);
        } catch (Exception e) {
            log.error("用户导入失败", e);
            //return BaseResultUtils.error(ErrorCodeEnum.VALID_ERROR,"导入失败：" + e.getMessage());
        }
    }

    /**
     * 用户导入示例
     */
    @Test
    void import002() {
        // 读取本地 example.xlsx文件
        String filePath = "E:\\workstation\\javaProgram\\mine\\me-server\\me-web\\example002.xlsx";
        try {
            // 读取本地文件
            Path path = Paths.get(filePath);
            if (!Files.exists(path)) {
                throw new IOException("文件不存在: " + filePath);
            }
            byte[] content = Files.readAllBytes(path);
            MultipartFile file =  new MockMultipartFile(
                    "file",
                    path.getFileName().toString(),
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                    content
            );
            importUsers002(file);
        } catch (Exception e) {
            log.error("用户导入失败", e);
            //return BaseResultUtils.error(ErrorCodeEnum.VALID_ERROR,"导入失败：" + e.getMessage());
        }
    }

    private ImportResult importUsers001(MultipartFile file) {
        DataProcessor<UserImportDto> processor = dataList -> {
            log.info("开始处理{}条用户数据", dataList.size());
        };
        ImportConfig<UserImportDto> importConfig = ImportConfig.<UserImportDto>builder()
                .modelClass(UserImportDto.class)
                .dataProcessor(processor)
                .build();
        // 执行导入
        return ExcelUtils.importExcel(ValidationUtils.getValidateFactory().getValidator(), file, importConfig);

    }

    private List<ImportResult> importUsers002(MultipartFile file) {
        DataProcessor<UserImportDto> processor = dataList -> {
            log.info("开始处理{}条用户数据", dataList.size());
        };
        List<ImportConfig<?>> importConfigs = new ArrayList<>();
        ImportConfig<UserImportDto> importConfig1 = ImportConfig.<UserImportDto>builder()
                .modelClass(UserImportDto.class)
                .dataProcessor(processor)
                .build();
        ImportConfig<UserImportDto> importConfig2 = ImportConfig.<UserImportDto>builder()
                .modelClass(UserImportDto.class)
                .dataProcessor(processor)
                .build();
        importConfigs.add(importConfig1);
        importConfigs.add(importConfig2);
        // 执行导入
        return ExcelUtils.importMultipleSheets(ValidationUtils.getValidateFactory().getValidator(), file, importConfigs);

    }
}
