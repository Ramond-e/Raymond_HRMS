package com.raymond.hrms.service;

import com.raymond.hrms.entity.Employee;
import com.raymond.hrms.entity.ResignRecord;
import com.raymond.hrms.exception.HrmsBizException;
import com.raymond.hrms.repository.EmployeeRepository;
import com.raymond.hrms.repository.ResignRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class OffboardingService {

    @Autowired
    private ResignRecordRepository resignRecordRepository;
    @Autowired
    private EmployeeRepository employeeRepository;

    public List<ResignRecord> listAll() {
        return resignRecordRepository.findAllByOrderByResignDateDesc();
    }

    @Transactional
    public ResignRecord processResign(Integer empId, LocalDate resignDate, String reason, Integer handlerId) {
        Employee emp = employeeRepository.findById(empId)
                .orElseThrow(() -> new HrmsBizException("员工不存在"));
        if ("离职".equals(emp.getStatus())) {
            throw new HrmsBizException("该员工已离职");
        }
        ResignRecord record = new ResignRecord();
        record.setEmpId(empId);
        record.setResignDate(resignDate);
        record.setResignReason(reason);
        record.setHandlerId(handlerId);
        record.setArchiveNote("历史档案已保留");
        return resignRecordRepository.save(record);
    }
}
