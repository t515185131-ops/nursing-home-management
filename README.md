# 养老院管理系统（Nursing Home Management System）

一个基于 Spring Boot 的养老院基础档案管理系统，提供用户管理、角色管理、护工管理、老人管理四个模块的 RESTful API。

> 说明：当前版本实现的是**基础数据与账号档案的管理接口**，尚未接入登录鉴权。用户和角色模块用于维护账号及角色数据，不包含登录会话、菜单权限控制等功能。

## 1. 技术栈

| 技术 | 版本 / 说明 |
|---|---|
| Spring Boot | 3.2.5 |
| Java | 17 |
| Spring MVC | REST 接口、参数校验（Validation） |
| Spring Data JPA + Hibernate | 持久层，实体映射与动态分页查询 |
| H2 | 默认内存数据库，开箱即用 |
| MySQL | 通过 `mysql` profile 切换 |
| Spring Security Crypto | BCrypt 密码加密 |
| Lombok | 简化实体类 Getter/Setter |
| Maven | 构建工具 |

## 2. 功能模块

### 2.1 用户管理 `/api/users`
- 用户账号、姓名、手机号、邮箱、关联角色、启用状态的增删改查
- 用户名唯一性校验；新增用户时密码必须使用 BCrypt 加密存储
- 修改用户时密码留空则保持原密码，也可以通过专用接口重置密码
- 列表支持按用户名、姓名、手机号模糊搜索，按角色、状态筛选
- 返回结果中附带动角色名称 `roleName`，密码字段不会输出

### 2.2 角色管理 `/api/roles`
- 角色名称、角色编码、描述、状态的增删改查
- 角色编码唯一性校验
- 角色下仍有关联用户时禁止删除
- 提供启用角色列表接口，便于前端下拉选择
- 列表支持按角色名称、编码模糊搜索，按状态筛选

### 2.3 护工管理 `/api/caregivers`
- 护工姓名、手机号、身份证号、性别、年龄、护理等级、擅长领域、在岗状态、入职日期的增删改查
- 列表支持按姓名、手机号模糊搜索，按护理等级、在岗状态筛选
- 返回结果中附带当前负责老人数量 `elderCount`
- 护工仍负责老人时禁止删除
- 提供在岗护工列表接口

### 2.4 老人管理 `/api/elders`
- 老人姓名、性别、年龄、联系方式、身份证号、住址、责任护工、健康状况、房间号、入住日期、在院状态的增删改查
- 新增/修改时校验责任护工是否存在
- 列表支持按姓名、手机号、房间号模糊搜索，按责任护工、健康状况、在院状态筛选
- 返回结果中附带责任护工姓名 `caregiverName`
- 提供按护工查询其负责老人的接口

状态约定：`status = 1` 表示启用 / 在岗 / 在院，`status = 0` 表示禁用 / 离岗 / 出院；性别 `gender = 0` 表示女，`gender = 1` 表示男。

## 3. 项目结构

```text
src/main/java/com/oldman
├── NursingHomeApplication.java          # 启动类
├── common/                              # 通用层
│   ├── BaseEntity.java                  # 创建时间、更新时间公共字段
│   ├── Result.java                      # 统一响应封装
│   ├── BusinessException.java           # 业务异常
│   └── GlobalExceptionHandler.java      # 全局异常处理
├── config/
│   └── PasswordConfig.java              # BCrypt 密码编码器
└── module/                              # 业务模块
    ├── role/                            # 角色管理
    ├── user/                            # 用户管理
    ├── caregiver/                       # 护工管理
    └── elder/                           # 老人管理
        ├── entity/                      # JPA 实体
        ├── repository/                  # 数据访问
        ├── service/                     # 业务接口
        ├── service/impl/                # 业务实现
        └── controller/                  # REST 接口

src/main/resources
├── application.yml                      # 默认配置（H2）
├── application-mysql.yml                # MySQL 配置
└── data.sql                             # 建库后自动写入的初始数据
```

每个模块都按 `entity → repository → service → controller` 分层；动态条件查询使用 JPA `Specification`，分页使用 Spring Data `Pageable`。

## 4. 环境要求

- JDK 17 及以上
- Maven 3.8 及以上
- 使用 MySQL 时需要 MySQL 8.x（默认 H2 模式不需要安装数据库）

## 5. 快速开始

### 5.1 默认模式（H2 内存库）

```bash
cd /Users/Admin/Desktop/oldman
mvn spring-boot:run
```

服务启动后访问 `http://localhost:8080`。H2 控制台地址为 `http://localhost:8080/h2-console`，JDBC URL 为 `jdbc:h2:mem:nursinghome`，用户名 `sa`，密码为空。

也可以先打包再运行：

```bash
mvn -DskipTests package
java -jar target/nursing-home-management-1.0.0.jar
```

### 5.2 切换到 MySQL

先修改 `src/main/resources/application-mysql.yml` 中的数据库连接地址、用户名和密码：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/nursing_home?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&createDatabaseIfNotExist=true
    username: root
    password: root
```

然后以 `mysql` profile 启动：

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
```

或运行打包文件：

```bash
java -jar target/nursing-home-management-1.0.0.jar --spring.profiles.active=mysql
```

