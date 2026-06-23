package com.example.demo.controller;

import com.example.demo.model.Role;
import com.example.demo.model.UserModel;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private UserService userService;

    @GetMapping("/roles")
    public String manageRoles(Model model) {
        List<UserModel> users = userService.findAll();
        model.addAttribute("users", users);
        model.addAttribute("roles", Role.values());
        return "adminRoles";
    }

    @PostMapping("/update-role")
    public String updateRole(@RequestParam int userId,
                             @RequestParam Role role,
                             RedirectAttributes redirectAttributes) {
        try {
            UserModel user = userService.findById(userId)
                    .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

            user.setRole(role);
            userService.updateUser(user);

            redirectAttributes.addFlashAttribute("success",
                    "Роль пользователя " + user.getUserName() + " обновлена на " + role.name());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/roles";
    }
}