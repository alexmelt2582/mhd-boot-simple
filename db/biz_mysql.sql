/*
 Navicat Premium Dump SQL

 Source Server         : localhost_3306
 Source Server Type    : MySQL
 Source Server Version : 80032 (8.0.32)
 Source Host           : localhost:3306
 Source Schema         : me-website

 Target Server Type    : MySQL
 Target Server Version : 80032 (8.0.32)
 File Encoding         : 65001

 Date: 17/07/2025 23:45:26
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for auth_token
-- ----------------------------
DROP TABLE IF EXISTS `auth_token`;
CREATE TABLE `auth_token` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `token` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户token',
  `expire_time` datetime NOT NULL COMMENT '过期时间',
  `update_time` datetime NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='权限-token表';

-- ----------------------------
-- Records of auth_token
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for system_log
-- ----------------------------
DROP TABLE IF EXISTS `system_log`;
CREATE TABLE `system_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `operate_description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '操作描述',
  `operate_type` tinyint DEFAULT NULL COMMENT '操作类型：1 查询 2 新增 3 修改 4 删除 5 导出 6 导入 0 其他',
  `operate_module` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '操作模块',
  `operate_result` tinyint NOT NULL COMMENT '操作结果： 0 成功 1 失败',
  `operate_exception_detail` blob COMMENT '操作异常信息',
  `request_method` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '请求方法',
  `request_params` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '请求参数',
  `request_ip` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '请求IP',
  `request_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '请求地址',
  `request_browser` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '请求浏览器',
  `request_result` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci COMMENT '请求结果',
  `duration` bigint DEFAULT NULL COMMENT '请求耗时，单位毫秒',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='系统-日志表';

-- ----------------------------
-- Records of system_log
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for system_menu
-- ----------------------------
DROP TABLE IF EXISTS `system_menu`;
CREATE TABLE `system_menu` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '菜单ID',
  `parent_id` bigint NOT NULL DEFAULT '0' COMMENT '父菜单ID',
  `title` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '菜单名称',
  `type` tinyint NOT NULL COMMENT '菜单类型（0 目录 1 菜单 2 按钮）',
  `sort` int NOT NULL DEFAULT '0' COMMENT '显示顺序',
  `path` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '路由地址',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '组件名称',
  `component` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '组件路径',
  `hidden` tinyint DEFAULT NULL COMMENT '是否可见（0 隐藏 1 可见）',
  `icon` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '菜单图标',
  `always_show` tinyint DEFAULT NULL COMMENT '是否总是显示（0 显示 1 不显示，适用于只有一个子菜单时）',
  `is_iframe` tinyint DEFAULT NULL COMMENT '是否外链（0 外链 1 不是外链）',
  `is_breadcrumb` tinyint DEFAULT NULL COMMENT '是否在面包屑显示（0 显示 1 不显示）',
  `is_keep_alive` tinyint DEFAULT NULL COMMENT '是否缓存（0 缓存 1 不缓存）',
  `is_affix` tinyint DEFAULT NULL COMMENT '是否固定在标签页（0 固定 1 不固定）',
  `permission` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '权限标识',
  `creator` bigint NOT NULL COMMENT '创建者',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `updater` bigint NOT NULL COMMENT '更新者',
  `update_time` datetime NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=COMPACT COMMENT='系统-菜单表';

-- ----------------------------
-- Records of system_menu
-- ----------------------------
BEGIN;
INSERT INTO `system_menu` (`id`, `parent_id`, `title`, `type`, `sort`, `path`, `name`, `component`, `hidden`, `icon`, `always_show`, `is_iframe`, `is_breadcrumb`, `is_keep_alive`, `is_affix`, `permission`, `creator`, `create_time`, `updater`, `update_time`) VALUES (1, 0, '系统管理', 0, 1, '/system', NULL, NULL, 1, 'system', 0, NULL, NULL, NULL, NULL, NULL, 1, '2025-05-30 12:17:28', 1, '2025-05-30 12:17:28');
INSERT INTO `system_menu` (`id`, `parent_id`, `title`, `type`, `sort`, `path`, `name`, `component`, `hidden`, `icon`, `always_show`, `is_iframe`, `is_breadcrumb`, `is_keep_alive`, `is_affix`, `permission`, `creator`, `create_time`, `updater`, `update_time`) VALUES (2, 1, '菜单管理', 1, 1, 'menu', 'SystemMenu', 'system/menu/index', 1, 'menu', NULL, 1, 0, 1, 1, NULL, 1, '2025-05-30 12:18:47', 1, '2025-06-02 23:56:52');
INSERT INTO `system_menu` (`id`, `parent_id`, `title`, `type`, `sort`, `path`, `name`, `component`, `hidden`, `icon`, `always_show`, `is_iframe`, `is_breadcrumb`, `is_keep_alive`, `is_affix`, `permission`, `creator`, `create_time`, `updater`, `update_time`) VALUES (3, 0, '百度一下', 1, 2, 'http://www.baidu.com', NULL, NULL, 1, 'chain', NULL, 0, NULL, NULL, NULL, NULL, 1, '2025-05-30 12:35:11', 1, '2025-05-30 12:35:11');
INSERT INTO `system_menu` (`id`, `parent_id`, `title`, `type`, `sort`, `path`, `name`, `component`, `hidden`, `icon`, `always_show`, `is_iframe`, `is_breadcrumb`, `is_keep_alive`, `is_affix`, `permission`, `creator`, `create_time`, `updater`, `update_time`) VALUES (4, 1, '角色管理', 1, 2, 'role', 'SystemRole', 'system/role/index', 1, 'role', NULL, 1, 0, 1, 1, NULL, 1, '2025-06-02 16:58:46', 1, '2025-06-03 21:31:10');
INSERT INTO `system_menu` (`id`, `parent_id`, `title`, `type`, `sort`, `path`, `name`, `component`, `hidden`, `icon`, `always_show`, `is_iframe`, `is_breadcrumb`, `is_keep_alive`, `is_affix`, `permission`, `creator`, `create_time`, `updater`, `update_time`) VALUES (5, 1, '用户管理', 1, 3, 'user', 'SystemUser', 'system/user/index', 1, 'user', NULL, 1, 0, 1, 1, '', 1, '2025-06-03 21:49:01', 1, '2025-06-03 21:49:01');
INSERT INTO `system_menu` (`id`, `parent_id`, `title`, `type`, `sort`, `path`, `name`, `component`, `hidden`, `icon`, `always_show`, `is_iframe`, `is_breadcrumb`, `is_keep_alive`, `is_affix`, `permission`, `creator`, `create_time`, `updater`, `update_time`) VALUES (6, 1, '系统日志', 1, 4, 'log', 'SystemLog', 'system/log/index', 1, 'log', NULL, 1, 0, 1, 1, NULL, 1, '2025-06-06 22:37:49', 1, '2025-06-06 22:37:55');
COMMIT;

-- ----------------------------
-- Table structure for system_role
-- ----------------------------
DROP TABLE IF EXISTS `system_role`;
CREATE TABLE `system_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色名称',
  `creator` bigint NOT NULL COMMENT '创建者',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `updater` bigint NOT NULL COMMENT '更新者',
  `update_time` datetime NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='系统-角色表';

-- ----------------------------
-- Records of system_role
-- ----------------------------
BEGIN;
INSERT INTO `system_role` (`id`, `name`, `creator`, `create_time`, `updater`, `update_time`) VALUES (1, '管理员', -1, '2025-05-26 10:19:56', 1, '2025-06-03 22:49:14');
INSERT INTO `system_role` (`id`, `name`, `creator`, `create_time`, `updater`, `update_time`) VALUES (2, '普通用户', 1, '2025-06-03 22:49:33', 1, '2025-06-03 22:49:33');
COMMIT;

-- ----------------------------
-- Table structure for system_role_menu
-- ----------------------------
DROP TABLE IF EXISTS `system_role_menu`;
CREATE TABLE `system_role_menu` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  `menu_id` bigint NOT NULL COMMENT '菜单ID',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='系统-角色和菜单关联表';

-- ----------------------------
-- Records of system_role_menu
-- ----------------------------
BEGIN;
INSERT INTO `system_role_menu` (`id`, `role_id`, `menu_id`) VALUES (1, 1, 1);
INSERT INTO `system_role_menu` (`id`, `role_id`, `menu_id`) VALUES (2, 1, 2);
INSERT INTO `system_role_menu` (`id`, `role_id`, `menu_id`) VALUES (3, 1, 3);
INSERT INTO `system_role_menu` (`id`, `role_id`, `menu_id`) VALUES (4, 1, 4);
INSERT INTO `system_role_menu` (`id`, `role_id`, `menu_id`) VALUES (5, 1, 5);
INSERT INTO `system_role_menu` (`id`, `role_id`, `menu_id`) VALUES (6, 2, 3);
INSERT INTO `system_role_menu` (`id`, `role_id`, `menu_id`) VALUES (7, 1, 6);
COMMIT;

-- ----------------------------
-- Table structure for system_user
-- ----------------------------
DROP TABLE IF EXISTS `system_user`;
CREATE TABLE `system_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户账号',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户密码',
  `nick_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '用户昵称',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '备注',
  `email` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '用户邮箱',
  `mobile` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '手机号码',
  `gender` tinyint NOT NULL DEFAULT '0' COMMENT '用户性别（0 男 1 女）',
  `avatar` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '用户头像',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '账号状态（0 正常 1 停用）',
  `login_ip` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci DEFAULT NULL COMMENT '最后登录IP',
  `login_time` datetime DEFAULT NULL COMMENT '最后登陆时间',
  `creator` bigint NOT NULL COMMENT '创建者',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  `updater` bigint NOT NULL COMMENT '更新者',
  `update_time` datetime NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC COMMENT='系统-用户表';

-- ----------------------------
-- Records of system_user
-- ----------------------------
BEGIN;
INSERT INTO `system_user` (`id`, `username`, `password`, `nick_name`, `remark`, `email`, `mobile`, `gender`, `avatar`, `status`, `login_ip`, `login_time`, `creator`, `create_time`, `updater`, `update_time`) VALUES (1, 'admin', '45132c62721b1f2496326ead8847d8b6', '超级管理员', NULL, NULL, '18834548787', 1, 'upload\\img\\avatar\\file-202505291727387.png', 0, '192.168.241.238', '2025-06-07 10:33:33', -1, '2025-05-26 10:20:56', 1, '2025-06-07 10:33:33');
INSERT INTO `system_user` (`id`, `username`, `password`, `nick_name`, `remark`, `email`, `mobile`, `gender`, `avatar`, `status`, `login_ip`, `login_time`, `creator`, `create_time`, `updater`, `update_time`) VALUES (2, 'test1', '45132c62721b1f2496326ead8847d8b6', '测试用户1', NULL, NULL, '', 1, 'upload\\img\\default\\default_user_avatar.jpg', 0, '192.168.95.238', '2025-06-06 00:24:14', 1, '2025-06-06 00:20:50', 1, '2025-06-06 22:00:06');
COMMIT;

-- ----------------------------
-- Table structure for system_user_role
-- ----------------------------
DROP TABLE IF EXISTS `system_user_role`;
CREATE TABLE `system_user_role` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role_id` bigint NOT NULL COMMENT '角色ID',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci ROW_FORMAT=DYNAMIC COMMENT='系统-用户和角色关联表';

-- ----------------------------
-- Records of system_user_role
-- ----------------------------
BEGIN;
INSERT INTO `system_user_role` (`id`, `user_id`, `role_id`) VALUES (1, 1, 1);
INSERT INTO `system_user_role` (`id`, `user_id`, `role_id`) VALUES (2, 2, 2);
COMMIT;

SET FOREIGN_KEY_CHECKS = 1;