表结构由 Hibernate 根据实体自动创建（`ddl-auto: update`），初始数据由 `data.sql` 自动写入。

### 5.3 修改端口

默认端口为 8080，如需修改：

```bash
java -jar target/nursing-home-management-1.0.0.jar --server.port=8081
```

## 6. 接口说明

### 6.1 统一响应格式

成功响应：

```json
{
  "code": 0,
  "message": "success",
  "data": {}
}
```

失败响应：

```json
{
  "code": 409,
  "message": "角色编码已存在：ADMIN",
  "data": null
}
```

常见错误码：`400` 参数校验失败或业务参数错误，`404` 记录不存在，`409` 数据冲突（重复编码、仍有关联数据），`500` 系统异常。

分页接口返回的 `data` 为 Spring Data 的 `Page` 对象，其中 `content` 是数据列表，`totalElements` 是总记录数，`number` 是当前页码（从 0 开始），`size` 是每页条数。

分页参数：`page`（页码，从 0 开始）、`size`（每页条数，默认 10）、`sort`（排序，如 `sort=id,desc`，默认按 `id` 降序）。

### 6.2 接口清单

| 模块 | 方法 | 路径 | 说明 |
|---|---|---|---|
| 角色 | GET | `/api/roles` | 分页查询，参数：`keyword`、`status` |
| 角色 | GET | `/api/roles/enabled` | 启用角色列表 |
| 角色 | GET | `/api/roles/{id}` | 根据 ID 查询 |
| 角色 | POST | `/api/roles` | 新增角色 |
| 角色 | PUT | `/api/roles/{id}` | 修改角色 |
| 角色 | DELETE | `/api/roles/{id}` | 删除角色 |
| 用户 | GET | `/api/users` | 分页查询，参数：`keyword`、`roleId`、`status` |
| 用户 | GET | `/api/users/all` | 全部用户列表 |
| 用户 | GET | `/api/users/{id}` | 根据 ID 查询 |
| 用户 | POST | `/api/users` | 新增用户 |
| 用户 | PUT | `/api/users/{id}` | 修改用户 |
| 用户 | DELETE | `/api/users/{id}` | 删除用户 |
| 用户 | PUT | `/api/users/{id}/password` | 重置密码，请求体：`{"newPassword":"123456"}` |
| 护工 | GET | `/api/caregivers` | 分页查询，参数：`keyword`、`level`、`status` |
| 护工 | GET | `/api/caregivers/on-duty` | 在岗护工列表 |
| 护工 | GET | `/api/caregivers/{id}` | 根据 ID 查询 |
| 护工 | POST | `/api/caregivers` | 新增护工 |
| 护工 | PUT | `/api/caregivers/{id}` | 修改护工 |
| 护工 | DELETE | `/api/caregivers/{id}` | 删除护工 |
| 老人 | GET | `/api/elders` | 分页查询，参数：`keyword`、`caregiverId`、`healthStatus`、`status` |
| 老人 | GET | `/api/elders/caregiver/{caregiverId}` | 查询某护工负责的老人 |
| 老人 | GET | `/api/elders/{id}` | 根据 ID 查询 |
| 老人 | POST | `/api/elders` | 新增老人档案 |
| 老人 | PUT | `/api/elders/{id}` | 修改老人档案 |
| 老人 | DELETE | `/api/elders/{id}` | 删除老人档案 |

### 6.3 请求示例

新增用户：

```bash
curl -X POST http://localhost:8080/api/users \
  -H 'Content-Type: application/json' \
  -d '{"username":"nurse01","password":"123456","realName":"张护士","phone":"13600000001","roleId":3,"status":1}'
```

新增老人档案：

```bash
curl -X POST http://localhost:8080/api/elders \
  -H 'Content-Type: application/json' \
  -d '{"name":"张桂兰","gender":0,"age":78,"caregiverId":1,"healthStatus":"需关注","roomNo":"A-101","checkInDate":"2026-12-05","status":1}'
```

分页查询在院老人：

```bash
curl 'http://localhost:8080/api/elders?status=1&page=0&size=10'
```

## 7. 初始数据

`data.sql` 使用 `WHERE NOT EXISTS` 判断，重复启动不会造成重复插入。首次启动会写入：

- 角色：系统管理员（`ADMIN`）、护理主管（`NURSE_MANAGER`）、护工（`CAREGIVER`）
- 用户：管理员账号 `admin`，初始密码 `123456`（已 BCrypt 加密存储）
- 护工：李秀英（高级）、王建国（中级）
- 老人：张桂兰（责任护工李秀英）、刘德福（责任护工王建国）

生产环境使用前请务必修改默认管理员密码和数据库连接配置。

## 8. 已实现的业务校验

- 角色编码、用户用户名唯一；重复提交返回 `409`
- 删除角色前检查是否仍有用户关联；删除护工前检查是否仍有老人关联
- 用户关联的角色、老人关联的责任护工必须存在
- 必填字段、字符串长度、年龄范围通过 Bean Validation 校验，错误信息返回中文提示
- 用户密码使用 BCrypt 加密，接口响应不输出密码字段
