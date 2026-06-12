package com.raymond.hrms.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.time.LocalDate;

@Entity
@Table(name = "emp_skill")
public class EmpSkill {

    @EmbeddedId
    private EmpSkillId id = new EmpSkillId();

    private String proficiency;

    @Column(name = "obtain_date")
    private LocalDate obtainDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "skill_id", insertable = false, updatable = false)
    private Skill skill;

    public EmpSkillId getId() { return id; }
    public void setId(EmpSkillId id) { this.id = id; }
    public String getProficiency() { return proficiency; }
    public void setProficiency(String proficiency) { this.proficiency = proficiency; }
    public LocalDate getObtainDate() { return obtainDate; }
    public void setObtainDate(LocalDate obtainDate) { this.obtainDate = obtainDate; }
    public Skill getSkill() { return skill; }

    @Embeddable
    public static class EmpSkillId implements Serializable {
        @Column(name = "emp_id")
        private Integer empId;
        @Column(name = "skill_id")
        private Integer skillId;

        public EmpSkillId() {}
        public EmpSkillId(Integer empId, Integer skillId) {
            this.empId = empId;
            this.skillId = skillId;
        }
        public Integer getEmpId() { return empId; }
        public void setEmpId(Integer empId) { this.empId = empId; }
        public Integer getSkillId() { return skillId; }
        public void setSkillId(Integer skillId) { this.skillId = skillId; }
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof EmpSkillId)) return false;
            EmpSkillId that = (EmpSkillId) o;
            return empId.equals(that.empId) && skillId.equals(that.skillId);
        }
        @Override
        public int hashCode() { return empId.hashCode() * 31 + skillId.hashCode(); }
    }
}
