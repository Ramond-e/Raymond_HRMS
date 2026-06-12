package com.raymond.hrms.repository;

import com.raymond.hrms.entity.EmpRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EmpRoleRepository extends JpaRepository<EmpRole, EmpRole.EmpRoleId> {
    List<EmpRole> findByIdEmpId(Integer empId);

    @Query("SELECT er FROM EmpRole er JOIN FETCH er.role WHERE er.id.empId = :empId")
    List<EmpRole> findByEmpIdWithRole(@Param("empId") Integer empId);

    boolean existsByIdEmpIdAndIdRoleId(Integer empId, Integer roleId);

    @Modifying
    @Query("DELETE FROM EmpRole er WHERE er.id.empId = :empId")
    void deleteByIdEmpId(@Param("empId") Integer empId);
}
