package com.raymond.hrms.controller.page;

import com.raymond.hrms.dto.StaffRegisterForm;
import com.raymond.hrms.entity.Employee;
import com.raymond.hrms.service.StaffArchiveService;
import com.raymond.hrms.service.CapabilityCatalogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.validation.Valid;

@Controller
@RequestMapping("/employees")
public class StaffPageController {

    @Autowired
    private StaffArchiveService staffArchiveService;
    @Autowired
    private CapabilityCatalogService capabilityCatalogService;

    @GetMapping
    public String list(@RequestParam(required = false) String keyword, Model model) {
        model.addAttribute("employees", staffArchiveService.listProfiles());
        model.addAttribute("keyword", keyword);
        return "staff/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Integer id, Model model) {
        Employee emp = staffArchiveService.findById(id);
        model.addAttribute("employee", emp);
        model.addAttribute("empRoles", staffArchiveService.listRolesForEmployee(id));
        model.addAttribute("skills", staffArchiveService.listSkills(id));
        model.addAttribute("trainings", staffArchiveService.listTrainings(id));
        model.addAttribute("allSkills", capabilityCatalogService.listSkills());
        model.addAttribute("allTrainings", capabilityCatalogService.listTrainings());
        return "staff/detail";
    }

    @PreAuthorize("hasAnyRole('HR','ADMIN')")
    @GetMapping("/new")
    public String createForm(Model model) {
        StaffRegisterForm form = new StaffRegisterForm();
        staffArchiveService.listSysRoles().stream()
                .filter(r -> "EMPLOYEE".equals(r.getRoleCode()))
                .findFirst()
                .ifPresent(r -> form.getRoleIds().add(r.getId()));
        model.addAttribute("form", form);
        model.addAttribute("departments", staffArchiveService.listDepartments());
        model.addAttribute("levels", staffArchiveService.listLevels());
        model.addAttribute("sysRoles", staffArchiveService.listSysRoles());
        return "staff/form";
    }

    @PreAuthorize("hasAnyRole('HR','ADMIN')")
    @PostMapping
    public String create(@Valid @ModelAttribute("form") StaffRegisterForm form, BindingResult br,
                         Model model, RedirectAttributes ra) {
        if (br.hasErrors()) {
            model.addAttribute("departments", staffArchiveService.listDepartments());
            model.addAttribute("levels", staffArchiveService.listLevels());
            model.addAttribute("sysRoles", staffArchiveService.listSysRoles());
            return "staff/form";
        }
        staffArchiveService.create(form);
        ra.addFlashAttribute("message", "员工档案创建成功");
        return "redirect:/employees";
    }

    @PreAuthorize("hasAnyRole('HR','ADMIN')")
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Integer id, Model model) {
        Employee e = staffArchiveService.findById(id);
        StaffRegisterForm form = new StaffRegisterForm();
        form.setId(e.getId());
        form.setName(e.getName());
        form.setGender(e.getGender());
        form.setEmail(e.getEmail());
        form.setPhoneNumber(e.getPhoneNumber());
        form.setDepId(e.getDepId());
        form.setLevelId(e.getLevelId());
        form.setHireDate(e.getHireDate().toString());
        form.setStatus(e.getStatus());
        form.setRoleIds(staffArchiveService.listRoleIdsForEmployee(id));
        model.addAttribute("form", form);
        model.addAttribute("departments", staffArchiveService.listDepartments());
        model.addAttribute("levels", staffArchiveService.listLevels());
        model.addAttribute("sysRoles", staffArchiveService.listSysRoles());
        return "staff/form";
    }

    @PreAuthorize("hasAnyRole('HR','ADMIN')")
    @PostMapping("/{id}")
    public String update(@PathVariable Integer id, @Valid @ModelAttribute("form") StaffRegisterForm form,
                         BindingResult br, Model model, RedirectAttributes ra) {
        if (br.hasErrors()) {
            model.addAttribute("departments", staffArchiveService.listDepartments());
            model.addAttribute("levels", staffArchiveService.listLevels());
            model.addAttribute("sysRoles", staffArchiveService.listSysRoles());
            return "staff/form";
        }
        staffArchiveService.update(id, form);
        ra.addFlashAttribute("message", "员工档案更新成功");
        return "redirect:/employees/" + id;
    }

    @PreAuthorize("hasAnyRole('HR','ADMIN')")
    @PostMapping("/{id}/skills")
    public String addSkill(@PathVariable Integer id, @RequestParam Integer skillId,
                           @RequestParam String proficiency, RedirectAttributes ra) {
        staffArchiveService.addSkill(id, skillId, proficiency);
        ra.addFlashAttribute("message", "技能添加成功");
        return "redirect:/employees/" + id;
    }

    @PreAuthorize("hasAnyRole('HR','ADMIN')")
    @PostMapping("/{id}/trainings")
    public String addTraining(@PathVariable Integer id, @RequestParam Integer trainingId,
                              @RequestParam String result, RedirectAttributes ra) {
        staffArchiveService.addTraining(id, trainingId, result);
        ra.addFlashAttribute("message", "培训记录添加成功");
        return "redirect:/employees/" + id;
    }
}
