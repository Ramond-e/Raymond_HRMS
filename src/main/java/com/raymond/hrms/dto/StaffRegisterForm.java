package com.raymond.hrms.dto;

import javax.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;

public class StaffRegisterForm {

    private Integer id;

    @NotBlank(message = "姓名不能为空")
    private String name;

    @NotBlank(message = "性别不能为空")
    private String gender;

    @NotBlank @Email(message = "邮箱格式不正确")
    private String email;

    @NotBlank @Pattern(regexp = "^1\\d{10}$", message = "手机号格式不正确")
    private String phoneNumber;

    @NotNull(message = "部门不能为空")
    private Integer depId;

    @NotNull(message = "级别不能为空")
    private Integer levelId;

    @NotNull(message = "入职日期不能为空")
    private String hireDate;

    private String password;
    private String status = "在职";
    private List<Integer> roleIds = new ArrayList<>();

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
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
    public String getHireDate() { return hireDate; }
    public void setHireDate(String hireDate) { this.hireDate = hireDate; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public List<Integer> getRoleIds() { return roleIds; }
    public void setRoleIds(List<Integer> roleIds) { this.roleIds = roleIds; }
}
