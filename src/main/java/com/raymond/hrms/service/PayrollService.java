package com.raymond.hrms.service;

import com.raymond.hrms.entity.*;
import com.raymond.hrms.exception.HrmsBizException;
import com.raymond.hrms.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PayrollService {

    @Autowired
    private SalaryRecordRepository salaryRecordRepository;
    @Autowired
    private BonusRecordRepository bonusRecordRepository;
    @Autowired
    private EmployeeRepository employeeRepository;
    @Autowired
    private EmpLevelRepository empLevelRepository;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public List<SalaryRecord> listByEmployee(Integer empId) {
        return salaryRecordRepository.findByEmpIdOrderBySalaryMonthDesc(empId);
    }

    public List<SalaryRecord> listByMonth(String month) {
        return salaryRecordRepository.findBySalaryMonthOrderByEmpId(month);
    }

    @Transactional
    public void generateMonthly(String month) {
        jdbcTemplate.update("CALL sp_generate_monthly_salary(?)", month);
    }

    @Transactional
    public BonusRecord grantBonus(Integer salaryId, Integer empId, Integer grantorId,
                                  BigDecimal amount, String desc) {
        Employee grantor = employeeRepository.findById(grantorId)
                .orElseThrow(() -> new HrmsBizException("发放人不存在"));
        Employee target = employeeRepository.findById(empId)
                .orElseThrow(() -> new HrmsBizException("员工不存在"));
        EmpLevel grantorLevel = empLevelRepository.findById(grantor.getLevelId())
                .orElseThrow(() -> new HrmsBizException("级别数据异常"));
        EmpLevel targetLevel = empLevelRepository.findById(target.getLevelId())
                .orElseThrow(() -> new HrmsBizException("级别数据异常"));
        if (grantorLevel.getLevelRank() <= targetLevel.getLevelRank()) {
            throw new HrmsBizException("只有更高级别领导才能发放奖金");
        }
        SalaryRecord salary = salaryRecordRepository.findById(salaryId)
                .orElseThrow(() -> new HrmsBizException("工资单不存在"));
        BonusRecord bonus = new BonusRecord();
        bonus.setSalaryId(salaryId);
        bonus.setEmpId(empId);
        bonus.setAmount(amount);
        bonus.setPerformanceDesc(desc);
        bonus.setGrantorId(grantorId);
        bonus.setGrantTime(LocalDateTime.now());
        bonusRecordRepository.save(bonus);
        salary.setBonusTotal(salary.getBonusTotal().add(amount));
        salary.setActualPay(salary.getBaseSalary().add(salary.getBonusTotal()).subtract(salary.getPenaltyTotal()));
        salaryRecordRepository.save(salary);
        return bonus;
    }
}
