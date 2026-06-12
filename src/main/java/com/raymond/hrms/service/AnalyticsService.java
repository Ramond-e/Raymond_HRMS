package com.raymond.hrms.service;

import com.raymond.hrms.entity.EmpProfileView;
import com.raymond.hrms.entity.EmpRole;
import com.raymond.hrms.entity.SysPermission;
import com.raymond.hrms.entity.SysRole;
import com.raymond.hrms.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class AnalyticsService {

    @Autowired
    private EmpProfileViewRepository empProfileViewRepository;
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private SysRoleRepository sysRoleRepository;
    @Autowired
    private SysPermissionRepository sysPermissionRepository;
    @Autowired
    private EmpRoleRepository empRoleRepository;

    public List<EmpProfileView> employeeReport() {
        return empProfileViewRepository.findAll();
    }

    public List<Map<String, Object>> attendanceMonthlyReport() {
        return jdbcTemplate.queryForList(
                "SELECT * FROM view_attendance_monthly ORDER BY month DESC, emp_id");
    }

    public List<Map<String, Object>> salaryDetailReport() {
        return jdbcTemplate.queryForList(
                "SELECT * FROM view_salary_detail ORDER BY salary_month DESC, emp_id");
    }

    public List<Map<String, Object>> departmentStatistics() {
        return jdbcTemplate.queryForList(
                "SELECT d.id, d.name AS dep_name, COUNT(e.id) AS emp_count, " +
                "IFNULL(AVG(l.base_salary), 0) AS avg_base_salary " +
                "FROM com_department d " +
                "LEFT JOIN emp_info e ON e.dep_id = d.id AND e.status IN ('在职', '试用') " +
                "LEFT JOIN emp_level l ON e.level_id = l.id " +
                "GROUP BY d.id, d.name");
    }

    public List<SysRole> listRoles() { return sysRoleRepository.findAll(); }
    public List<SysPermission> listPermissions() { return sysPermissionRepository.findAll(); }
    public List<EmpRole> listEmpRoles(Integer empId) { return empRoleRepository.findByIdEmpId(empId); }
}
