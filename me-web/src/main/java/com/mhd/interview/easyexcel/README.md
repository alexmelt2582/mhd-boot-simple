# EasyExcel 框架模块

## 📋 模块概述

这是一个基于 EasyExcel 3.x 构建的企业级 Excel 导入导出框架，提供了完善的API接口和高性能的处理能力。

### 🎯 设计理念

- **简化使用**：统一的 API 设计，降低学习成本
- **高性能**：支持大数据量异步处理和内存优化
- **易扩展**：插件化架构，支持自定义验证器和处理器
- **健壮性**：完善的错误处理和异常恢复机制
- **企业级**：生产环境验证，支持并发和事务处理

## 🚀 核心特性

### 📥 导入能力

| 功能           | 描述                   | 适用场景     |
|--------------|----------------------|----------|
| **单Sheet导入** | 基础导入功能，支持 JSR-303 验证 | 常规业务数据导入 |
| **多Sheet导入** | 支持不同Sheet不同数据结构      | 复杂业务场景   |
| **异步并行导入**   | 多线程并行处理提升性能          | 大数据量导入   |
| **自定义验证**    | 业务规则验证和数据校验          | 复杂验证逻辑   |
| **批量处理**     | 内存友好的分批处理机制          | 超大文件处理   |

### 📤 导出能力

| 功能           | 描述               | 适用场景    |
|--------------|------------------|---------|
| **单Sheet导出** | 基础导出功能           | 小到中等数据量 |
| **多Sheet导出** | 多表数据分别导出到不同Sheet | 报表和数据汇总 |
| **CSV导出**    | 轻量级文本格式导出        | 数据交换和导入 |
| **大数据异步导出**  | 分页查询+异步处理+自动分片   | 百万级数据导出 |
| **自定义样式**    | 支持表格样式和格式定制      | 专业报表需求  |

## 🏗️ 架构设计

### 📁 模块结构

```
easyexcel/
├── core/
│   ├── config/                    # 配置类
│   │   ├── ExportConfig.java      # 导出配置
│   │   ├── ImportConfig.java      # 导入配置
│   │   ├── ImportResult.java      # 导入结果
│   │   └── ValidationError.java   # 验证错误
│   ├── factory/                   # 工厂类
│   │   └── ExcelProcessorFactory.java
│   ├── handler/                   # 处理器接口
│   │   ├── DataProcessor.java     # 数据处理器
│   │   ├── DataProvider.java      # 数据提供器
│   │   └── DataValidator.java     # 数据验证器
│   ├── listener/                  # EasyExcel监听器
│   │   └── OptimizedImportListener.java
│   ├── processor/                 # 核心处理器
│   │   ├── ExcelImportProcessor.java     # 导入处理器接口
│   │   ├── ExcelExportProcessor.java     # 导出处理器接口
│   │   └── impl/
│   │       ├── DefaultExcelImportProcessor.java
│   │       └── DefaultExcelExportProcessor.java
│   ├── style/                     # 样式提供器
│   │   ├── ExcelStyleProvider.java
│   │   └── DefaultExcelStyleProvider.java
│   └── util/                      # 工具类
│       ├── ExcelUtils.java        # 主要工具类
│       └── ExcelResponseUtils.java # 响应工具类
└── README.md                      # 本文档
```

### 🔧 核心组件

- **ExcelUtils**: 统一的工具类入口，提供简化的API
- **ExcelProcessorFactory**: 处理器工厂，负责创建各种处理器实例
- **ImportConfig/ExportConfig**: 配置类，封装导入导出的各种参数
- **DataProvider**: 数据提供器，支持分页获取大数据量
- **DataProcessor**: 数据处理器，处理验证通过的数据
- **DataValidator**: 自定义验证器，支持业务规则验证

## 💡 快速开始

### 📋 数据模型定义

```java
// 导出数据模型
@Data
public class UserExportDto {
    @ExcelProperty(value = "用户ID", index = 0)
    private Long id;

    @ExcelProperty(value = "用户名", index = 1)
    private String username;

    @ExcelProperty(value = "邮箱", index = 2)
    private String email;

    @ExcelProperty(value = "创建时间", index = 3)
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}

// 导入数据模型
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
}
```

### 📤 导出示例

#### 1. 简单Excel导出

```java

@GetMapping("/export")
public void exportUsers(HttpServletResponse response) {
    // 获取数据
    List<UserExportDto> users = userService.getAllUsers();

    // 构建导出配置
    ExportConfig<UserExportDto> config = ExportConfig.<UserExportDto>builder()
            .modelClass(UserExportDto.class)
            .sheetName("用户数据")
            .data(users)
            .build();

    // 执行导出
    ExcelUtils.exportExcel(response, config, "用户列表");
}
```

