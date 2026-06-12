# HRAS 数据库设计说明

> 数据库名：**HRAS**（Human Resource Administration System）  
> 脚本文件：`HR_v2.sql`  
> 字符集：`utf8mb4` / `utf8mb4_unicode_ci`  
> 存储引擎：InnoDB（支持事务与外键）

---

## 1. 总体概述

本系统共 **18 张基本表**，分为 6 个主题域：

| 主题域 | 表 | 说明 |
|--------|-----|------|
| 字典支撑 | `dict_type`、`dict_info` | 考勤类型、请假类型、员工状态等枚举 |
| 组织与人员 | `emp_level`、`com_department`、`emp_info` | 职级薪酬、部门树、员工档案 |
| 能力发展 | `skill`、`emp_skill`、`training`、`emp_training` | 技能目录、培训项目及员工关联 |
| 考勤请假 | `log_attendance`、`leave_request` | 签到签离、外出/出差审批 |
| 薪酬 | `salary_record`、`bonus_record` | 月度工资单、奖金明细 |
| 人事变动 | `resign_record` | 离职归档 |
| 权限 RBAC | `sys_role`、`sys_permission`、`sys_role_permission`、`emp_role` | 角色-权限-员工三元模型 |

此外包含 **3 个视图**、**3 个触发器**、**2 个存储过程**。

---

## 2. E-R 图（概念模型）

### 2.1 文字描述

系统以 **员工（emp_info）** 为核心实体，与多数业务表形成 1:N 或 M:N 关系：

1. **组织**：每个员工属于一个部门（`com_department`），部门可自引用形成树（`parent_id`），并指定一名经理（`mgr_id` → 员工，延迟外键）。员工具有一个职级（`emp_level`），职级决定基本工资标准。
2. **能力**：员工与技能（`skill`）通过 `emp_skill` 多对多关联，记录熟练度与获得日期；员工与培训（`training`）通过 `emp_training` 多对多关联，记录考核结果与分数。
3. **考勤**：每名员工每天最多一条考勤记录（`log_attendance`，唯一约束 emp_id + attend_date），记录签到/签离时间与罚款。
4. **请假**：员工提交请假申请（`leave_request`），由审批人（另一名员工）处理，形成员工自关联。
5. **薪酬**：每月每员工一条工资单（`salary_record`），可有多条奖金明细（`bonus_record`），奖金由发放人（员工）记录。
6. **离职**：员工离职时写入 `resign_record`（每名员工至多一条），触发器自动更新员工状态为「离职」。
7. **权限**：角色（`sys_role`）与权限（`sys_permission`）多对多（`sys_role_permission`）；员工与角色多对多（`emp_role`）。
8. **字典**：字典类型（`dict_type`）可自引用；字典项（`dict_info`）从属于类型。

### 2.2 Mermaid E-R 图

```mermaid
erDiagram
    emp_level ||--o{ emp_info : "职级(1:N)"
    com_department ||--o{ emp_info : "所属部门(1:N)"
    com_department ||--o| emp_info : "部门经理(1:1)"
    com_department ||--o{ com_department : "上级部门(1:N)"

    emp_info ||--o{ emp_skill : "拥有技能"
    skill ||--o{ emp_skill : "被掌握"
    emp_info ||--o{ emp_training : "参加培训"
    training ||--o{ emp_training : "被参加"

    emp_info ||--o{ log_attendance : "考勤(1:N)"
    emp_info ||--o{ leave_request : "请假(1:N)"
    emp_info ||--o{ leave_request : "审批(1:N)"
    emp_info ||--o{ salary_record : "工资单(1:N)"
    salary_record ||--o{ bonus_record : "奖金(1:N)"
    emp_info ||--o{ bonus_record : "获奖金"
    emp_info ||--o{ bonus_record : "发放人"
    emp_info ||--o| resign_record : "离职(1:1)"
    emp_info ||--o{ resign_record : "经办人"

    sys_role ||--o{ sys_role_permission : "拥有权限"
    sys_permission ||--o{ sys_role_permission : "授予角色"
    emp_info ||--o{ emp_role : "担任角色"
    sys_role ||--o{ emp_role : "分配给"

    dict_type ||--o{ dict_info : "字典项(1:N)"
    dict_type ||--o{ dict_type : "父类型(1:N)"

    emp_info {
        int id PK
        char password
        varchar name
        char gender
        varchar email UK
        char phone_number UK
        int dep_id FK
        int level_id FK
        date hire_date
        varchar status
        date resign_date
    }

    com_department {
        int id PK
        varchar name UK
        int mgr_id FK
        int parent_id FK
    }

    emp_level {
        int id PK
        varchar level_name UK
        decimal base_salary
        int level_rank
    }

    sys_role {
        int id PK
        varchar role_code UK
        varchar role_name
    }
```

