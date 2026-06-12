package com.raymond.hrms.controller.page;

import com.raymond.hrms.entity.Attendance;
import com.raymond.hrms.entity.Employee;
import com.raymond.hrms.service.WorkTimeService;
import com.raymond.hrms.service.AbsenceApprovalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PortalController {

    @Autowired
    private WorkTimeService WorkTimeService;
    @Autowired
    private AbsenceApprovalService AbsenceApprovalService;

    @GetMapping({"/", "/dashboard"})
    public String dashboard(Authentication auth, Model model) {
        Integer empId = Integer.valueOf(auth.getName());
        Attendance today = WorkTimeService.getToday(empId);
        model.addAttribute("todayAttendance", today);
        model.addAttribute("pendingLeaves", AbsenceApprovalService.listPending().size());
        return "portal/home";
    }
}
