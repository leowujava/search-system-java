# Search System - 搜索管理后台框架设计文档

> 日期: 2026-07-03
> 状态: 待确认

## 1. 项目概述

搜索管理后台是一个基于 Spring Boot 3 + Vue 3 的全栈后台管理系统，为搜索业务提供完整的配置管理、数据查询和系统管理能力。目标是快速搭建可复用的后台框架，开箱即用。

## 2. 技术栈

| 层级 | 技术选型 | 版本 |
|------|---------|------|
| 后端框架 | Spring Boot | 3.2.x |
| ORM | MyBatis-Plus | 3.5.x |
| 安全认证 | Spring Security + JWT | Spring Security 6.x / jjwt 0.12.x |
| 数据库 | MySQL | 8.0+ |
| 缓存 | Redis | 7.x |
| 接口文档 | Knife4j (Swagger3) | 4.x |
| 工具库 | Hutool、Lombok、MapStruct | 最新稳定版 |
| 前端框架 | Vue | 3.4.x |
| UI 组件 | Element Plus | 2.6.x |
| 构建工具 | Vite | 5.x |
| 状态管理 | Pinia | 2.1.x |
| HTTP 客户端 | Axios | 1.6.x |
| 构建工具 | Maven | 3.9+ / Gradle |

## 3. 项目结构

```
search-system-java/
├── backend/                          # Spring Boot 后端
│   ├── search-api/                   # API 模块（Controller 层）
│   ├── search-common/                # 公共模块（工具类、异常、统一响应）
│   ├── search-module/                # 业务模块
│   │   ├── search-user/              # 用户/角色/权限模块
│   │   ├── search-search/            # 搜索管理模块
│   │   ├── search-log/               # 操作日志模块
│   │   ├── search-file/              # 文件上传/管理模块
│   │   └── search-dashboard/         # 仪表盘/统计模块
│   └── search-app/                   # 启动模块（main + 配置）
├── frontend/                         # Vue 3 前端
│   ├── public/
│   ├── src/
│   │   ├── api/                      # 接口封装（Axios 实例 + 请求拦截）
│   │   ├── views/                    # 页面组件
│   │   ├── router/                   # 路由配置 + 守卫
│   │   ├── store/                    # Pinia 状态管理（user/app)
│   │   ├── components/               # 公共组件
│   │   ├── directives/               # 权限指令 (v-has)
│   │   ├── utils/                    # 工具函数
│   │   ├── layout/                   # 布局组件（侧边栏、头部、标签页）
│   │   ├── styles/                   # 全局样式
│   │   ├── App.vue
│   │   └── main.js
│   ├── package.json
│   ├── vite.config.js
│   └── README.md
└── sql/                              # 数据库脚本
```

## 4. 后端模块设计

### 4.1 search-common（公共模块）

**职责**：定义项目中通用的基础类，所有业务模块依赖它。

**内容**：
- `Result` — 统一响应格式（code / message / data / timestamp）
- `ErrorCode` — 错误码枚举（SUCCESS / PARAM_ERROR / FORBIDDEN / NOT_FOUND / BUS_ERROR / AUTH_ERROR 等）
- `GlobalExceptionHandler` — 全局异常处理器
- `QueryRequest` / `PageRequest` — 通用查询参数基类
- `BaseEntity` — 实体基类（id / createBy / createTime / updateBy / updateTime / remark）
- `PageQuery` / `PageResult<T>` — 分页通用结构
- 工具类（文件、日期、加密、分页查询等）
- `@`注解（@Log、@DataScope、@Sensitive 等自定义注解）

### 4.2 search-user（用户与权限模块）

**职责**：完整的用户认证与 RBAC 权限管理。

**核心功能**：
- 用户管理：新增/编辑/删除/导入/导出、重置密码、状态切换
- 角色管理：CRUD、菜单分配、权限码分配、用户分配
- 菜单管理：树形菜单列表（图标/路径/排序/权限码）、按钮权限管理
- 个人中心：修改资料、修改密码
- 登录/登出：账号密码登录、验证码、Token 刷新

**数据表**：
| 表名 | 说明 |
|------|------|
| sys_user | 用户表（id, username, password, nickname, email, phone, status, dept_id, create_time 等） |
| sys_role | 角色表（id, name, code, sort, data_scope, status, create_time） |
| sys_menu | 菜单表（id, parent_id, name, path, component, permission, icon, sort, type[菜单/按钮], status, create_time） |
| sys_user_role | 用户角色关联 |
| sys_role_menu | 角色菜单关联 |

**安全配置**：
- Spring Security 自定义认证过滤器
- JWT Token 生成/校验/刷新
- 权限验证：`SecurityUtils.hasRole()`, `SecurityUtils.hasPermission()`
- 接口级权限：`@PreAuthorize("@ss.hasPermi('system:user:list')")`
- 前端级权限：`v-has` 指令控制按钮可见性

### 4.3 search-search（搜索管理模块）

**职责**：搜索业务的核心管理功能。

