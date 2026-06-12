package com.raymond.hrms.entity;

import javax.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "com_department")
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    @Column(name = "mgr_id")
    private Integer mgrId;

    @Column(name = "parent_id")
    private Integer parentId;

    private String addr;
    private String info;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Integer getMgrId() { return mgrId; }
    public void setMgrId(Integer mgrId) { this.mgrId = mgrId; }
    public Integer getParentId() { return parentId; }
    public void setParentId(Integer parentId) { this.parentId = parentId; }
    public String getAddr() { return addr; }
    public void setAddr(String addr) { this.addr = addr; }
    public String getInfo() { return info; }
    public void setInfo(String info) { this.info = info; }
}
