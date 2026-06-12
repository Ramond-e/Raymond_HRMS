package com.raymond.hrms.repository;

import com.raymond.hrms.entity.BonusRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BonusRecordRepository extends JpaRepository<BonusRecord, Integer> {
    List<BonusRecord> findBySalaryId(Integer salaryId);
}
