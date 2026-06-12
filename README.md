# Raymond HRMS · 雷蒙德公司人力资源管理系统

面向中小型企业的 Web 人事管理平台，覆盖员工档案、考勤请假、薪酬核算、离职归档、统计报表与 RBAC 权限控制。

## 技术栈

| 层次 | 技术 |
|------|------|
| 后端 | Java 8、Spring Boot 2.0、Spring Security、Spring Data JPA |
| 前端 | Thymeleaf、Bootstrap 5 |
| 数据库 | MySQL 8.0（库名 `HRAS`，18 张业务表 + 3 视图 + 3 触发器 + 2 存储过程） |

## 环境要求

- JDK 8+
- Maven 3.6+
- MySQL 8.0+

## 快速启动

### 1. 初始化数据库

**PowerShell（推荐）：**

```powershell
mysql -u root -p -e "SOURCE C:/path/to/Raymond_HRMS/database/HR_v2.sql"
```

**cmd / Git Bash：**

```bash
mysql -u root -p < database/HR_v2.sql
```

脚本会创建数据库 `HRAS`、全部表结构、演示数据、视图、触发器与存储过程。

### 2. 配置连接

编辑 `src/main/resources/application.properties`（默认已指向本地 MySQL）：

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/HRAS?...
spring.datasource.username=root
spring.datasource.password=你的密码
```

### 3. 启动应用

```bash
mvn clean spring-boot:run
```

浏览器访问：<http://localhost:8080/login>

## 演示账号

登录时使用**员工编号**（非邮箱），默认密码均为 `123456`。

| 编号 | 姓名 | 系统角色 | 可见功能概要 |
|------|------|----------|--------------|
| 5 | 钱员工 | EMPLOYEE | 工作台、档案查看、考勤、请假、薪资查询 |
| 4 | 赵组长 | MANAGER | 上述 + 数据报表（**不能**审批请假/薪酬核算） |
| 3 | 王经理 | MANAGER + ADMIN | 经理功能 + 审批中心、薪酬核算、离职归档等（因含 ADMIN） |
| 2 | 李人事 | HR + ADMIN | 全部人事管理功能 |
| 1 | 张总经理 | ADMIN | 全部功能 |

> **说明**：员工级别（`emp_level`）决定薪酬职级；系统角色（`emp_role` → `sys_role`）决定菜单与操作权限。HR 可在「新建/编辑员工」页分配系统角色。

## 功能模块

| 模块 | 路径 | 权限 |
|------|------|------|
| 工作台 | `/` | 已登录用户 |
| 人事档案 | `/employees` | 已登录用户；新建/编辑需 HR/ADMIN |
| 考勤中心 | `/attendance` | 已登录用户 |
| 请假申请 | `/leave` | 已登录用户 |
| 审批中心 | `/leave/approve` | HR / ADMIN |
| 薪资查询 | `/salary` | 已登录用户 |
| 薪酬核算 | `/salary/manage` | HR / ADMIN |
| 离职归档 | `/resign` | HR / ADMIN |
| 数据报表 | `/reports/*` | MANAGER / HR / ADMIN |
| 权限配置 | `/system/roles` | HR / ADMIN |

## 项目结构

```
Raymond_HRMS/
├── database/
│   ├── HR_v2.sql              # 建库脚本（唯一数据源）
│   └── DATABASE_DESIGN.md     # 数据库设计说明与 E-R 图
├── src/main/java/com/raymond/hrms/
│   ├── config/                # Security、Thymeleaf 等配置
│   ├── controller/page/       # 页面控制器
│   ├── entity/                # JPA 实体
│   ├── repository/            # 数据访问层
│   └── service/               # 业务逻辑层
├── src/main/resources/
│   ├── application.properties
│   ├── static/                # CSS / JS
│   └── templates/             # Thymeleaf 模板
├── 实验报告.md                 # 课程实验报告
└── pom.xml
```

## 文档

- [数据库设计说明](database/DATABASE_DESIGN.md) — 表结构、约束、视图、触发器、E-R 图
- [实验报告](实验报告.md) — 按课程要求整理的完整实验文档

## 常见问题

**端口 8080 被占用**

```powershell
# Windows：查找并结束占用进程
Get-NetTCPConnection -LocalPort 8080 | Select OwningProcess
Stop-Process -Id <PID> -Force
```

**修改代码后页面未更新**

Thymeleaf 模板在开发模式下会热更新，但 Java 类需重启应用：`mvn clean spring-boot:run`。

## License

本项目为数据库课程实验作品，仅供学习交流使用。