**核心功能**：
- 数据源管理：配置搜索连接的数据源（关系型数据库/ES/文件系统等），CRUD + 连接测试
- 搜索配置：管理搜索任务（搜索名称、数据源、索引字段、查询条件、排序规则、分页参数），支持模板化搜索
- 搜索任务：创建/启停/执行/预览搜索任务，查看执行状态和日志
- 结果查询：按条件查询搜索结果，支持导出 Excel
- 搜索模板：常用搜索条件模板管理，快速复用配置

**数据表**：
| 表名 | 说明 |
|------|------|
| search_source | 数据源配置表（id, name, type, config_json, status, create_time） |
| search_config | 搜索配置表（id, name, source_id, index_fields, query_conditions_json, sort_json, status, create_time） |
| search_task | 搜索任务表（id, config_id, name, params_json, status, total_count, start_time, end_time） |
| search_template | 搜索模板表（id, name, conditions_json, create_time） |

### 4.4 search-log（操作日志模块）

**职责**：记录用户操作行为，便于审计和问题排查。

**核心功能**：
- 操作日志：通过 `@Log` 注解自动记录请求URI、请求参数、响应结果、操作人、IP、耗时
- 登录日志：记录用户登录/登出行为，包含IP、浏览器、操作系统、状态
- 日志查询与导出：多条件筛选、分页、导出

**数据表**：
| 表名 | 说明 |
|------|------|
| sys_oper_log | 操作日志表（id, title, business_type, method, operator_type, oper_name, dept_name, oper_url, oper_ip, oper_param, json_result, status, error_msg, oper_time） |
| sys_login_log | 登录日志表（id, login_name, ip, user_agent, browser, os, status, msg, login_time） |

### 4.5 search-file（文件管理模块）

**职责**：文件上传、下载和管理。

**核心功能**：
- 文件上传：单文件/多文件上传、拖拽上传、图片裁剪、图片预览
- 文件下载/删除：根据文件ID下载或删除文件
- 分片上传：大文件分片、断点续传
- 存储策略：本地存储 / OSS 存储（阿里云OSS/腾讯云COS）配置

**数据表**：
| 表名 | 说明 |
|------|------|
| sys_file | 文件信息表（id, name, original_name, url, file_size, content_type, storage_type, create_by, create_time） |

### 4.6 search-dashboard（仪表盘模块）

**职责**：系统运行概览和数据统计。

**核心功能**：
- 系统信息：服务器CPU/内存/磁盘使用率
- 统计卡片：用户数、角色数、日志数、搜索任务数等
- 登录趋势：近7日/近30日登录次数折线图
- 操作日志趋势

## 5. 前端模块设计

### 5.1 全局基础

**入口**：`src/main.js`
- 引入 Element Plus、Pinia、Router、全局样式
- 配置全局过滤器、指令

**布局组件**：`src/layout/`
- `index.vue` — 整体布局（侧边栏 + 顶部导航 + 内容区 + 标签页导航）
- `Sidebar` — 左侧菜单（递归渲染路由配置，支持折叠）
- `Navbar` — 顶部导航栏（面包屑、用户信息、全屏）
- `TagsView` — 标签页导航（可关闭、可刷新）

**路由与守卫**：`src/router/`
- 路由表定义（静态路由 + 动态路由）
- 页面守卫：未登录 → 跳转登录
- Token 守卫：有 Token 无菜单 → 重新获取用户信息

**状态管理**：`src/store/`
- `user.ts` — 用户信息、Token、角色权限
- `app.ts` — 侧边栏折叠状态、主题色
- `tagsView.ts` — 标签页状态

**权限机制**：`src/directives/permission/`
- `v-has` 指令：根据权限码控制元素显示/隐藏
- 路由级权限：导航守卫中根据用户角色/权限控制页面访问

### 5.2 页面模块

#### 登录页（login）
- 账号密码登录、验证码、记住密码
- 响应式表单

#### 仪表盘（dashboard）
- 统计卡片（用户数、角色数等）
- Chart.js / ECharts 图表
- 服务器状态展示

#### 系统管理（system）
- **用户管理**：搜索条件卡片、用户表格、新增/编辑/删除/导入/导出、角色分配弹窗
- **角色管理**：角色列表、角色编辑（基本信息 + 菜单权限树 + 按钮权限 + 用户分配）
- **菜单管理**：树形表格（父级菜单展示）、新增/编辑/删除、图标选择器、权限码输入
- **个人信息**：修改资料、修改密码、头像上传

#### 搜索管理（search）
- **数据源管理**：数据源列表、新增/编辑/删除、连接测试
- **搜索配置**：配置列表、新建搜索（选择数据源、配置索引字段、查询条件、排序规则）、编辑/停用/删除
- **搜索任务**：任务列表（状态：待执行/执行中/已完成）、执行/停止、查看结果
- **结果查询**：查询条件表单、结果表格、字段导出

#### 监控管理（monitor）
- **操作日志**：多条件筛选列表、日志详情、批量删除
- **登录日志**：登录记录列表、IP 地理位置展示
- **在线用户**：当前活跃用户列表、强制下线

