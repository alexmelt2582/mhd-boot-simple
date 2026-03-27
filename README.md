# MHD Interview Guide

## 项目概述
这是一个基于 Spring Boot 的示例后台服务（模块 `me-web`），用于示例工程展示，包含权限、用户/角色/菜单管理、操作日志、定时任务、Excel 导入导出等功能。

## 后端代码目录（主要）
- `me-web`：后端服务模块（Maven 子模块）
  - `src/main/java/com/mhd/interview`：应用主代码
    - `module`：业务模块（`auth`, `system`, `test`, ...）
      - `controller`：REST 控制器（如 `module/auth/controller/AuthController.java`，`module/system/controller/SystemUserController.java`）
      - `service` / `service/impl`：业务逻辑实现（如 `SystemUserServiceImpl`）
      - `mapper`：MyBatis Mapper 接口（如 `SystemUserMapper`）
      - `entity` / `model`：实体与 DTO/VO
    - `config`：配置类（如 `WebConfig.java`, `RedisConfig.java`, `UndertowConfig.java`）
    - `common`：通用工具/响应类/异常处理（`GlobalExceptionHandler`, `BaseResponse` 等）
    - `interceptor` / `filter`：拦截器与过滤器（鉴权、请求包装等）
    - `easyexcel`：Excel 导入导出工具
    - `quartz`：调度相关实现
    - `operatelog`：操作日志切面与处理
    - 入口类：`ServerApplication.java`
  - `src/main/resources`
    - `application.yml`, `application-dev.yml`：配置文件
    - `mapper/`：MyBatis XML 文件（`mapper/system/*.xml`, `mapper/auth/*.xml`）
    - `template/`：邮件模板（`email.ftl`）

（可参见代码： [me-web/pom.xml](me-web/pom.xml) 、[me-web/src/main/java/com/mhd/interview](me-web/src/main/java/com/mhd/interview)）

## 关键技术栈
- Spring Boot (Undertow)
- MyBatis-Plus + XML Mapper
- Redis
- Quartz（调度）
- EasyExcel（导入/导出）
- Jasypt（加密配置）、邮件（Freemarker）、验证码
- Lombok、Hutool、Fastjson2

## 当前进展
- 项目基础搭建完成，`me-web` 可作为独立 Spring Boot 应用运行（入口：`ServerApplication.java`）。
- 基本模块已实现：
  - 鉴权/令牌（`module/auth`：`AuthController`, `AuthTokenService` 等）
  - 系统管理（用户/角色/菜单）：控制器、服务、Mapper 与实体/DTO（见 `module/system`）
  - 操作日志（切面、采集、处理）
  - Excel 导入导出工具（`easyexcel`）
  - 定时任务支持（`quartz` 相关类存在）
- 单元测试样例与测试资源位于 `me-web/src/test`，包含部分服务/工具的测试用例。

## 运行（本地开发快速开始）
1. 准备环境：JDK 17+, Maven, MySQL, Redis
2. 导入数据库脚本：`db/create-database_mysql.sql` 与 `db/biz_mysql.sql`
3. 配置 `me-web/src/main/resources/application-dev.yml`（数据库/Redis/邮件等）
4. 在模块 `me-web` 目录下运行
