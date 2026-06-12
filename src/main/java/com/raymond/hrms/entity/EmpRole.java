package com.raymond.hrms.entity;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "emp_role")
public class EmpRole {

    @EmbeddedId
    private EmpRoleId id = new EmpRoleId();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", insertable = false, updatable = false)
    private SysRole role;

    public EmpRoleId getId() { return id; }
    public void setId(EmpRoleId id) { this.id = id; }
    public SysRole getRole() { return role; }

    @Embeddable
    public static class EmpRoleId implements Serializable {
        @Column(name = "emp_id")
        private Integer empId;
        @Column(name = "role_id")
        private Integer roleId;

        public EmpRoleId() {}
        public EmpRoleId(Integer empId, Integer roleId) {
            this.empId = empId;
            this.roleId = roleId;
        }
        public Integer getEmpId() { return empId; }
        public void setEmpId(Integer empId) { this.empId = empId; }
        public Integer getRoleId() { return roleId; }
        public void setRoleId(Integer roleId) { this.roleId = roleId; }
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof EmpRoleId)) return false;
            EmpRoleId that = (EmpRoleId) o;
            return empId.equals(that.empId) && roleId.equals(that.roleId);
        }
        @Override
        public int hashCode() { return empId.hashCode() * 31 + roleId.hashCode(); }
    }
}
