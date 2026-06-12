package com.raymond.hrms.entity;

import javax.persistence.*;

@Entity
@Table(name = "sys_permission")
public class SysPermission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "perm_code")
    private String permCode;

    @Column(name = "perm_name")
    private String permName;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getPermCode() { return permCode; }
    public void setPermCode(String permCode) { this.permCode = permCode; }
    public String getPermName() { return permName; }
    public void setPermName(String permName) { this.permName = permName; }
}
