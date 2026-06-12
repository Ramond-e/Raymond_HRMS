package com.raymond.hrms.controller.page;

import com.raymond.hrms.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/reports")
@PreAuthorize("hasAnyRole('MANAGER','HR','ADMIN')")
public class AnalyticsPageController {

    @Autowired
    private AnalyticsService AnalyticsService;

    @GetMapping("/employees")
    public String employees(Model model) {
        model.addAttribute("data", AnalyticsService.employeeReport());
        return "report/employees";
    }

    @GetMapping("/attendance")
    public String attendance(Model model) {
        model.addAttribute("data", AnalyticsService.attendanceMonthlyReport());
        return "report/attendance";
    }

    @GetMapping("/salary")
    public String salary(Model model) {
        model.addAttribute("data", AnalyticsService.salaryDetailReport());
        return "report/salary";
    }

    @GetMapping("/departments")
    public String departments(Model model) {
        model.addAttribute("data", AnalyticsService.departmentStatistics());
        return "report/departments";
    }
}
