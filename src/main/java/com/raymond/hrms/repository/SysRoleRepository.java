package com.raymond.hrms.repository;

import com.raymond.hrms.entity.SysRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SysRoleRepository extends JpaRepository<SysRole, Integer> {
    Optional<SysRole> findByRoleCode(String roleCode);
}