---

## 3. 表结构明细

### 3.1 字典表

#### `dict_type` — 字典类型

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | INT | PK, AUTO_INCREMENT | 类型编号 |
| name | VARCHAR(40) | NOT NULL, UNIQUE | 类型名称 |
| parent_id | INT | FK → dict_type(id), ON DELETE SET NULL | 父类型（可空） |

#### `dict_info` — 字典明细

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | INT | PK, AUTO_INCREMENT | 明细编号 |
| type_id | INT | NOT NULL, FK → dict_type(id) | 所属类型 |
| dict_code | VARCHAR(20) | NOT NULL, UNIQUE | 字典编码 |
| value | VARCHAR(50) | NOT NULL | 显示值 |

**种子数据**：考勤类型（正常/迟到/缺勤/外出/出差）、请假类型（外出/出差）、员工状态（在职/试用/离职）。

---

### 3.2 组织与人员

#### `emp_level` — 员工职级

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | INT | PK, AUTO_INCREMENT | 级别编号 |
| level_name | VARCHAR(20) | NOT NULL, UNIQUE | 级别名称 |
| base_salary | DECIMAL(10,2) | NOT NULL | 基本工资 |
| level_rank | INT | NOT NULL | 排序等级 |

**种子数据**：试用员工(4000) → 普通员工(6000) → 组长(8000) → 部门经理(12000) → 总经理(20000)。

#### `com_department` — 部门

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | INT | PK, AUTO_INCREMENT | 部门编号 |
| name | VARCHAR(40) | NOT NULL, UNIQUE | 部门名称 |
| mgr_id | INT | FK → emp_info(id), ON DELETE SET NULL | 部门经理 |
| parent_id | INT | FK → com_department(id), ON DELETE SET NULL | 上级部门 |
| addr | VARCHAR(50) | | 办公地址 |
| info | VARCHAR(100) | DEFAULT '无' | 备注 |

> `mgr_id` 外键在 `emp_info` 建表后通过 `ALTER TABLE` 添加，避免循环依赖。

#### `emp_info` — 员工档案

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | INT | PK, AUTO_INCREMENT | 员工编号（登录账号） |
| password | CHAR(32) | NOT NULL | MD5 密码 |
| name | VARCHAR(20) | NOT NULL | 姓名 |
| gender | CHAR(1) | NOT NULL, DEFAULT 'M' | 性别 M/F |
| email | VARCHAR(30) | NOT NULL, UNIQUE | 邮箱 |
| phone_number | CHAR(11) | NOT NULL, UNIQUE | 手机号 |
| dep_id | INT | FK → com_department(id), ON DELETE SET NULL | 所属部门 |
| level_id | INT | NOT NULL, FK → emp_level(id) | 员工级别 |
| hire_date | DATE | NOT NULL | 入职日期 |
| status | VARCHAR(10) | NOT NULL, DEFAULT '在职' | 在职/试用/离职 |
| resign_date | DATE | | 离职日期 |
| time_register | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 注册时间 |

---

### 3.3 技能与培训

#### `skill` — 技能目录

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | INT | PK, AUTO_INCREMENT | 技能编号 |
| skill_name | VARCHAR(50) | NOT NULL, UNIQUE | 技能名称 |
| category | VARCHAR(30) | | 分类 |
| description | VARCHAR(200) | | 描述 |

