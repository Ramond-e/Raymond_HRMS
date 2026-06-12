package com.raymond.hrms.config;

import com.raymond.hrms.common.SystemConstants;
import com.raymond.hrms.entity.Employee;
import com.raymond.hrms.service.StaffAuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class WebModelAdvice {

    @Autowired
    private StaffAuthService staffAuthService;

    @ModelAttribute("systemName")
    public String systemName() {
        return SystemConstants.SYSTEM_NAME;
    }

    @ModelAttribute("systemShortName")
    public String systemShortName() {
        return SystemConstants.SYSTEM_SHORT_NAME;
    }

    @ModelAttribute("currentUser")
    public Employee currentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        try {
            return staffAuthService.getCurrentEmployee(authentication.getName());
        } catch (Exception e) {
            return null;
        }
    }
}
