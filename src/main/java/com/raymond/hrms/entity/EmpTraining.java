package com.raymond.hrms.entity;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;

@Entity
@Table(name = "emp_training")
public class EmpTraining {

    @EmbeddedId
    private EmpTrainingId id = new EmpTrainingId();

    private String result;
    private BigDecimal score;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "training_id", insertable = false, updatable = false)
    private Training training;

    public EmpTrainingId getId() { return id; }
    public void setId(EmpTrainingId id) { this.id = id; }
    public String getResult() { return result; }
    public void setResult(String result) { this.result = result; }
    public BigDecimal getScore() { return score; }
    public void setScore(BigDecimal score) { this.score = score; }
    public Training getTraining() { return training; }

    @Embeddable
    public static class EmpTrainingId implements Serializable {
        @Column(name = "emp_id")
        private Integer empId;
        @Column(name = "training_id")
        private Integer trainingId;

        public EmpTrainingId() {}
        public EmpTrainingId(Integer empId, Integer trainingId) {
            this.empId = empId;
            this.trainingId = trainingId;
        }
        public Integer getEmpId() { return empId; }
        public void setEmpId(Integer empId) { this.empId = empId; }
        public Integer getTrainingId() { return trainingId; }
        public void setTrainingId(Integer trainingId) { this.trainingId = trainingId; }
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof EmpTrainingId)) return false;
            EmpTrainingId that = (EmpTrainingId) o;
            return empId.equals(that.empId) && trainingId.equals(that.trainingId);
        }
        @Override
        public int hashCode() { return empId.hashCode() * 31 + trainingId.hashCode(); }
    }
}
