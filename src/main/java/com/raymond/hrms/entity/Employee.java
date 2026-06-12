package com.raymond.hrms.entity;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "emp_info")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String password;
    private String name;
    private String gender;
    private String email;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Column(name = "dep_id")
    private Integer depId;

    @Column(name = "level_id")
    private Integer levelId;

    @Column(name = "hire_date")
    private LocalDate hireDate;

    private String status;

    @Column(name = "resign_date")
    private LocalDate resignDate;

    @Column(name = "time_register")
    private LocalDateTime registerTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dep_id", insertable = false, updatable = false)
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "level_id", insertable = false, updatable = false)
    private EmpLevel level;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public Integer getDepId() { return depId; }
    public void setDepId(Integer depId) { this.depId = depId; }
    public Integer getLevelId() { return levelId; }
    public void setLevelId(Integer levelId) { this.levelId = levelId; }
    public LocalDate getHireDate() { return hireDate; }
    public void setHireDate(LocalDate hireDate) { this.hireDate = hireDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDate getResignDate() { return resignDate; }
    public void setResignDate(LocalDate resignDate) { this.resignDate = resignDate; }
    public LocalDateTime getRegisterTime() { return registerTime; }
    public void setRegisterTime(LocalDateTime registerTime) { this.registerTime = registerTime; }
    public Department getDepartment() { return department; }
    public EmpLevel getLevel() { return level; }
}
