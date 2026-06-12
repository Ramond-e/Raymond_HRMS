package com.raymond.hrms.entity;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "emp_level")
public class EmpLevel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "level_name")
    private String levelName;

    @Column(name = "base_salary")
    private BigDecimal baseSalary;

    @Column(name = "level_rank")
    private Integer levelRank;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getLevelName() { return levelName; }
    public void setLevelName(String levelName) { this.levelName = levelName; }
    public BigDecimal getBaseSalary() { return baseSalary; }
    public void setBaseSalary(BigDecimal baseSalary) { this.baseSalary = baseSalary; }
    public Integer getLevelRank() { return levelRank; }
    public void setLevelRank(Integer levelRank) { this.levelRank = levelRank; }
}