#### 2. 多Sheet导出

```java

@GetMapping("/export-multi")
public void exportMultiSheets(HttpServletResponse response) {
    List<ExportConfig<?>> configs = new ArrayList<>();

    // 用户数据Sheet
    configs.add(ExportConfig.<UserExportDto>builder()
            .modelClass(UserExportDto.class)
            .sheetName("用户数据")
            .data(userService.getAllUsers())
            .build());

    // 部门数据Sheet
    configs.add(ExportConfig.<DeptExportDto>builder()
            .modelClass(DeptExportDto.class)
            .sheetName("部门数据")
            .data(deptService.getAllDepts())
            .build());

    // 执行多Sheet导出
    ExcelUtils.exportMultipleSheets(response, configs, "综合数据报告");
}
```

#### 3. 大数据量异步导出

```java

@GetMapping("/export-large")
public void exportLargeData(HttpServletResponse response) {
    // 定义数据提供器（分页获取数据）
    DataProvider<UserExportDto> dataProvider = (pageNum, pageSize) -> {
        Page<User> page = userService.getPage(pageNum, pageSize);
        return page.getRecords().stream()
                .map(this::convertToExportDto)
                .collect(Collectors.toList());
    };

    // 构建导出配置
    ExportConfig<UserExportDto> config = ExportConfig.<UserExportDto>builder()
            .modelClass(UserExportDto.class)
            .sheetName("用户数据")
            .dataProvider(dataProvider)
            .totalCount(userService.getTotalCount())
            .pageSize(10000)  // 每页10000条
            .maxRowsPerSheet(100000)  // 每Sheet最多10万行
            .build();

    // 执行异步导出
    ExcelUtils.exportLargeDataAsync(response, config, "大数据用户列表");
}
```

#### 4. CSV导出

```java

@GetMapping("/export-csv")
public void exportCsv(HttpServletResponse response) {
    List<UserExportDto> users = userService.getAllUsers();

    // 直接导出CSV
    ExcelUtils.exportCsv(response, users, UserExportDto.class, "用户数据");
}
```

### 📥 导入示例

#### 1. 简单Excel导入

```java

@PostMapping("/import")
public ResponseEntity<String> importUsers(@RequestParam("file") MultipartFile file) {
    // 定义数据处理器
    DataProcessor<UserImportDto> processor = dataList -> {
        List<User> users = dataList.stream()
                .map(this::convertToEntity)
                .collect(Collectors.toList());
        userService.batchSave(users);
    };

    // 构建导入配置
    ImportConfig<UserImportDto> config = ImportConfig.<UserImportDto>builder()
            .modelClass(UserImportDto.class)
            .dataProcessor(processor)
            .batchSize(1000)
            .build();

    // 执行导入
    ExcelUtils.importExcel(
            validator, file, config);
}
```

#### 2. 带自定义验证的导入

```java

@PostMapping("/import-with-validation")
public ResponseEntity<String> importUsersWithValidation(@RequestParam("file") MultipartFile file) {
    // 自定义验证器
    DataValidator<UserImportDto> customValidator = (data, sheetName, rowIndex) -> {
        List<ValidationError> errors = new ArrayList<>();

        // 检查用户名是否已存在
        if (userService.existsByUsername(data.getUsername())) {
            errors.add(ValidationError.builder()
                    .sheetName(sheetName)
                    .rowIndex(rowIndex)
                    .fieldName("username")
                    .message("用户名已存在")
                    .errorType(ValidationError.ErrorType.BUSINESS_ERROR)
                    .build());
        }

        return errors;
    };

    // 数据处理器
    DataProcessor<UserImportDto> processor = dataList -> {
        userService.batchSave(dataList.stream()
                .map(this::convertToEntity)
                .collect(Collectors.toList()));
    };

    // 构建导入配置
    ImportConfig<UserImportDto> config = ImportConfig.<UserImportDto>builder()
            .modelClass(UserImportDto.class)
            .dataValidator(customValidator)
            .dataProcessor(processor)
            .batchSize(1000)
            .build();

    // 执行导入
    ExcelUtils.importExcel(
            validator, file, config);
}
```

#### 3. 多Sheet导入

