package com.raymond.hrms.service;

import com.raymond.hrms.entity.Employee;
import com.raymond.hrms.entity.EmpRole;
import com.raymond.hrms.repository.EmpRoleRepository;
import com.raymond.hrms.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class StaffAuthService implements UserDetailsService {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private EmpRoleRepository empRoleRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Integer empId;
        try {
            empId = Integer.valueOf(username.trim());
        } catch (NumberFormatException e) {
            throw new UsernameNotFoundException("无效的员工编号: " + username);
        }

        Employee employee = employeeRepository.findById(empId)
                .orElseThrow(() -> new UsernameNotFoundException("员工不存在: " + empId));

        if ("离职".equals(employee.getStatus())) {
            throw new UsernameNotFoundException("该员工已离职，无法登录");
        }

        List<EmpRole> roles = empRoleRepository.findByEmpIdWithRole(empId);
        if (roles.isEmpty()) {
            throw new UsernameNotFoundException("该员工未分配角色");
        }

        return new User(
                String.valueOf(employee.getId()),
                employee.getPassword(),
                roles.stream()
                        .map(r -> new SimpleGrantedAuthority("ROLE_" + r.getRole().getRoleCode()))
                        .collect(Collectors.toList()));
    }

    public Employee getCurrentEmployee(String principalName) {
        return employeeRepository.findById(Integer.valueOf(principalName))
                .orElseThrow(() -> new UsernameNotFoundException("员工不存在"));
    }
}
