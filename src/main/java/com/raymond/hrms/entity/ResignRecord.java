package com.raymond.hrms.entity;

import javax.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "resign_record")
public class ResignRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "emp_id")
    private Integer empId;

    @Column(name = "resign_date")
    private LocalDate resignDate;

    @Column(name = "resign_reason")
    private String resignReason;

    @Column(name = "handler_id")
    private Integer handlerId;

    @Column(name = "archive_note")
    private String archiveNote;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "emp_id", insertable = false, updatable = false)
    private Employee employee;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getEmpId() { return empId; }
    public void setEmpId(Integer empId) { this.empId = empId; }
    public LocalDate getResignDate() { return resignDate; }
    public void setResignDate(LocalDate resignDate) { this.resignDate = resignDate; }
    public String getResignReason() { return resignReason; }
    public void setResignReason(String resignReason) { this.resignReason = resignReason; }
    public Integer getHandlerId() { return handlerId; }
    public void setHandlerId(Integer handlerId) { this.handlerId = handlerId; }
    public String getArchiveNote() { return archiveNote; }
    public void setArchiveNote(String archiveNote) { this.archiveNote = archiveNote; }
    public Employee getEmployee() { return employee; }
}