#### `emp_skill` — 员工技能（M:N 关联表）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| emp_id | INT | PK(联合), FK → emp_info(id) | 员工 |
| skill_id | INT | PK(联合), FK → skill(id) | 技能 |
| proficiency | VARCHAR(20) | NOT NULL, DEFAULT '一般' | 熟练度 |
| obtain_date | DATE | NOT NULL | 获得日期 |

#### `training` — 培训项目

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | INT | PK, AUTO_INCREMENT | 培训编号 |
| training_name | VARCHAR(80) | NOT NULL | 培训名称 |
| provider | VARCHAR(50) | | 主办方 |
| start_date | DATE | | 开始日期 |
| end_date | DATE | | 结束日期 |
| description | VARCHAR(200) | | 描述 |

#### `emp_training` — 员工培训记录（M:N 关联表）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| emp_id | INT | PK(联合), FK → emp_info(id) | 员工 |
| training_id | INT | PK(联合), FK → training(id) | 培训 |
| result | VARCHAR(20) | NOT NULL, DEFAULT '合格' | 考核结果 |
| score | DECIMAL(5,1) | | 分数 |

---

### 3.4 考勤与请假

#### `log_attendance` — 考勤流水

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | INT | PK, AUTO_INCREMENT | 记录编号 |
| emp_id | INT | NOT NULL, FK → emp_info(id) | 员工 |
| attend_date | DATE | NOT NULL | 考勤日期 |
| sign_in_time | DATETIME | | 签到时间 |
| sign_out_time | DATETIME | | 签离时间 |
| attend_type | VARCHAR(20) | NOT NULL, DEFAULT '正常' | 考勤类型 |
| penalty_amount | DECIMAL(10,2) | NOT NULL, DEFAULT 0 | 罚款金额 |
| remark | VARCHAR(100) | | 备注 |

**唯一约束**：`uk_emp_date (emp_id, attend_date)` — 每人每天一条记录。

#### `leave_request` — 请假/外出/出差申请

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | INT | PK, AUTO_INCREMENT | 申请编号 |
| emp_id | INT | NOT NULL, FK → emp_info(id) | 申请人 |
| leave_type | VARCHAR(20) | NOT NULL | 请假类型 |
| start_time | DATETIME | NOT NULL | 开始时间 |
| end_time | DATETIME | NOT NULL | 结束时间 |
| reason | VARCHAR(200) | NOT NULL | 事由 |
| approver_id | INT | FK → emp_info(id), ON DELETE SET NULL | 审批人 |
| status | VARCHAR(20) | NOT NULL, DEFAULT '待审批' | 待审批/已通过/已驳回 |
| approve_time | DATETIME | | 审批时间 |

---

### 3.5 薪酬

#### `salary_record` — 月度工资单

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | INT | PK, AUTO_INCREMENT | 工资单编号 |
| emp_id | INT | NOT NULL, FK → emp_info(id) | 员工 |
| salary_month | CHAR(7) | NOT NULL | 月份 yyyy-MM |
| base_salary | DECIMAL(10,2) | NOT NULL | 基本工资 |
| bonus_total | DECIMAL(10,2) | NOT NULL, DEFAULT 0 | 奖金合计 |
| penalty_total | DECIMAL(10,2) | NOT NULL, DEFAULT 0 | 扣款合计 |
| actual_pay | DECIMAL(10,2) | NOT NULL | 实发 = 基本 + 奖金 - 扣款 |
| status | VARCHAR(20) | NOT NULL, DEFAULT '草稿' | 草稿/已发放 |

**唯一约束**：`uk_emp_month (emp_id, salary_month)`。

