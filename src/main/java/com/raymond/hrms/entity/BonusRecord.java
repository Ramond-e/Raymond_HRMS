package com.raymond.hrms.entity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "bonus_record")
public class BonusRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "salary_id")
    private Integer salaryId;

    @Column(name = "emp_id")
    private Integer empId;

    private BigDecimal amount;

    @Column(name = "performance_desc")
    private String performanceDesc;

    @Column(name = "grantor_id")
    private Integer grantorId;

    @Column(name = "grant_time")
    private LocalDateTime grantTime;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getSalaryId() { return salaryId; }
    public void setSalaryId(Integer salaryId) { this.salaryId = salaryId; }
    public Integer getEmpId() { return empId; }
    public void setEmpId(Integer empId) { this.empId = empId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getPerformanceDesc() { return performanceDesc; }
    public void setPerformanceDesc(String performanceDesc) { this.performanceDesc = performanceDesc; }
    public Integer getGrantorId() { return grantorId; }
    public void setGrantorId(Integer grantorId) { this.grantorId = grantorId; }
    public LocalDateTime getGrantTime() { return grantTime; }
    public void setGrantTime(LocalDateTime grantTime) { this.grantTime = grantTime; }
}
