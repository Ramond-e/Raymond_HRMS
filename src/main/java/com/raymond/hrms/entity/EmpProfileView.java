package com.raymond.hrms.entity;

import org.hibernate.annotations.Immutable;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Immutable
@Table(name = "view_emp_profile")
public class EmpProfileView {

    @Id
    @Column(name = "emp_id")
    private Integer empId;

    @Column(name = "emp_name")
    private String empName;

    private String gender;
    private String email;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "dep_name")
    private String depName;

    @Column(name = "level_name")
    private String levelName;

    @Column(name = "base_salary")
    private BigDecimal baseSalary;

    @Column(name = "hire_date")
    private LocalDate hireDate;

    private String status;

    @Column(name = "skill_count")
    private Long skillCount;

    @Column(name = "training_count")
    private Long trainingCount;

    public Integer getEmpId() { return empId; }
    public String getEmpName() { return empName; }
    public String getGender() { return gender; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getDepName() { return depName; }
    public String getLevelName() { return levelName; }
    public BigDecimal getBaseSalary() { return baseSalary; }
    public LocalDate getHireDate() { return hireDate; }
    public String getStatus() { return status; }
    public Long getSkillCount() { return skillCount; }
    public Long getTrainingCount() { return trainingCount; }
}
