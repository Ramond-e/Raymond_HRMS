package com.raymond.hrms.repository;

import com.raymond.hrms.entity.EmpTraining;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EmpTrainingRepository extends JpaRepository<EmpTraining, EmpTraining.EmpTrainingId> {
    List<EmpTraining> findByIdEmpId(Integer empId);

    @Query("SELECT et FROM EmpTraining et JOIN FETCH et.training WHERE et.id.empId = :empId")
    List<EmpTraining> findByEmpIdWithTraining(@Param("empId") Integer empId);
}
