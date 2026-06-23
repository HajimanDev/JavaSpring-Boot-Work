package com.example.demo.controller;

import com.example.demo.model.UserForActivModel;
import com.example.demo.service.UserForActivService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/user-activities")
public class UserActivityController {

    @Autowired
    private UserForActivService userForActivService;

    @GetMapping
    public String listActivities(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            Model model) {

        size = Math.min(size, 10);

        List<UserForActivModel> activities;
        int totalCount;

        if (search != null && !search.trim().isEmpty()) {
            activities = userForActivService.search(search);
            totalCount = activities.size();
            int start = page * size;
            int end = Math.min(start + size, totalCount);
            if (start < totalCount) {
                activities = activities.subList(start, end);
            } else {
                activities = List.of();
            }
            model.addAttribute("searchTerm", search);
        } else {
            activities = userForActivService.findWithPagination(page, size);
            totalCount = userForActivService.getTotalCount();
        }

        int totalPages = (int) Math.ceil((double) totalCount / size);

        model.addAttribute("activities", activities);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalCount", totalCount);

        return "user-activities";
    }

    @PostMapping("/add")
    public String addActivity(@RequestParam String activEmail,
                              @RequestParam String activPasswordHash,
                              @RequestParam String activUsername,
                              RedirectAttributes redirectAttributes) {
        try {
            if (activEmail == null || activEmail.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Email не может быть пустым");
                return "redirect:/user-activities";
            }
            if (activPasswordHash == null || activPasswordHash.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Пароль не может быть пустым");
                return "redirect:/user-activities";
            }
            if (activUsername == null || activUsername.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Имя пользователя не может быть пустым");
                return "redirect:/user-activities";
            }

            UserForActivModel user = new UserForActivModel(
                    activEmail.trim(),
                    activPasswordHash.trim(),
                    activUsername.trim()
            );
            userForActivService.addUserForActiv(user);
            redirectAttributes.addFlashAttribute("success", "Пользователь \"" + activUsername.trim() + "\" успешно добавлен");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Произошла ошибка при добавлении пользователя");
        }
        return "redirect:/user-activities";
    }

    @GetMapping("/edit/{id}")
    public String editActivity(@PathVariable int id, Model model, RedirectAttributes redirectAttributes) {
        Optional<UserForActivModel> user = userForActivService.findById(id);
        if (user.isPresent()) {
            model.addAttribute("activity", user.get());
            return "user-activities-edit";
        } else {
            redirectAttributes.addFlashAttribute("error", "Запись с ID " + id + " не найдена");
            return "redirect:/user-activities";
        }
    }

    @PostMapping("/update")
    public String updateActivity(@RequestParam int id,
                                 @RequestParam String activEmail,
                                 @RequestParam String activPasswordHash,
                                 @RequestParam String activUsername,
                                 RedirectAttributes redirectAttributes) {
        try {
            Optional<UserForActivModel> existingUser = userForActivService.findById(id);
            if (existingUser.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Запись не найдена");
                return "redirect:/user-activities";
            }

            UserForActivModel user = existingUser.get();
            user.setActivEmail(activEmail.trim());
            user.setActivPasswordHash(activPasswordHash.trim());
            user.setActivUsername(activUsername.trim());

            userForActivService.updateUserForActiv(user);
            redirectAttributes.addFlashAttribute("success", "Запись успешно обновлена");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/user-activities";
    }

    @PostMapping("/delete/{id}")
    public String deleteActivity(@PathVariable int id, RedirectAttributes redirectAttributes) {
        try {
            userForActivService.deleteUserForActiv(id);
            redirectAttributes.addFlashAttribute("success", "Запись успешно удалена");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/user-activities";
    }

    @GetMapping("/search/id")
    public String searchById(@RequestParam(required = false) Integer id,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (id == null) {
            redirectAttributes.addFlashAttribute("error", "Введите ID для поиска");
            return "redirect:/user-activities";
        }
        Optional<UserForActivModel> user = userForActivService.findById(id);
        if (user.isPresent()) {
            model.addAttribute("activities", List.of(user.get()));
            model.addAttribute("searchResult", "Результат поиска по ID: " + id);
            model.addAttribute("totalCount", 1);
            model.addAttribute("currentPage", 0);
            model.addAttribute("totalPages", 1);
            return "user-activities";
        } else {
            redirectAttributes.addFlashAttribute("error", "Запись с ID " + id + " не найдена");
            return "redirect:/user-activities";
        }
    }

    @GetMapping("/search/username")
    public String searchByUsername(@RequestParam(required = false) String username,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        if (username == null || username.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Введите имя пользователя");
            return "redirect:/user-activities";
        }
        List<UserForActivModel> users = userForActivService.searchByUsername(username);
        if (!users.isEmpty()) {
            model.addAttribute("activities", users);
            model.addAttribute("searchResult", "Результат поиска по имени: " + username);
            model.addAttribute("totalCount", users.size());
            model.addAttribute("currentPage", 0);
            model.addAttribute("totalPages", 1);
            return "user-activities";
        } else {
            redirectAttributes.addFlashAttribute("error", "Пользователь с именем " + username + " не найден");
            return "redirect:/user-activities";
        }
    }

    @GetMapping("/search/email")
    public String searchByEmail(@RequestParam(required = false) String email,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (email == null || email.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Введите email");
            return "redirect:/user-activities";
        }
        Optional<UserForActivModel> user = userForActivService.findByEmail(email);
        if (user.isPresent()) {
            model.addAttribute("activities", List.of(user.get()));
            model.addAttribute("searchResult", "Результат поиска по email: " + email);
            model.addAttribute("totalCount", 1);
            model.addAttribute("currentPage", 0);
            model.addAttribute("totalPages", 1);
            return "user-activities";
        } else {
            redirectAttributes.addFlashAttribute("error", "Пользователь с email " + email + " не найден");
            return "redirect:/user-activities";
        }
    }
}