#### `bonus_record` — 奖金明细

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | INT | PK, AUTO_INCREMENT | 奖金编号 |
| salary_id | INT | NOT NULL, FK → salary_record(id) | 所属工资单 |
| emp_id | INT | NOT NULL, FK → emp_info(id) | 获奖员工 |
| amount | DECIMAL(10,2) | NOT NULL | 金额 |
| performance_desc | VARCHAR(200) | | 业绩说明 |
| grantor_id | INT | NOT NULL, FK → emp_info(id) | 发放人 |
| grant_time | TIMESTAMP | NOT NULL, DEFAULT CURRENT_TIMESTAMP | 发放时间 |

---

### 3.6 离职

#### `resign_record` — 离职归档

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | INT | PK, AUTO_INCREMENT | 记录编号 |
| emp_id | INT | NOT NULL, UNIQUE, FK → emp_info(id) | 离职员工 |
| resign_date | DATE | NOT NULL | 离职日期 |
| resign_reason | VARCHAR(200) | NOT NULL | 离职原因 |
| handler_id | INT | NOT NULL, FK → emp_info(id) | 经办 HR |
| archive_note | VARCHAR(200) | DEFAULT '无' | 归档备注 |

---

### 3.7 RBAC 权限

#### `sys_role` — 系统角色

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | INT | PK, AUTO_INCREMENT | 角色编号 |
| role_code | VARCHAR(30) | NOT NULL, UNIQUE | EMPLOYEE / MANAGER / HR / ADMIN |
| role_name | VARCHAR(50) | NOT NULL | 角色名称 |

#### `sys_permission` — 系统权限

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| id | INT | PK, AUTO_INCREMENT | 权限编号 |
| perm_code | VARCHAR(50) | NOT NULL, UNIQUE | 如 emp:view |
| perm_name | VARCHAR(50) | NOT NULL | 权限名称 |

#### `sys_role_permission` — 角色-权限（M:N）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| role_id | INT | PK(联合), FK → sys_role(id) | 角色 |
| permission_id | INT | PK(联合), FK → sys_permission(id) | 权限 |

**种子分配**：

| 角色 | 权限 |
|------|------|
| EMPLOYEE | emp:view |
| MANAGER | emp:view, report:view |
| HR | emp:view, emp:edit, att:manage, leave:approve, salary:manage, report:view, sys:manage |
| ADMIN | 全部 7 项权限 |

#### `emp_role` — 员工-角色（M:N）

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| emp_id | INT | PK(联合), FK → emp_info(id) | 员工 |
| role_id | INT | PK(联合), FK → sys_role(id) | 角色 |

**演示账号角色分配**（与 `SecurityConfig` URL 权限一致）：

| 员工编号 | 姓名 | 系统角色 | 说明 |
|----------|------|----------|------|
| 1 | 张总经理 | ADMIN | 全部功能 |
| 2 | 李人事 | HR, ADMIN | 人事管理 + 审批/薪酬/离职/权限配置 |
| 3 | 王经理 | MANAGER, ADMIN | 经理报表 + 管理员权限（可进审批中心，因含 ADMIN） |
| 4 | 赵组长 | MANAGER | 仅报表，不能审批请假 |
| 5 | 钱员工 | EMPLOYEE | 基础自助功能 |
| 6 | 孙试用 | EMPLOYEE | 试用状态员工 |

> 纯 MANAGER（如赵组长）仅有 `emp:view`、`report:view`；请假审批 URL 要求 HR 或 ADMIN 角色。

---

## 4. 外键关系汇总

| 子表 | 外键字段 | 父表 | 删除策略 |
|------|----------|------|----------|
| dict_type | parent_id | dict_type | SET NULL |
| dict_info | type_id | dict_type | — |
| com_department | parent_id | com_department | SET NULL |
| com_department | mgr_id | emp_info | SET NULL |
| emp_info | dep_id | com_department | SET NULL |
| emp_info | level_id | emp_level | — |
| emp_skill | emp_id, skill_id | emp_info, skill | — |
| emp_training | emp_id, training_id | emp_info, training | — |
| log_attendance | emp_id | emp_info | — |
| leave_request | emp_id, approver_id | emp_info | approver SET NULL |
| salary_record | emp_id | emp_info | — |
| bonus_record | salary_id, emp_id, grantor_id | salary_record, emp_info | — |
| resign_record | emp_id, handler_id | emp_info | — |
| sys_role_permission | role_id, permission_id | sys_role, sys_permission | — |
| emp_role | emp_id, role_id | emp_info, sys_role | — |

