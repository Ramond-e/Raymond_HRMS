package com.raymond.hrms.entity;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "salary_record")
public class SalaryRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "emp_id")
    private Integer empId;

    @Column(name = "salary_month")
    private String salaryMonth;

    @Column(name = "base_salary")
    private BigDecimal baseSalary;

    @Column(name = "bonus_total")
    private BigDecimal bonusTotal;

    @Column(name = "penalty_total")
    private BigDecimal penaltyTotal;

    @Column(name = "actual_pay")
    private BigDecimal actualPay;

    private String status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "emp_id", insertable = false, updatable = false)
    private Employee employee;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getEmpId() { return empId; }
    public void setEmpId(Integer empId) { this.empId = empId; }
    public String getSalaryMonth() { return salaryMonth; }
    public void setSalaryMonth(String salaryMonth) { this.salaryMonth = salaryMonth; }
    public BigDecimal getBaseSalary() { return baseSalary; }
    public void setBaseSalary(BigDecimal baseSalary) { this.baseSalary = baseSalary; }
    public BigDecimal getBonusTotal() { return bonusTotal; }
    public void setBonusTotal(BigDecimal bonusTotal) { this.bonusTotal = bonusTotal; }
    public BigDecimal getPenaltyTotal() { return penaltyTotal; }
    public void setPenaltyTotal(BigDecimal penaltyTotal) { this.penaltyTotal = penaltyTotal; }
    public BigDecimal getActualPay() { return actualPay; }
    public void setActualPay(BigDecimal actualPay) { this.actualPay = actualPay; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Employee getEmployee() { return employee; }
}
