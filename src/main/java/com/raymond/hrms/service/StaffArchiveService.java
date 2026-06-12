package com.raymond.hrms.service;

import com.raymond.hrms.config.security.PasswordConfig;
import com.raymond.hrms.dto.StaffRegisterForm;
import com.raymond.hrms.entity.*;
import com.raymond.hrms.exception.HrmsBizException;
import com.raymond.hrms.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class StaffArchiveService {

    @Autowired
    private EmployeeRepository employeeRepository;
    @Autowired
    private DepartmentRepository departmentRepository;
    @Autowired
    private EmpLevelRepository empLevelRepository;
    @Autowired
    private EmpSkillRepository empSkillRepository;
    @Autowired
    private EmpTrainingRepository empTrainingRepository;
    @Autowired
    private EmpRoleRepository empRoleRepository;
    @Autowired
    private SysRoleRepository sysRoleRepository;
    @Autowired
    private EmpProfileViewRepository empProfileViewRepository;

    public List<EmpProfileView> listProfiles() {
        return empProfileViewRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Employee findById(Integer id) {
        return employeeRepository.findById(id).orElseThrow(() -> new HrmsBizException("员工不存在"));
    }

    public List<Department> listDepartments() {
        return departmentRepository.findAll();
    }

    public List<EmpLevel> listLevels() {
        return empLevelRepository.findAll();
    }

    public List<SysRole> listSysRoles() {
        return sysRoleRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Integer> listRoleIdsForEmployee(Integer empId) {
        return empRoleRepository.findByIdEmpId(empId).stream()
                .map(er -> er.getId().getRoleId())
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SysRole> listRolesForEmployee(Integer empId) {
        return empRoleRepository.findByEmpIdWithRole(empId).stream()
                .map(EmpRole::getRole)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EmpSkill> listSkills(Integer empId) {
        return empSkillRepository.findByEmpIdWithSkill(empId);
    }

    @Transactional(readOnly = true)
    public List<EmpTraining> listTrainings(Integer empId) {
        return empTrainingRepository.findByEmpIdWithTraining(empId);
    }

    @Transactional
    public Employee create(StaffRegisterForm form) {
        if (employeeRepository.findByEmail(form.getEmail()).isPresent()) {
            throw new HrmsBizException("邮箱已存在");
        }
        Employee e = new Employee();
        mapForm(e, form);
        e.setPassword(PasswordConfig.md5Hex(
                form.getPassword() != null && !form.getPassword().isEmpty() ? form.getPassword() : "123456"));
        e.setRegisterTime(LocalDateTime.now());
        Employee saved = employeeRepository.save(e);
        syncEmpRoles(saved.getId(), form.getRoleIds());
        syncDepartmentManager(saved, form.getLevelId());
        return saved;
    }

    private void syncEmpRoles(Integer empId, List<Integer> roleIds) {
        empRoleRepository.deleteByIdEmpId(empId);
        List<Integer> ids = roleIds != null
                ? roleIds.stream().distinct().collect(Collectors.toList())
                : new ArrayList<>();
        Integer employeeRoleId = sysRoleRepository.findByRoleCode("EMPLOYEE")
                .orElseThrow(() -> new HrmsBizException("默认角色不存在")).getId();
        if (ids.isEmpty()) {
            ids.add(employeeRoleId);
        } else if (!ids.contains(employeeRoleId)) {
            ids.add(employeeRoleId);
        }
        for (Integer roleId : ids) {
            saveEmpRole(empId, roleId);
        }
    }

    private void saveEmpRole(Integer empId, Integer roleId) {
        EmpRole er = new EmpRole();
        er.setId(new EmpRole.EmpRoleId(empId, roleId));
        empRoleRepository.save(er);
    }

    private void syncDepartmentManager(Employee employee, Integer levelId) {
        empLevelRepository.findById(levelId).ifPresent(level -> {
            if (level.getLevelName() != null && level.getLevelName().contains("经理")
                    && employee.getDepId() != null) {
                departmentRepository.findById(employee.getDepId()).ifPresent(dept -> {
                    dept.setMgrId(employee.getId());
                    departmentRepository.save(dept);
                });
            }
        });
    }

    @Transactional
    public Employee update(Integer id, StaffRegisterForm form) {
        Employee e = findById(id);
        employeeRepository.findByEmail(form.getEmail()).ifPresent(other -> {
            if (!other.getId().equals(id)) throw new HrmsBizException("邮箱已被占用");
        });
        mapForm(e, form);
        if (form.getPassword() != null && !form.getPassword().isEmpty()) {
            e.setPassword(PasswordConfig.md5Hex(form.getPassword()));
        }
        Employee saved = employeeRepository.save(e);
        syncEmpRoles(saved.getId(), form.getRoleIds());
        syncDepartmentManager(saved, form.getLevelId());
        return saved;
    }

    @Transactional
    public void addSkill(Integer empId, Integer skillId, String proficiency) {
        EmpSkill es = new EmpSkill();
        es.setId(new EmpSkill.EmpSkillId(empId, skillId));
        es.setProficiency(proficiency);
        es.setObtainDate(LocalDate.now());
        empSkillRepository.save(es);
    }

    @Transactional
    public void addTraining(Integer empId, Integer trainingId, String result) {
        EmpTraining et = new EmpTraining();
        et.setId(new EmpTraining.EmpTrainingId(empId, trainingId));
        et.setResult(result);
        empTrainingRepository.save(et);
    }

    private void mapForm(Employee e, StaffRegisterForm form) {
        e.setName(form.getName());
        e.setGender(form.getGender());
        e.setEmail(form.getEmail());
        e.setPhoneNumber(form.getPhoneNumber());
        e.setDepId(form.getDepId());
        e.setLevelId(form.getLevelId());
        e.setHireDate(LocalDate.parse(form.getHireDate()));
        e.setStatus(form.getStatus() != null ? form.getStatus() : "在职");
    }

    public List<Employee> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return employeeRepository.findByStatusIn(Arrays.asList("在职", "试用"));
        }
        return employeeRepository.search(keyword.trim());
    }
}
