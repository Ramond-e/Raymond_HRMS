package com.raymond.hrms.controller.page;

import com.raymond.hrms.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/system")
@PreAuthorize("hasAnyRole('HR','ADMIN')")
public class AccessControlPageController {

    @Autowired
    private AnalyticsService AnalyticsService;

    @GetMapping("/roles")
    public String roles(Model model) {
        model.addAttribute("roles", AnalyticsService.listRoles());
        model.addAttribute("permissions", AnalyticsService.listPermissions());
        return "system/roles";
    }
}
