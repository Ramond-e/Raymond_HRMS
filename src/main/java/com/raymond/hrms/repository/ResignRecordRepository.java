package com.raymond.hrms.repository;

import com.raymond.hrms.entity.ResignRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResignRecordRepository extends JpaRepository<ResignRecord, Integer> {
    List<ResignRecord> findAllByOrderByResignDateDesc();
    List<ResignRecord> findByEmpId(Integer empId);
}