所有外键均设置 `ON UPDATE CASCADE`。

---

## 5. 视图

| 视图名 | 用途 |
|--------|------|
| `view_emp_profile` | 员工档案汇总（部门、级别、工资、技能/培训计数） |
| `view_attendance_monthly` | 按月统计迟到/缺勤次数与罚款合计 |
| `view_salary_detail` | 工资单明细（含员工姓名、级别） |

---

## 6. 触发器

| 触发器 | 时机 | 功能 |
|--------|------|------|
| `trg_attendance_penalty_ins` | BEFORE INSERT on log_attendance | 签到晚于 09:00 自动判定迟到（罚 50 元）或缺勤（≥2 小时罚 200 元） |
| `trg_attendance_penalty_upd` | BEFORE UPDATE on log_attendance | 同上，适用于更新签到时间 |
| `trg_resign_update_status` | AFTER INSERT on resign_record | 自动将员工 status 置为「离职」并写入 resign_date |

---

## 7. 存储过程

| 过程名 | 参数 | 功能 |
|--------|------|------|
| `sp_generate_monthly_salary` | p_month CHAR(7) | 为在职/试用员工批量生成指定月份工资单，汇总考勤扣款 |
| `sp_dept_statistics` | 无 | 按部门统计在职人数与平均基本工资 |

---

## 8. 索引与唯一约束

除主键外，系统通过以下约束保证数据完整性：

| 表 | 索引/约束 | 作用 |
|----|-----------|------|
| dict_type.name | UNIQUE | 字典类型名不重复 |
| dict_info.dict_code | UNIQUE | 字典编码全局唯一 |
| emp_level.level_name | UNIQUE | 职级名不重复 |
| com_department.name | UNIQUE | 部门名不重复 |
| emp_info.email, phone_number | UNIQUE | 联系方式唯一 |
| log_attendance | UNIQUE(emp_id, attend_date) | 防重复签到 |
| salary_record | UNIQUE(emp_id, salary_month) | 每人每月一张工资单 |
| resign_record | UNIQUE(emp_id) | 每名员工至多一条离职记录 |
| sys_role.role_code | UNIQUE | 角色编码唯一 |
| sys_permission.perm_code | UNIQUE | 权限编码唯一 |

---

## 9. 实体关系基数一览

| 关系 | 基数 | 实现方式 |
|------|------|----------|
| 部门 — 员工 | 1:N | emp_info.dep_id |
| 职级 — 员工 | 1:N | emp_info.level_id |
| 员工 — 技能 | M:N | emp_skill |
| 员工 — 培训 | M:N | emp_training |
| 员工 — 考勤 | 1:N | log_attendance |
| 员工 — 请假 | 1:N | leave_request |
| 员工 — 工资单 | 1:N | salary_record |
| 工资单 — 奖金 | 1:N | bonus_record |
| 员工 — 离职 | 1:1 | resign_record（emp_id UNIQUE） |
| 员工 — 角色 | M:N | emp_role |
| 角色 — 权限 | M:N | sys_role_permission |
| 部门 — 子部门 | 1:N | com_department.parent_id |
| 部门 — 经理 | N:1 | com_department.mgr_id |

---

## 10. 与应用程序的映射

Spring Data JPA 实体类位于 `com.raymond.hrms.entity`，与上表一一对应。应用层通过 `emp_role` → `sys_role` 加载 Spring Security 角色，控制菜单与 URL 访问；员工级别（`emp_level`）仅用于薪酬计算，不直接决定功能权限。

初始化与迁移请始终使用 `database/HR_v2.sql`，应用配置 `spring.jpa.hibernate.ddl-auto=none`，不由 Hibernate 自动建表。
