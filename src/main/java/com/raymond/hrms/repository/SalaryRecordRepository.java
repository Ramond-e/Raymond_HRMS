package com.raymond.hrms.repository;

import com.raymond.hrms.entity.SalaryRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SalaryRecordRepository extends JpaRepository<SalaryRecord, Integer> {
    List<SalaryRecord> findByEmpIdOrderBySalaryMonthDesc(Integer empId);
    Optional<SalaryRecord> findByEmpIdAndSalaryMonth(Integer empId, String salaryMonth);
    List<SalaryRecord> findBySalaryMonthOrderByEmpId(String salaryMonth);
}
