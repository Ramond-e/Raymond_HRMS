package com.raymond.hrms.controller.page;

import com.raymond.hrms.service.WorkTimeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/attendance")
public class WorkTimePageController {

    @Autowired
    private WorkTimeService WorkTimeService;

    @GetMapping
    public String list(Authentication auth, Model model) {
        Integer empId = Integer.valueOf(auth.getName());
        model.addAttribute("records", WorkTimeService.listByEmployee(empId));
        model.addAttribute("today", WorkTimeService.getToday(empId));
        return "worktime/list";
    }

    @GetMapping("/all")
    public String listAll(Model model) {
        model.addAttribute("records", WorkTimeService.listAll());
        return "worktime/all";
    }

    @PostMapping("/check-in")
    public String checkIn(Authentication auth, RedirectAttributes ra) {
        try {
            WorkTimeService.checkIn(Integer.valueOf(auth.getName()));
            ra.addFlashAttribute("message", "签到成功");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/check-out")
    public String checkOut(Authentication auth, RedirectAttributes ra) {
        try {
            WorkTimeService.checkOut(Integer.valueOf(auth.getName()));
            ra.addFlashAttribute("message", "签离成功");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/";
    }
}