```java

@PostMapping("/import-multi")
public ResponseEntity<String> importMultiSheets(@RequestParam("file") MultipartFile file) {
    List<ImportConfig<?>> configs = Arrays.asList(
            // 用户数据Sheet
            ImportConfig.<UserImportDto>builder()
                    .modelClass(UserImportDto.class)
                    .sheetName("用户数据")
                    .dataProcessor(dataList -> userService.batchSave(dataList))
                    .build(),

            // 部门数据Sheet  
            ImportConfig.<DeptImportDto>builder()
                    .modelClass(DeptImportDto.class)
                    .sheetName("部门数据")
                    .dataProcessor(dataList -> deptService.batchSave(dataList))
                    .build()
    );

    // 执行多Sheet导入
    ExcelUtils.importMultipleSheets(
            validator, file, configs);
}
```

## ⚙️ 配置说明

### ImportConfig 配置项

| 参数                       | 类型                 | 必填 | 默认值   | 说明                |
|--------------------------|--------------------|----|-------|-------------------|
| `modelClass`             | `Class<T>`         | ✅  | -     | 数据模型类             |
| `sheetName`              | `String`           | ❌  | null  | Sheet名称，多Sheet时使用 |
| `sheetIndex`             | `Integer`          | ❌  | 0     | Sheet索引，从0开始      |
| `dataValidator`          | `DataValidator<T>` | ❌  | null  | 自定义验证器            |
| `dataProcessor`          | `DataProcessor<T>` | ✅  | -     | 数据处理器             |
| `enableHeaderValidation` | `Boolean`          | ❌  | false | 是否启用表头验证          |
| `skipRows`               | `Integer`          | ❌  | 1     | 跳过的行数             |
| `batchSize`              | `Integer`          | ❌  | 1000  | 批处理大小             |

### ExportConfig 配置项

| 参数                | 类型                   | 必填 | 默认值    | 说明            |
|-------------------|----------------------|----|--------|---------------|
| `modelClass`      | `Class<T>`           | ✅  | -      | 数据模型类         |
| `sheetName`       | `String`             | ✅  | -      | Sheet名称       |
| `data`            | `List<T>`            | ❌  | null   | 直接数据列表（小数据量）  |
| `dataProvider`    | `DataProvider<T>`    | ❌  | null   | 数据提供器（大数据量）   |
| `maxRowsPerSheet` | `Integer`            | ❌  | 100000 | 每Sheet最大行数    |
| `pageSize`        | `Integer`            | ❌  | 10000  | 分页大小          |
| `styleProvider`   | `ExcelStyleProvider` | ❌  | null   | 样式提供器         |
| `useDefaultStyle` | `Boolean`            | ❌  | true   | 使用默认样式        |
| `totalCount`      | `Long`               | ❌  | null   | 数据总量（大数据量时需要） |

## 🎯 最佳实践

### 📊 性能优化

#### 1. 导入场景选择

| 数据量    | 推荐方法                        | 说明         |
|--------|-----------------------------|------------|
| < 1万行  | `importExcel`               | 标准导入，内存占用小 |
| 1-10万行 | 调整 `batchSize`              | 增大批处理提升性能  |
| > 10万行 | `importMultipleSheetsAsync` | 异步并行处理     |

#### 2. 导出场景选择

| 数据量    | 推荐方法                   | 说明         |
|--------|------------------------|------------|
| < 5万行  | `exportExcel`          | 内存导出，速度快   |
| 5-50万行 | `exportLargeDataAsync` | 分页异步导出     |
| > 50万行 | 设置 `maxRowsPerSheet`   | 多Sheet分片导出 |

#### 3. 内存优化策略

```java
// 大数据量导出配置
ExportConfig<UserExportDto> config = ExportConfig.<UserExportDto>builder()
        .modelClass(UserExportDto.class)
        .sheetName("用户数据")
        .dataProvider(dataProvider)
        .pageSize(5000)          // 减小分页大小
        .maxRowsPerSheet(50000)  // 减小每Sheet行数
        .totalCount(totalCount)
        .build();
```

#### 4. 数据库连接优化

```java
// 数据提供器中使用游标查询
DataProvider<UserExportDto> dataProvider = (pageNum, pageSize) -> {
    // 使用 LIMIT OFFSET 而不是全量查询
    return userMapper.selectByPage(
                    (pageNum - 1) * pageSize, pageSize)
            .stream()
            .map(this::convertToDto)
            .collect(Collectors.toList());
};
```

### 🔒 安全性考虑

#### 1. 文件类型验证