#### 文件管理（tool/file）
- 文件列表（缩略图/列表视图切换）
- 上传（拖拽/选择）、预览删除、分类管理

### 5.3 通用组件

| 组件 | 说明 |
|------|------|
| `Pagination` | 分页组件（后端分页模式） |
| `SearchForm` | 搜索条件表单（可折叠展开） |
| `CrudTable` | 增强表格（增删改查操作栏） |
| `DictTag` | 字典标签渲染 |
| `IconSelector` | 图标选择器（Element Plus 图标库） |
| `RichEditor` | 富文本编辑器 |
| `ImageUpload` | 图片上传裁剪 |
| `FileUpload` | 文件上传 |

## 6. 前后端交互方案

### 6.1 认证流程

```
1. 前端：用户输入账号密码 → 调用 /auth/login
2. 后端：校验成功 → 生成 JWT（access_token + refresh_token） → 写入 login_log → 返回
3. 前端：存储 Token 到 localStorage（key: Authorization）
4. 前端：获取用户信息 /user/info → 获取角色/权限码/菜单树
5. 前端：动态注册路由 + 生成侧边栏菜单
6. 后续请求：Axios 拦截器自动携带 Authorization: Bearer {token}
7. 后端：SecurityFilterChain 校验 Token → 设置 SecurityContext
8. Token 过期前自动调用 /auth/refresh 刷新
```

### 6.2 统一响应格式

```json
{
  "code": 200,
  "msg": "success",
  "data": { ... },
  "timestamp": 1719999999000
}
```

错误响应：
```json
{
  "code": 500,
  "msg": "操作失败：xxx数据库异常",
  "data": null
}
```

### 6.3 分页约定

请求：`GET /api/user/list?pageNum=1&pageSize=10&username=admin`
响应 data 包含分页信息：
```json
{
  "code": 200,
  "data": {
    "records": [...],
    "total": 100,
    "pageNum": 1,
    "pageSize": 10,
    "pages": 10
  }
}
```

### 6.4 错误处理

- 前端 Axios 拦截器统一处理 401（清除Token→跳转登录）、403（提示无权限）、5xx（统一错误页）
- 后端全局异常处理器捕获所有未处理异常，返回统一错误格式
- 业务异常使用 `BizException` 抛出，携带 ErrorCode

## 7. 开发规范

### 7.1 后端

| 规范项 | 规则 |
|--------|------|
| 包命名 | `com.search.{module}.{layer}` (如 `com.search.user.controller`) |
| 层结构 | Controller → Service → Service Impl → Mapper → Entity |
| ID 策略 | 雪花算法（IdType.ASSIGN_ID） |
| 软删除 | 使用 MyBatis-Plus 逻辑删除（del_flag 字段） |
| SQL 注入 | 使用 `#{} ` 预编译，禁止 `${}` |
| 接口文档 | Controller 方法必须加 `@Operation` 注解 |

### 7.2 前端

| 规范项 | 规则 |
|--------|------|
| 组件命名 | 大驼峰，单页组件放 views，复用组件放 components |
| API 文件 | 按模块分文件（如 `user.js`、`search.js`） |
| 变量命名 | 小驼峰，常量全大写 |
| 样式 | 模块化 CSS（scoped），公共样式放全局 |

### 7.3 Git 提交规范

```
feat: 新增功能
fix: 修复bug
docs: 文档更新
style: 格式调整
refactor: 重构
test: 测试相关
chore: 构建/工具链
```

## 8. 数据库初始化

- SQL 脚本存放于 `sql/` 目录
- `init.sql` — 建表脚本、基础数据（默认管理员 admin/admin123）
- 执行顺序：公共字段/表 → 用户权限表 → 搜索业务表 → 日志表 → 文件表

初始化数据：
- 默认管理员账号：`admin` / 密码 `admin123`（BCrypt 加密）
- 超级管理员角色：拥有所有权限
- 默认菜单：系统管理、搜索管理、监控管理、文件管理、仪表盘

## 9. 配置说明

### 后端配置（application.yml）

| 配置项 | 说明 |
|--------|------|
| server.port | 服务端口（默认 8080） |
| spring.datasource | MySQL 连接 |
| spring.redis | Redis 连接 |
| mybatis-plus | 驼峰、逻辑删除、主键策略 |
| spring.security | JWT 过滤器、匿名路径 |
| file.path | 文件存储路径 |
| file.aws/aliyun | OSS 配置（可选） |

### 前端配置（vite.config.js）

| 配置项 | 说明 |
|--------|------|
| proxy | 开发代理（/api → 后端服务地址） |
| resolve.alias | 路径别名（@ → src） |

## 10. MVP 范围

优先实现核心功能，确保框架可用：

**P0（首批实现）**：
- 后端：search-common、search-user、search-log、统一响应、JWT 认证、全局异常
- 前端：登录、layout 布局、系统管理（用户/角色/菜单）、仪表盘

**P1（后续迭代）**：
- 后端：search-search、search-file、搜索任务执行
- 前端：搜索管理页面、文件管理、日志管理

---

*设计文档编写完成。等待确认后进入实施计划阶段。*