-- ============================================
-- Search System Database Initialization Script
-- ============================================

CREATE DATABASE IF NOT EXISTS `search_system` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE `search_system`;

-- ----------------------------
-- System User Table
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
    `id` BIGINT NOT NULL COMMENT '主键ID',
    `username` VARCHAR(50) NOT NULL COMMENT '用户名',
    `password` VARCHAR(100) NOT NULL COMMENT '密码',
    `nickname` VARCHAR(50) DEFAULT '' COMMENT '昵称',
    `email` VARCHAR(100) DEFAULT '' COMMENT '邮箱',
    `phone` VARCHAR(20) DEFAULT '' COMMENT '手机号',
    `avatar` VARCHAR(200) DEFAULT '' COMMENT '头像',
    `gender` TINYINT DEFAULT 0 COMMENT '性别(0-未知,1-男,2-女)',
    `status` TINYINT DEFAULT 1 COMMENT '状态(0-禁用,1-正常)',
    `dept_id` BIGINT DEFAULT NULL COMMENT '部门ID',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_by` VARCHAR(50) DEFAULT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_by` VARCHAR(50) DEFAULT NULL,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标志(0-正常,1-删除)',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ----------------------------
-- System Role Table
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
    `id` BIGINT NOT NULL,
    `name` VARCHAR(50) NOT NULL,
    `code` VARCHAR(50) NOT NULL,
    `sort` INT DEFAULT 0,
    `data_scope` TINYINT DEFAULT 1,
    `status` TINYINT DEFAULT 1,
    `remark` VARCHAR(500) DEFAULT NULL,
    `create_by` VARCHAR(50) DEFAULT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_by` VARCHAR(50) DEFAULT NULL,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `del_flag` TINYINT DEFAULT 0,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ----------------------------
-- System Menu Table
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu` (
    `id` BIGINT NOT NULL,
    `parent_id` BIGINT DEFAULT 0 COMMENT '父菜单ID',
    `name` VARCHAR(50) NOT NULL,
    `path` VARCHAR(200) DEFAULT '' COMMENT '路由路径',
    `component` VARCHAR(200) DEFAULT '' COMMENT '组件路径',
    `redirect` VARCHAR(200) DEFAULT '' COMMENT '重定向路径',
    `permission` VARCHAR(100) DEFAULT '' COMMENT '权限标识',
    `icon` VARCHAR(50) DEFAULT '' COMMENT '图标',
    `sort` INT DEFAULT 0 COMMENT '排序',
    `type` TINYINT DEFAULT 1 COMMENT '类型(0-目录,1-菜单,2-按钮)',
    `visible` TINYINT DEFAULT 1 COMMENT '显示状态(0-隐藏,1-显示)',
    `status` TINYINT DEFAULT 1,
    `remark` VARCHAR(500) DEFAULT NULL,
    `create_by` VARCHAR(50) DEFAULT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_by` VARCHAR(50) DEFAULT NULL,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `del_flag` TINYINT DEFAULT 0,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- ----------------------------
-- User-Role Relation Table
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
    `id` BIGINT NOT NULL,
    `user_id` BIGINT NOT NULL COMMENT '用户ID',
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关系表';

-- ----------------------------
-- Role-Menu Relation Table
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu` (
    `id` BIGINT NOT NULL,
    `role_id` BIGINT NOT NULL COMMENT '角色ID',
    `menu_id` BIGINT NOT NULL COMMENT '菜单ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`id`),
    KEY `idx_role_id` (`role_id`),
    KEY `idx_menu_id` (`menu_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关系表';

-- ----------------------------
-- Operate Log Table
-- ----------------------------
DROP TABLE IF EXISTS `sys_oper_log`;
CREATE TABLE `sys_oper_log` (
    `id` BIGINT NOT NULL,
    `title` VARCHAR(50) DEFAULT '' COMMENT '模块标题',
    `business_type` TINYINT DEFAULT 0 COMMENT '业务类型(0-其他,1-新增,2-修改,3-删除,4-授权,5-导出,6-导入,7-强退,8-生成代码,9-清空数据)',
    `method` VARCHAR(200) DEFAULT '' COMMENT '方法名称',
    `request_method` VARCHAR(10) DEFAULT '' COMMENT '请求方式(GET/POST/PUT/DELETE等)',
    `operator_type` TINYINT DEFAULT 1 COMMENT '操作类别(0-其它,1-后台用户,2-手机端用户)',
    `oper_name` VARCHAR(50) DEFAULT '' COMMENT '操作人员',
    `dept_name` VARCHAR(50) DEFAULT '' COMMENT '部门名称',
    `oper_url` VARCHAR(500) DEFAULT '' COMMENT '请求URL',
    `oper_ip` VARCHAR(128) DEFAULT '' COMMENT '主机地址',
    `oper_location` VARCHAR(255) DEFAULT '' COMMENT '操作地点',
    `oper_param` VARCHAR(2000) DEFAULT '' COMMENT '请求参数',
    `json_result` VARCHAR(2000) DEFAULT '' COMMENT '返回参数',
    `status` TINYINT DEFAULT 0 COMMENT '操作状态(0-正常,1-异常)',
    `error_msg` TEXT DEFAULT NULL COMMENT '错误消息',
    `cost_time` BIGINT DEFAULT 0 COMMENT '消耗时间(毫秒)',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标志(0-存在,1-删除)',
    PRIMARY KEY (`id`),
    KEY `idx_create_time` (`create_time`),
    KEY `idx_oper_name` (`oper_name`),
    KEY `idx_business_type` (`business_type`),
    KEY `idx_status` (`status`),
    KEY `idx_dept_name` (`dept_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ----------------------------
-- Login Log Table
-- ----------------------------
DROP TABLE IF EXISTS `sys_login_log`;
CREATE TABLE `sys_login_log` (
    `id` BIGINT NOT NULL,
    `username` VARCHAR(50) DEFAULT '' COMMENT '用户账号',
    `status` TINYINT DEFAULT 0 COMMENT '登录状态(0-成功,1-失败)',
    `ipaddr` VARCHAR(128) DEFAULT '' COMMENT 'IP地址',
    `login_location` VARCHAR(255) DEFAULT '' COMMENT '登录地点',
    `browser` VARCHAR(50) DEFAULT '' COMMENT '浏览器',
    `os` VARCHAR(50) DEFAULT '' COMMENT '操作系统',
    `status_msg` VARCHAR(500) DEFAULT '' COMMENT '提示消息',
    `login_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '登录时间',
    PRIMARY KEY (`id`),
    KEY `idx_login_time` (`login_time`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志表';

-- ----------------------------
-- File Table
-- ----------------------------
DROP TABLE IF EXISTS `sys_file`;
CREATE TABLE `sys_file` (
    `id` BIGINT NOT NULL,
    `name` VARCHAR(200) DEFAULT '' COMMENT '文件名',
    `original_name` VARCHAR(200) DEFAULT '' COMMENT '原始文件名',
    `file_type` VARCHAR(10) DEFAULT '' COMMENT '文件类型',
    `file_suffix` VARCHAR(10) DEFAULT '' COMMENT '文件后缀',
    `url` VARCHAR(500) NOT NULL COMMENT '文件URL地址',
    `encrypt_url` VARCHAR(500) DEFAULT '' COMMENT '安全访问URL',
    `file_size` BIGINT DEFAULT 0 COMMENT '文件大小(字节)',
    `storage_path` VARCHAR(500) DEFAULT '' COMMENT '文件存储路径',
    `create_by` VARCHAR(50) DEFAULT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_by` VARCHAR(50) DEFAULT NULL,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `del_flag` TINYINT DEFAULT 0,
    `remark` VARCHAR(500) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件表';

-- ----------------------------
-- Search Source Table
-- ----------------------------
DROP TABLE IF EXISTS `search_source`;
CREATE TABLE `search_source` (
    `id` BIGINT NOT NULL,
    `name` VARCHAR(100) NOT NULL COMMENT '数据源名称',
    `source_type` VARCHAR(50) NOT NULL COMMENT '数据源类型: MYSQL, ELASTICSEARCH, HTTP_API, DATABASE',
    `host` VARCHAR(200) DEFAULT '' COMMENT '连接地址',
    `port` INT DEFAULT 0 COMMENT '端口',
    `database_name` VARCHAR(100) DEFAULT '' COMMENT '数据库名',
    `username` VARCHAR(100) DEFAULT '' COMMENT '用户名',
    `password` VARCHAR(200) DEFAULT '' COMMENT '密码(加密存储)',
    `config_json` TEXT DEFAULT NULL COMMENT '额外配置(JSON格式)',
    `test_result` VARCHAR(200) DEFAULT '' COMMENT '测试结果描述',
    `test_status` TINYINT DEFAULT 0 COMMENT '测试结果状态(0-未测试,1-成功,2-失败)',
    `status` TINYINT DEFAULT 1 COMMENT '状态(0-禁用,1-启用)',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_by` VARCHAR(50) DEFAULT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_by` VARCHAR(50) DEFAULT NULL,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `del_flag` TINYINT DEFAULT 0 COMMENT '删除标志(0-正常,1-删除)',
    PRIMARY KEY (`id`),
    KEY `idx_source_type` (`source_type`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='搜索数据源表';

-- ----------------------------
-- Search Config Table
-- ----------------------------
DROP TABLE IF EXISTS `search_config`;
CREATE TABLE `search_config` (
    `id` BIGINT NOT NULL,
    `source_id` BIGINT NOT NULL COMMENT '关联数据源ID',
    `name` VARCHAR(100) NOT NULL COMMENT '配置名称',
    `query_type` VARCHAR(50) DEFAULT '' COMMENT '查询类型: KEYWORD, SEMANTIC, HYBRID, FULLTEXT',
    `query_fields` TEXT DEFAULT NULL COMMENT '查询字段列表(JSON格式)',
    `return_fields` TEXT DEFAULT NULL COMMENT '返回字段列表(JSON格式)',
    `filter_params` TEXT DEFAULT NULL COMMENT '过滤参数(JSON格式)',
    `sort_config` TEXT DEFAULT NULL COMMENT '排序配置(JSON格式)',
    `page_size` INT DEFAULT 10 COMMENT '默认分页大小',
    `enable_highlight` TINYINT DEFAULT 0 COMMENT '是否启用高亮(0-否,1-是)',
    `highlight_fields` TEXT DEFAULT NULL COMMENT '高亮字段(JSON格式)',
    `rerank_config` TEXT DEFAULT NULL COMMENT '重排序配置(JSON格式)',
    `status` TINYINT DEFAULT 1 COMMENT '状态(0-禁用,1-启用)',
    `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
    `create_by` VARCHAR(50) DEFAULT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_by` VARCHAR(50) DEFAULT NULL,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `del_flag` TINYINT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_source_id` (`source_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='搜索配置表';

-- ----------------------------
-- Search Task Table
-- ----------------------------
DROP TABLE IF EXISTS `search_task`;
CREATE TABLE `search_task` (
    `id` BIGINT NOT NULL,
    `name` VARCHAR(100) NOT NULL COMMENT '任务名称',
    `source_id` BIGINT NOT NULL COMMENT '数据源ID',
    `config_id` BIGINT NOT NULL COMMENT '搜索配置ID',
    `task_type` VARCHAR(50) DEFAULT 'INCREMENTAL' COMMENT '任务类型: FULL, INCREMENTAL',
    `schedule` VARCHAR(50) DEFAULT '' COMMENT '调度表达式(Cron格式)',
    `last_run_time` DATETIME DEFAULT NULL COMMENT '上次执行时间',
    `next_run_time` DATETIME DEFAULT NULL COMMENT '下次执行时间',
    `status` TINYINT DEFAULT 0 COMMENT '状态(0-停止,1-运行中,2-暂停)',
    `execute_status` TINYINT DEFAULT 0 COMMENT '执行状态(0-未执行,1-成功,2-失败)',
    `total_pages` BIGINT DEFAULT 0 COMMENT '总页数',
    `processed_pages` BIGINT DEFAULT 0 COMMENT '已处理页数',
    `success_count` INT DEFAULT 0 COMMENT '成功数量',
    `fail_count` INT DEFAULT 0 COMMENT '失败数量',
    `error_msg` TEXT DEFAULT NULL COMMENT '错误信息',
    `execute_log` TEXT DEFAULT NULL COMMENT '执行日志',
    `create_by` VARCHAR(50) DEFAULT NULL,
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `update_by` VARCHAR(50) DEFAULT NULL,
    `update_time` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    `del_flag` TINYINT DEFAULT 0,
    PRIMARY KEY (`id`),
    KEY `idx_source_id` (`source_id`),
    KEY `idx_status` (`status`),
    KEY `idx_schedule_status` (`schedule`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='搜索任务表';

-- ----------------------------
-- Default Data
-- ----------------------------

-- 超级管理员角色
INSERT INTO `sys_role` (`id`, `name`, `code`, `sort`, `data_scope`, `status`, `remark`) VALUES
(1, '超级管理员', 'admin', 1, 1, 1, '超级管理员角色，拥有所有权限');

-- 普通用户角色
INSERT INTO `sys_role` (`id`, `name`, `code`, `sort`, `data_scope`, `status`, `remark`) VALUES
(2, '普通用户', 'common', 2, 2, 1, '普通用户角色');

-- 超级管理员账号
-- 密码: admin123 (BCrypt加密)
INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`, `email`, `phone`, `gender`, `status`, `remark`) VALUES
(1, 'admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOXZ2qLdWpX8h2KfYqJX5kF5K8y3.', '超级管理员', 'admin@search.com', '13800138000', 1, 1, '超级管理员账号');

-- 测试用户
INSERT INTO `sys_user` (`id`, `username`, `password`, `nickname`, `email`, `phone`, `gender`, `status`, `remark`) VALUES
(2, 'testuser', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOXZ2qLdWpX8h2KfYqJX5kF5K8y3.', '测试用户', 'test@search.com', '13800138001', 0, 1, '测试账号');

-- 用户角色关联
INSERT INTO `sys_user_role` (`id`, `user_id`, `role_id`) VALUES
(1, 1, 1);
INSERT INTO `sys_user_role` (`id`, `user_id`, `role_id`) VALUES
(2, 2, 2);

-- 菜单树
-- 根目录菜单
INSERT INTO `sys_menu` (`id`, `parent_id`, `name`, `path`, `component`, `redirect`, `permission`, `icon`, `sort`, `type`, `visible`, `status`, `remark`) VALUES
(10, 0, '仪表盘', '/dashboard', 'dashboard/index', '', '', 'home-filled', 1, 1, 1, 1, '系统仪表盘页面'),

-- 系统管理目录
(1, 0, '系统管理', '/system', '', '', '', 'menu', 2, 0, 1, 1, '系统管理目录'),
-- 系统管理子菜单
(2, 1, '用户管理', '/system/user', 'system/user/index', '', 'system:user:list', 'user', 1, 1, 1, 1, '用户管理页面'),
(3, 1, '角色管理', '/system/role', 'system/role/index', '', 'system:role:list', 'tools', 2, 1, 1, 1, '角色管理页面'),
(4, 1, '菜单管理', '/system/menu', 'system/menu/index', '', 'system:menu:list', 'document', 3, 1, 1, 1, '菜单管理页面'),
-- 搜索管理目录
(6, 0, '搜索管理', '/search', '', '', '', 'search', 3, 0, 1, 1, '搜索管理目录'),
-- 搜索管理子菜单
(7, 6, '数据源管理', '/search/source', 'search/source/index', '', 'search:source:list', 'link', 1, 1, 1, 1, '数据源管理页面'),
(8, 6, '搜索配置', '/search/config', 'search/config/index', '', 'search:config:list', 'setting', 2, 1, 1, 1, '搜索配置页面'),
(9, 6, '搜索任务', '/search/task', 'search/task/index', '', 'search:task:list', 'timer', 3, 1, 1, 1, '定时搜索任务管理'),
-- 监控管理目录
(11, 0, '监控管理', '/monitor', '', '', '', 'monitor', 4, 0, 1, 1, '监控管理目录'),
-- 监控管理子菜单
(12, 11, '操作日志', '/monitor/operlog', 'monitor/operlog/index', '', 'monitor:operlog:list', 'document', 1, 1, 1, 1, '操作日志页面'),
(13, 11, '登录日志', '/monitor/loginlog', 'monitor/loginlog/index', '', 'monitor:loginlog:list', 'monitor', 2, 1, 1, 1, '登录日志页面');

-- 用户管理按钮权限 (type=2)
INSERT INTO `sys_menu` (`id`, `parent_id`, `name`, `path`, `component`, `redirect`, `permission`, `icon`, `sort`, `type`, `visible`, `status`, `remark`) VALUES
-- 用户管理按钮
(20, 2, '新增用户', '', 'system/user/index', '', 'system:user:add', '', 1, 2, 1, 1, ''),
(21, 2, '修改用户', '', 'system/user/index', '', 'system:user:edit', '', 2, 2, 1, 1, ''),
(22, 2, '删除用户', '', 'system/user/index', '', 'system:user:remove', '', 3, 2, 1, 1, ''),
(23, 2, '重置密码', '', 'system/user/index', '', 'system:user:resetPwd', '', 4, 2, 1, 1, ''),
(24, 2, '导入用户', '', 'system/user/index', '', 'system:user:import', '', 5, 2, 1, 1, ''),
(25, 2, '导出用户', '', 'system/user/index', '', 'system:user:export', '', 6, 2, 1, 1, ''),

-- 角色管理按钮
(30, 3, '新增角色', '', 'system/role/index', '', 'system:role:add', '', 1, 2, 1, 1, ''),
(31, 3, '修改角色', '', 'system/role/index', '', 'system:role:edit', '', 2, 2, 1, 1, ''),
(32, 3, '删除角色', '', 'system/role/index', '', 'system:role:remove', '', 3, 2, 1, 1, ''),
(33, 3, '分配用户', '', 'system/role/index', '', 'system:role:selectUser', '', 4, 2, 1, 1, ''),

-- 菜单管理按钮
(40, 4, '新增菜单', '', 'system/menu/index', '', 'system:menu:add', '', 1, 2, 1, 1, ''),
(41, 4, '修改菜单', '', 'system/menu/index', '', 'system:menu:edit', '', 2, 2, 1, 1, ''),
(42, 4, '删除菜单', '', 'system/menu/index', '', 'system:menu:remove', '', 3, 2, 1, 1, '');

-- 超级管理员角色权限(全部菜单)
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`) VALUES
(1, 1, 1),  (2, 1, 2),  (3, 1, 3),  (4, 1, 4),  (5, 1, 5),
(6, 1, 6),  (7, 1, 7),  (8, 1, 8),  (9, 1, 9),  (10, 1, 10),
(11, 1, 11), (12, 1, 12), (13, 1, 13),
-- 按钮权限
(14, 1, 20), (15, 1, 21), (16, 1, 22), (17, 1, 23), (18, 1, 24), (19, 1, 25),
(20, 1, 30), (21, 1, 31), (22, 1, 32), (23, 1, 33),
(24, 1, 40), (25, 1, 41), (26, 1, 42);

-- 普通用户角色权限(仅仪表盘+个人中心)
INSERT INTO `sys_role_menu` (`id`, `role_id`, `menu_id`) VALUES
(27, 2, 10), (28, 2, 5);