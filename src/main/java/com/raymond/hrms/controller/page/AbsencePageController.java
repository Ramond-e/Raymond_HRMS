package com.raymond.hrms.controller.page;

import com.raymond.hrms.service.AbsenceApprovalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Controller
@RequestMapping("/leave")
public class AbsencePageController {

    @Autowired
    private AbsenceApprovalService absenceApprovalService;

    @GetMapping
    public String myLeaves(Authentication auth, Model model) {
        Integer empId = Integer.valueOf(auth.getName());
        model.addAttribute("leaves", absenceApprovalService.listByEmployee(empId));
        return "worktime/leave";
    }

    @PostMapping
    public String submit(Authentication auth,
                         @RequestParam String leaveType,
                         @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                         @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime startTimePart,
                         @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                         @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime endTimePart,
                         @RequestParam String reason,
                         RedirectAttributes ra) {
        try {
            LocalDateTime startTime = LocalDateTime.of(startDate, startTimePart);
            LocalDateTime endTime = LocalDateTime.of(endDate, endTimePart);
            if (!endTime.isAfter(startTime)) {
                throw new IllegalArgumentException("结束时间必须晚于开始时间");
            }
            absenceApprovalService.submit(Integer.valueOf(auth.getName()), leaveType, startTime, endTime, reason);
            ra.addFlashAttribute("message", "请假申请已提交");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/leave";
    }

    @PreAuthorize("hasAnyRole('HR','ADMIN')")
    @GetMapping("/approve")
    public String approveList(Model model) {
        model.addAttribute("leaves", absenceApprovalService.listPending());
        return "worktime/leave-approve";
    }

    @PreAuthorize("hasAnyRole('HR','ADMIN')")
    @PostMapping("/approve/{id}")
    public String approve(@PathVariable Integer id, Authentication auth,
                          @RequestParam boolean approved, RedirectAttributes ra) {
        try {
            absenceApprovalService.approve(id, Integer.valueOf(auth.getName()), approved);
            ra.addFlashAttribute("message", approved ? "已批准" : "已驳回");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/leave/approve";
    }
}
