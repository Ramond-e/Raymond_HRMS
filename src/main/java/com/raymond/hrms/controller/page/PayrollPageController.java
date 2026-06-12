package com.raymond.hrms.controller.page;

import com.raymond.hrms.service.PayrollService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

@Controller
@RequestMapping("/salary")
public class PayrollPageController {

    @Autowired
    private PayrollService PayrollService;

    @GetMapping
    public String mySalary(Authentication auth, Model model) {
        Integer empId = Integer.valueOf(auth.getName());
        model.addAttribute("records", PayrollService.listByEmployee(empId));
        return "salary/list";
    }

    @PreAuthorize("hasAnyRole('HR','ADMIN')")
    @GetMapping("/manage")
    public String manage(@RequestParam(required = false) String month, Model model) {
        String m = month != null ? month : YearMonth.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        model.addAttribute("records", PayrollService.listByMonth(m));
        model.addAttribute("month", m);
        return "salary/manage";
    }

    @PreAuthorize("hasAnyRole('HR','ADMIN')")
    @PostMapping("/generate")
    public String generate(@RequestParam String month, RedirectAttributes ra) {
        try {
            PayrollService.generateMonthly(month);
            ra.addFlashAttribute("message", month + " 月工资已生成");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/salary/manage?month=" + month;
    }

    @PreAuthorize("hasAnyRole('MANAGER','HR','ADMIN')")
    @PostMapping("/bonus")
    public String bonus(@RequestParam Integer salaryId, @RequestParam Integer empId,
                        @RequestParam BigDecimal amount, @RequestParam String performanceDesc,
                        Authentication auth, RedirectAttributes ra) {
        try {
            PayrollService.grantBonus(salaryId, empId, Integer.valueOf(auth.getName()), amount, performanceDesc);
            ra.addFlashAttribute("message", "奖金发放成功");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/salary/manage";
    }
}