```java

@PostMapping("/import")
public ResponseEntity<String> importUsers(
        @RequestParam("file") MultipartFile file) {

    // 验证文件类型
    String contentType = file.getContentType();
    if (!isValidExcelType(contentType)) {
        return ResponseEntity.badRequest()
                .body("不支持的文件类型：" + contentType);
    }

    // 验证文件大小（10MB限制）
    if (file.getSize() > 10 * 1024 * 1024) {
        return ResponseEntity.badRequest()
                .body("文件大小超过限制");
    }

    // 执行导入...
}

private boolean isValidExcelType(String contentType) {
    return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            .equals(contentType) ||
            "application/vnd.ms-excel".equals(contentType);
}
```

#### 2. 数据脱敏

```java

@Data
public class UserExportDto {
    @ExcelProperty("用户ID")
    private Long id;

    @ExcelProperty("用户名")
    private String username;

    // 手机号脱敏处理
    @ExcelProperty("手机号")
    private String phone;

    public String getPhone() {
        return phone != null && phone.length() >= 7 ?
                phone.substring(0, 3) + "****" + phone.substring(7) : phone;
    }
}
```

### 🔧 生产环境配置

#### 1. 线程池配置

```java

@Configuration
public class ExcelConfig {

    @Bean("excelTaskExecutor")
    public TaskExecutor excelTaskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("excel-");
        executor.setRejectedExecutionHandler(
                new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }
}
```

#### 2. 监控和日志

```java
// 添加导出耗时监控
@GetMapping("/export-large")
public void exportLargeData(HttpServletResponse response) {
    long startTime = System.currentTimeMillis();

    try {
        // 执行导出...
        ExcelUtils.exportLargeDataAsync(response, config, "大数据导出");

        long duration = System.currentTimeMillis() - startTime;
        log.info("大数据导出完成，耗时：{}ms", duration);

    } catch (Exception e) {
        log.error("大数据导出失败", e);
        throw e;
    }
}
```

## 📦 依赖要求

### 核心依赖

```xml

<dependencies>
    <!-- Spring Boot Web -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
        <version>2.7.0+</version>
    </dependency>

    <!-- EasyExcel -->
    <dependency>
        <groupId>com.alibaba</groupId>
        <artifactId>easyexcel</artifactId>
        <version>3.3.2+</version>
    </dependency>

    <!-- Bean Validation -->
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>

    <!-- Hutool 工具类 -->
    <dependency>
        <groupId>cn.hutool</groupId>
        <artifactId>hutool-core</artifactId>
        <version>5.8.0+</version>
    </dependency>

    <!-- Lombok -->
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <scope>provided</scope>
    </dependency>
</dependencies>
```

### 环境要求

- **JDK**: 8+
- **Spring Boot**: 2.7.0+
- **EasyExcel**: 3.3.2+
- **内存**: 建议 4GB+（大数据量处理）

## ⚠️ 注意事项

### 1. 内存管理

- **大数据量导出**：合理设置 `pageSize` 和 `maxRowsPerSheet`
- **避免OOM**：单次查询数据量不超过10万条
- **监控内存**：生产环境配置 JVM 内存监控

### 2. 性能考虑

- **数据库连接池**：确保连接池大小足够支撑并发查询
- **索引优化**：导出查询涉及的字段建议添加索引
- **异步处理**：大数据量操作建议使用异步方式

### 3. 异常处理

- **事务控制**：导入操作建议使用事务，支持回滚
- **重试机制**：网络异常时支持重试
- **日志记录**：详细记录操作日志，便于问题排查

### 4. 安全性

- **文件类型**：严格验证上传文件类型
- **文件大小**：限制上传文件大小，防止攻击
- **数据验证**：所有数据必须经过验证才能入库
- **权限控制**：导入导出操作需要相应权限

### 5. 扩展开发

```java
// 自定义样式提供器
public class CustomStyleProvider implements ExcelStyleProvider {
    @Override
    public WriteCellStyle getHeadWriteCellStyle() {
        WriteCellStyle style = new WriteCellStyle();
        // 自定义表头样式
        return style;
    }

    @Override
    public WriteCellStyle getContentWriteCellStyle() {
        WriteCellStyle style = new WriteCellStyle();
        // 自定义内容样式
        return style;
    }
}

// 使用自定义样式
ExportConfig<UserExportDto> config = ExportConfig.<UserExportDto>builder()
        .modelClass(UserExportDto.class)
        .sheetName("用户数据")
        .data(users)
        .styleProvider(new CustomStyleProvider())
        .useDefaultStyle(false)
        .build();
```

## 📞 版本信息

- **创建时间**: 2025-06-27
- **最后更新**: 2025-07-01
- **版本**: v1.0.0
