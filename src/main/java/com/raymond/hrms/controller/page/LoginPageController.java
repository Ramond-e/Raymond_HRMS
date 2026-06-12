package com.raymond.hrms.controller.page;

import com.raymond.hrms.common.SystemConstants;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginPageController {

    @GetMapping("/login")
    public String login(@RequestParam(value = "error", required = false) String error,
                        @RequestParam(value = "logout", required = false) String logout,
                        Model model) {
        model.addAttribute("systemName", SystemConstants.SYSTEM_NAME);
        model.addAttribute("systemShortName", SystemConstants.SYSTEM_SHORT_NAME);
        if (error != null) model.addAttribute("error", "员工编号或密码错误");
        if (logout != null) model.addAttribute("message", "您已安全退出雷蒙德人事系统");
        return "auth/login";
    }
}
