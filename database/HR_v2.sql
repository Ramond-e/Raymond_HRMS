-- HRMS v2.0 Database Schema (18 tables)
-- Execute (PowerShell):
--   mysql -u root -p -e "SOURCE C:/path/to/Raymond_HRMS/database/HR_v2.sql"
-- Execute (cmd / bash):
--   mysql -u root -p < database/HR_v2.sql

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP DATABASE IF EXISTS HRAS;
CREATE DATABASE HRAS DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE HRAS;

-- ========== Dictionary ==========
CREATE TABLE dict_type (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(40) NOT NULL UNIQUE,
    parent_id   INT NULL,
    CONSTRAINT fk_dict_type_parent FOREIGN KEY (parent_id) REFERENCES dict_type(id) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE dict_info (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    type_id     INT NOT NULL,
    dict_code   VARCHAR(20) NOT NULL UNIQUE,
    value       VARCHAR(50) NOT NULL,
    CONSTRAINT fk_dict_info_type FOREIGN KEY (type_id) REFERENCES dict_type(id) ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ========== Organization & Employee ==========
CREATE TABLE emp_level (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    level_name  VARCHAR(20) NOT NULL UNIQUE,
    base_salary DECIMAL(10,2) NOT NULL,
    level_rank  INT NOT NULL
) ENGINE=InnoDB;

CREATE TABLE com_department (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(40) NOT NULL UNIQUE,
    mgr_id      INT NULL,
    parent_id   INT NULL,
    addr        VARCHAR(50),
    info        VARCHAR(100) DEFAULT '无',
    CONSTRAINT fk_dep_parent FOREIGN KEY (parent_id) REFERENCES com_department(id) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE emp_info (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    password        CHAR(32) NOT NULL,
    name            VARCHAR(20) NOT NULL,
    gender          CHAR(1) NOT NULL DEFAULT 'M',
    email           VARCHAR(30) NOT NULL UNIQUE,
    phone_number    CHAR(11) NOT NULL UNIQUE,
    dep_id          INT NULL,
    level_id        INT NOT NULL,
    hire_date       DATE NOT NULL,
    status          VARCHAR(10) NOT NULL DEFAULT '在职',
    resign_date     DATE NULL,
    time_register   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_emp_dep FOREIGN KEY (dep_id) REFERENCES com_department(id) ON UPDATE CASCADE ON DELETE SET NULL,
    CONSTRAINT fk_emp_level FOREIGN KEY (level_id) REFERENCES emp_level(id) ON UPDATE CASCADE
) ENGINE=InnoDB;

ALTER TABLE com_department ADD CONSTRAINT fk_dep_mgr FOREIGN KEY (mgr_id) REFERENCES emp_info(id) ON UPDATE CASCADE ON DELETE SET NULL;

-- ========== Skills & Training ==========
CREATE TABLE skill (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    skill_name  VARCHAR(50) NOT NULL UNIQUE,
    category    VARCHAR(30),
    description VARCHAR(200)
) ENGINE=InnoDB;

CREATE TABLE emp_skill (
    emp_id          INT NOT NULL,
    skill_id        INT NOT NULL,
    proficiency     VARCHAR(20) NOT NULL DEFAULT '一般',
    obtain_date     DATE NOT NULL,
    PRIMARY KEY (emp_id, skill_id),
    CONSTRAINT fk_es_emp FOREIGN KEY (emp_id) REFERENCES emp_info(id) ON UPDATE CASCADE,
    CONSTRAINT fk_es_skill FOREIGN KEY (skill_id) REFERENCES skill(id) ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE training (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    training_name   VARCHAR(80) NOT NULL,
    provider        VARCHAR(50),
    start_date      DATE,
    end_date        DATE,
    description     VARCHAR(200)
) ENGINE=InnoDB;

CREATE TABLE emp_training (
    emp_id          INT NOT NULL,
    training_id     INT NOT NULL,
    result          VARCHAR(20) NOT NULL DEFAULT '合格',
    score           DECIMAL(5,1) NULL,
    PRIMARY KEY (emp_id, training_id),
    CONSTRAINT fk_et_emp FOREIGN KEY (emp_id) REFERENCES emp_info(id) ON UPDATE CASCADE,
    CONSTRAINT fk_et_training FOREIGN KEY (training_id) REFERENCES training(id) ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ========== Attendance & Leave ==========
CREATE TABLE log_attendance (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    emp_id          INT NOT NULL,
    attend_date     DATE NOT NULL,
    sign_in_time    DATETIME NULL,
    sign_out_time   DATETIME NULL,
    attend_type     VARCHAR(20) NOT NULL DEFAULT '正常',
    penalty_amount  DECIMAL(10,2) NOT NULL DEFAULT 0,
    remark          VARCHAR(100),
    UNIQUE KEY uk_emp_date (emp_id, attend_date),
    CONSTRAINT fk_att_emp FOREIGN KEY (emp_id) REFERENCES emp_info(id) ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE leave_request (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    emp_id          INT NOT NULL,
    leave_type      VARCHAR(20) NOT NULL,
    start_time      DATETIME NOT NULL,
    end_time        DATETIME NOT NULL,
    reason          VARCHAR(200) NOT NULL,
    approver_id     INT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT '待审批',
    approve_time    DATETIME NULL,
    CONSTRAINT fk_leave_emp FOREIGN KEY (emp_id) REFERENCES emp_info(id) ON UPDATE CASCADE,
    CONSTRAINT fk_leave_approver FOREIGN KEY (approver_id) REFERENCES emp_info(id) ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- ========== Salary ==========
CREATE TABLE salary_record (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    emp_id          INT NOT NULL,
    salary_month    CHAR(7) NOT NULL,
    base_salary     DECIMAL(10,2) NOT NULL,
    bonus_total     DECIMAL(10,2) NOT NULL DEFAULT 0,
    penalty_total   DECIMAL(10,2) NOT NULL DEFAULT 0,
    actual_pay      DECIMAL(10,2) NOT NULL,
    status          VARCHAR(20) NOT NULL DEFAULT '草稿',
    UNIQUE KEY uk_emp_month (emp_id, salary_month),
    CONSTRAINT fk_salary_emp FOREIGN KEY (emp_id) REFERENCES emp_info(id) ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE bonus_record (
    id                  INT AUTO_INCREMENT PRIMARY KEY,
    salary_id           INT NOT NULL,
    emp_id              INT NOT NULL,
    amount              DECIMAL(10,2) NOT NULL,
    performance_desc    VARCHAR(200),
    grantor_id          INT NOT NULL,
    grant_time          TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_bonus_salary FOREIGN KEY (salary_id) REFERENCES salary_record(id) ON UPDATE CASCADE,
    CONSTRAINT fk_bonus_emp FOREIGN KEY (emp_id) REFERENCES emp_info(id) ON UPDATE CASCADE,
    CONSTRAINT fk_bonus_grantor FOREIGN KEY (grantor_id) REFERENCES emp_info(id) ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ========== Resignation ==========
CREATE TABLE resign_record (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    emp_id          INT NOT NULL,
    resign_date     DATE NOT NULL,
    resign_reason   VARCHAR(200) NOT NULL,
    handler_id      INT NOT NULL,
    archive_note    VARCHAR(200) DEFAULT '无',
    UNIQUE KEY uk_resign_emp (emp_id),
    CONSTRAINT fk_resign_emp FOREIGN KEY (emp_id) REFERENCES emp_info(id) ON UPDATE CASCADE,
    CONSTRAINT fk_resign_handler FOREIGN KEY (handler_id) REFERENCES emp_info(id) ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ========== RBAC ==========
CREATE TABLE sys_role (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    role_code   VARCHAR(30) NOT NULL UNIQUE,
    role_name   VARCHAR(50) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE sys_permission (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    perm_code       VARCHAR(50) NOT NULL UNIQUE,
    perm_name       VARCHAR(50) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE sys_role_permission (
    role_id         INT NOT NULL,
    permission_id   INT NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    CONSTRAINT fk_rp_role FOREIGN KEY (role_id) REFERENCES sys_role(id) ON UPDATE CASCADE,
    CONSTRAINT fk_rp_perm FOREIGN KEY (permission_id) REFERENCES sys_permission(id) ON UPDATE CASCADE
) ENGINE=InnoDB;

CREATE TABLE emp_role (
    emp_id      INT NOT NULL,
    role_id     INT NOT NULL,
    PRIMARY KEY (emp_id, role_id),
    CONSTRAINT fk_er_emp FOREIGN KEY (emp_id) REFERENCES emp_info(id) ON UPDATE CASCADE,
    CONSTRAINT fk_er_role FOREIGN KEY (role_id) REFERENCES sys_role(id) ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ========== Seed: levels ==========
INSERT INTO emp_level (level_name, base_salary, level_rank) VALUES
('试用员工', 4000.00, 1),
('普通员工', 6000.00, 2),
('组长', 8000.00, 3),
('部门经理', 12000.00, 4),
('总经理', 20000.00, 5);

-- ========== Seed: dictionary ==========
INSERT INTO dict_type (id, name) VALUES (1, '考勤类型'), (2, '请假类型'), (3, '员工状态');
INSERT INTO dict_info (type_id, dict_code, value) VALUES
(1, 'ATT_NORMAL', '正常'), (1, 'ATT_LATE', '迟到'), (1, 'ATT_ABSENT', '缺勤'), (1, 'ATT_OUT', '外出'), (1, 'ATT_TRIP', '出差'),
(2, 'LEAVE_OUT', '外出'), (2, 'LEAVE_TRIP', '出差'),
(3, 'EMP_ACTIVE', '在职'), (3, 'EMP_TRIAL', '试用'), (3, 'EMP_RESIGNED', '离职');

-- ========== Seed: departments (mgr updated later) ==========
INSERT INTO com_department (id, name, addr, info) VALUES
(1, '技术研发部', 'A座3层', '研发'),
(2, '人力资源部', 'B座2层', 'HR'),
(3, '总经理办公室', 'C座顶层', '管理层');

-- ========== Seed: employees (password = MD5('123456')) ==========
INSERT INTO emp_info (id, password, name, gender, email, phone_number, dep_id, level_id, hire_date, status) VALUES
(1, 'e10adc3949ba59abbe56e057f20f883e', '张总经理', 'M', 'ceo@hrms.com', '13800000001', 3, 5, '2018-01-01', '在职'),
(2, 'e10adc3949ba59abbe56e057f20f883e', '李人事', 'F', 'hr@hrms.com', '13800000002', 2, 4, '2019-03-15', '在职'),
(3, 'e10adc3949ba59abbe56e057f20f883e', '王经理', 'M', 'mgr@hrms.com', '13800000003', 1, 4, '2019-06-01', '在职'),
(4, 'e10adc3949ba59abbe56e057f20f883e', '赵组长', 'M', 'lead@hrms.com', '13800000004', 1, 3, '2020-01-10', '在职'),
(5, 'e10adc3949ba59abbe56e057f20f883e', '钱员工', 'F', 'emp@hrms.com', '13800000005', 1, 2, '2021-07-20', '在职'),
(6, 'e10adc3949ba59abbe56e057f20f883e', '孙试用', 'M', 'trial@hrms.com', '13800000006', 1, 1, '2026-05-01', '试用');

UPDATE com_department SET mgr_id = 3 WHERE id = 1;
UPDATE com_department SET mgr_id = 2 WHERE id = 2;
UPDATE com_department SET mgr_id = 1 WHERE id = 3;

-- ========== Seed: skills & training ==========
INSERT INTO skill (skill_name, category, description) VALUES
('Java开发', '技术', 'Java后端开发'), ('MySQL', '技术', '数据库管理'), ('项目管理', '管理', '团队项目管理');
INSERT INTO emp_skill (emp_id, skill_id, proficiency, obtain_date) VALUES
(4, 1, '熟练', '2020-06-01'), (4, 2, '一般', '2021-01-01'), (5, 1, '一般', '2022-03-01');
INSERT INTO training (training_name, provider, start_date, end_date, description) VALUES
('新员工入职培训', '人力资源部', '2026-05-05', '2026-05-07', '公司制度与流程'),
('Spring Boot进阶', '技术研发部', '2026-04-01', '2026-04-05', '后端框架培训');
INSERT INTO emp_training (emp_id, training_id, result, score) VALUES
(5, 1, '合格', 90.0), (6, 1, '合格', 85.0), (5, 2, '合格', 88.5);

-- ========== Seed: RBAC ==========
INSERT INTO sys_role (role_code, role_name) VALUES
('EMPLOYEE', '普通员工'), ('MANAGER', '部门经理'), ('HR', '人事专员'), ('ADMIN', '系统管理员');
INSERT INTO sys_permission (perm_code, perm_name) VALUES
('emp:view', '查看员工'), ('emp:edit', '编辑员工'), ('att:manage', '考勤管理'),
('leave:approve', '请假审批'), ('salary:manage', '薪酬管理'), ('report:view', '报表查看'), ('sys:manage', '系统管理');
INSERT INTO sys_role_permission VALUES
(1, 1),
(2, 1), (2, 6),
(3, 1), (3, 2), (3, 3), (3, 4), (3, 5), (3, 6), (3, 7),
(4, 1), (4, 2), (4, 3), (4, 4), (4, 5), (4, 6), (4, 7);
INSERT INTO emp_role VALUES
(1, 4), (2, 3), (2, 4), (3, 2), (3, 4), (4, 2), (5, 1), (6, 1);

-- ========== Views ==========
CREATE OR REPLACE VIEW view_emp_profile AS
SELECT e.id AS emp_id, e.name AS emp_name, e.gender, e.email, e.phone_number,
       d.name AS dep_name, l.level_name, l.base_salary, e.hire_date, e.status,
       (SELECT COUNT(*) FROM emp_skill es WHERE es.emp_id = e.id) AS skill_count,
       (SELECT COUNT(*) FROM emp_training et WHERE et.emp_id = e.id) AS training_count
FROM emp_info e
LEFT JOIN com_department d ON e.dep_id = d.id
LEFT JOIN emp_level l ON e.level_id = l.id;

CREATE OR REPLACE VIEW view_attendance_monthly AS
SELECT a.emp_id, e.name AS emp_name, DATE_FORMAT(a.attend_date, '%Y-%m') AS month,
       SUM(CASE WHEN a.attend_type = '迟到' THEN 1 ELSE 0 END) AS late_count,
       SUM(CASE WHEN a.attend_type = '缺勤' THEN 1 ELSE 0 END) AS absent_count,
       SUM(a.penalty_amount) AS penalty_total
FROM log_attendance a
JOIN emp_info e ON a.emp_id = e.id
GROUP BY a.emp_id, e.name, DATE_FORMAT(a.attend_date, '%Y-%m');

CREATE OR REPLACE VIEW view_salary_detail AS
SELECT s.id, s.emp_id, e.name AS emp_name, s.salary_month, s.base_salary,
       s.bonus_total, s.penalty_total, s.actual_pay, s.status, l.level_name
FROM salary_record s
JOIN emp_info e ON s.emp_id = e.id
JOIN emp_level l ON e.level_id = l.id;

-- ========== Triggers ==========
DELIMITER //
CREATE TRIGGER trg_attendance_penalty_ins BEFORE INSERT ON log_attendance
FOR EACH ROW
BEGIN
    DECLARE late_minutes INT DEFAULT 0;
    IF NEW.sign_in_time IS NOT NULL AND NEW.attend_type = '正常' THEN
        IF TIME(NEW.sign_in_time) > '09:00:00' THEN
            SET late_minutes = TIMESTAMPDIFF(MINUTE, CONCAT(DATE(NEW.sign_in_time), ' 09:00:00'), NEW.sign_in_time);
            IF late_minutes >= 120 THEN
                SET NEW.attend_type = '缺勤';
                SET NEW.penalty_amount = 200.00;
            ELSE
                SET NEW.attend_type = '迟到';
                SET NEW.penalty_amount = 50.00;
            END IF;
        END IF;
    END IF;
END//
CREATE TRIGGER trg_attendance_penalty_upd BEFORE UPDATE ON log_attendance
FOR EACH ROW
BEGIN
    DECLARE late_minutes INT DEFAULT 0;
    IF NEW.sign_in_time IS NOT NULL AND NEW.attend_type = '正常' THEN
        IF TIME(NEW.sign_in_time) > '09:00:00' THEN
            SET late_minutes = TIMESTAMPDIFF(MINUTE, CONCAT(DATE(NEW.sign_in_time), ' 09:00:00'), NEW.sign_in_time);
            IF late_minutes >= 120 THEN
                SET NEW.attend_type = '缺勤';
                SET NEW.penalty_amount = 200.00;
            ELSE
                SET NEW.attend_type = '迟到';
                SET NEW.penalty_amount = 50.00;
            END IF;
        END IF;
    END IF;
END//
CREATE TRIGGER trg_resign_update_status AFTER INSERT ON resign_record
FOR EACH ROW
BEGIN
    UPDATE emp_info SET status = '离职', resign_date = NEW.resign_date WHERE id = NEW.emp_id;
END//
DELIMITER ;

-- ========== Stored Procedures ==========
DELIMITER //
CREATE PROCEDURE sp_generate_monthly_salary(IN p_month CHAR(7))
BEGIN
    INSERT INTO salary_record (emp_id, salary_month, base_salary, bonus_total, penalty_total, actual_pay, status)
    SELECT e.id, p_month, l.base_salary, 0,
           IFNULL((SELECT SUM(a.penalty_amount) FROM log_attendance a
                   WHERE a.emp_id = e.id AND DATE_FORMAT(a.attend_date, '%Y-%m') = p_month), 0),
           l.base_salary - IFNULL((SELECT SUM(a.penalty_amount) FROM log_attendance a
                   WHERE a.emp_id = e.id AND DATE_FORMAT(a.attend_date, '%Y-%m') = p_month), 0),
           '已发放'
    FROM emp_info e
    JOIN emp_level l ON e.level_id = l.id
    WHERE e.status IN ('在职', '试用')
    ON DUPLICATE KEY UPDATE
        base_salary = VALUES(base_salary),
        penalty_total = VALUES(penalty_total),
        actual_pay = VALUES(base_salary) + bonus_total - VALUES(penalty_total),
        status = '已发放';
END//
CREATE PROCEDURE sp_dept_statistics()
BEGIN
    SELECT d.id, d.name AS dep_name, COUNT(e.id) AS emp_count,
           IFNULL(AVG(l.base_salary), 0) AS avg_base_salary
    FROM com_department d
    LEFT JOIN emp_info e ON e.dep_id = d.id AND e.status IN ('在职', '试用')
    LEFT JOIN emp_level l ON e.level_id = l.id
    GROUP BY d.id, d.name;
END//
DELIMITER ;

SET FOREIGN_KEY_CHECKS = 1;
