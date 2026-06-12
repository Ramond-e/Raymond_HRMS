package com.raymond.hrms.repository;

import com.raymond.hrms.entity.EmpSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EmpSkillRepository extends JpaRepository<EmpSkill, EmpSkill.EmpSkillId> {
    List<EmpSkill> findByIdEmpId(Integer empId);

    @Query("SELECT es FROM EmpSkill es JOIN FETCH es.skill WHERE es.id.empId = :empId")
    List<EmpSkill> findByEmpIdWithSkill(@Param("empId") Integer empId);
}
