package com.raymond.hrms.controller.page;

import com.raymond.hrms.service.StaffArchiveService;
import com.raymond.hrms.service.OffboardingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/resign")
@PreAuthorize("hasAnyRole('HR','ADMIN')")
public class OffboardingPageController {

    @Autowired
    private OffboardingService OffboardingService;
    @Autowired
    private StaffArchiveService StaffArchiveService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("records", OffboardingService.listAll());
        model.addAttribute("employees", StaffArchiveService.listProfiles());
        return "staff/resign";
    }

    @PostMapping
    public String process(@RequestParam Integer empId,
                          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate resignDate,
                          @RequestParam String reason,
                          Authentication auth, RedirectAttributes ra) {
        try {
            OffboardingService.processResign(empId, resignDate, reason, Integer.valueOf(auth.getName()));
            ra.addFlashAttribute("message", "离职办理成功，历史档案已保留");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/resign";
    }
}
