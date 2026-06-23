package com.example.demo.controller;

import com.example.demo.dto.request.RegisterRequest;
import com.example.demo.model.Role;
import com.example.demo.model.UserModel;
import com.example.demo.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("user", new RegisterRequest());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") RegisterRequest request,
                               BindingResult result,
                               RedirectAttributes redirectAttributes) {

        System.out.println("=== РЕГИСТРАЦИЯ ===");
        System.out.println("Email: " + request.getEmail());
        System.out.println("UserName: " + request.getUserName());

        if (result.hasErrors()) {
            System.out.println("Ошибки валидации: " + result.getAllErrors());
            return "register";
        }

        try {
            UserModel user = new UserModel(
                    request.getEmail(),
                    request.getPassword(),
                    request.getUserName(),
                    request.getAvatarUrl(),
                    Role.USER
            );

            userService.addUser(user);
            System.out.println("Пользователь сохранён!");

            redirectAttributes.addFlashAttribute("success", "Регистрация успешна! Войдите.");
            return "redirect:/login";

        } catch (RuntimeException e) {
            System.out.println("Ошибка: " + e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/register";
        }
    }

    @RequestMapping(value = "/access-denied", method = {RequestMethod.GET, RequestMethod.POST})
    public String accessDenied() {
        return "accessDenied";
    }
}