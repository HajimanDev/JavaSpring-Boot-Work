package com.example.demo.controller;

import com.example.demo.model.UserForActivModel;
import com.example.demo.service.UserForActivService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/user-for-activ")
public class UserForActivController {

    @Autowired
    private UserForActivService userForActivService;

    @GetMapping
    public String listUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            Model model) {

        size = Math.min(size, 10);

        List<UserForActivModel> users;
        int totalCount;

        if (search != null && !search.trim().isEmpty()) {
            users = userForActivService.search(search);
            totalCount = users.size();
            int start = page * size;
            int end = Math.min(start + size, totalCount);
            if (start < totalCount) {
                users = users.subList(start, end);
            } else {
                users = List.of();
            }
            model.addAttribute("searchTerm", search);
        } else {
            users = userForActivService.findWithPagination(page, size);
            totalCount = userForActivService.getTotalCount();
        }

        int totalPages = (int) Math.ceil((double) totalCount / size);

        model.addAttribute("users", users);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalCount", totalCount);

        return "userForActivList";
    }

    @GetMapping("/add")
    public String showAddForm() {
        return "userForActivAdd";
    }

    @PostMapping("/add")
    public String addUser(@RequestParam String activEmail,
                          @RequestParam String activPasswordHash,
                          @RequestParam String activUsername,
                          RedirectAttributes redirectAttributes) {
        try {
            if (activEmail == null || activEmail.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Email не может быть пустым");
                return "redirect:/user-for-activ";
            }
            if (activPasswordHash == null || activPasswordHash.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Пароль не может быть пустым");
                return "redirect:/user-for-activ";
            }
            if (activUsername == null || activUsername.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Имя пользователя не может быть пустым");
                return "redirect:/user-for-activ";
            }

            UserForActivModel user = new UserForActivModel(
                    activEmail.trim(),
                    activPasswordHash.trim(),
                    activUsername.trim(),
                    new ArrayList<>()
            );

            userForActivService.addUserForActiv(user);
            redirectAttributes.addFlashAttribute("success", "Пользователь \"" + activUsername.trim() + "\" успешно добавлен");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Произошла ошибка при добавлении пользователя");
        }
        return "redirect:/user-for-activ";
    }

    @GetMapping("/edit/{id}")
    public String editUser(@PathVariable(value = "id") int id,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        Optional<UserForActivModel> user = userForActivService.findById(id);
        if (user.isPresent()) {
            model.addAttribute("user", user.get());
            return "userForActivEdit";
        } else {
            redirectAttributes.addFlashAttribute("error", "Пользователь с ID " + id + " не найден");
            return "redirect:/user-for-activ";
        }
    }

    @PostMapping("/update")
    public String updateUser(@RequestParam int id,
                             @RequestParam String activEmail,
                             @RequestParam String activPasswordHash,
                             @RequestParam String activUsername,
                             RedirectAttributes redirectAttributes) {
        try {
            if (activEmail == null || activEmail.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Email не может быть пустым");
                return "redirect:/user-for-activ";
            }
            if (activUsername == null || activUsername.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Имя пользователя не может быть пустым");
                return "redirect:/user-for-activ";
            }

            UserForActivModel existingUser = userForActivService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

            UserForActivModel user = new UserForActivModel(
                    id,
                    activEmail.trim(),
                    activPasswordHash.trim(),
                    activUsername.trim(),
                    existingUser.getUserActivity(),
                    null,
                    null
            );

            userForActivService.updateUserForActiv(user);
            redirectAttributes.addFlashAttribute("success", "Пользователь успешно обновлен");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Произошла ошибка при обновлении пользователя");
        }
        return "redirect:/user-for-activ";
    }

    @PostMapping("/delete/{id}")
    public String deleteUser(@PathVariable(value = "id") int id,
                             RedirectAttributes redirectAttributes) {
        try {
            userForActivService.deleteUserForActiv(id);
            redirectAttributes.addFlashAttribute("success", "Пользователь успешно удален");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Произошла ошибка при удалении пользователя");
        }
        return "redirect:/user-for-activ";
    }

    @PostMapping("/update-login/{id}")
    public String updateLastLogin(@PathVariable(value = "id") int id,
                                  RedirectAttributes redirectAttributes) {
        try {
            userForActivService.updateLastLogin(id);
            redirectAttributes.addFlashAttribute("success", "Время последнего входа обновлено");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка при обновлении времени входа");
        }
        return "redirect:/user-for-activ";
    }

    @GetMapping("/search/id")
    public String searchById(@RequestParam(required = false) Integer id,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (id == null) {
            redirectAttributes.addFlashAttribute("error", "Пожалуйста, введите ID для поиска");
            return "redirect:/user-for-activ";
        }
        Optional<UserForActivModel> user = userForActivService.findById(id);
        if (user.isPresent()) {
            model.addAttribute("users", List.of(user.get()));
            model.addAttribute("searchResult", "Результат поиска по ID: " + id);
            model.addAttribute("totalCount", 1);
            model.addAttribute("currentPage", 0);
            model.addAttribute("totalPages", 1);
            return "userForActivList";
        } else {
            redirectAttributes.addFlashAttribute("error", "Пользователь с ID " + id + " не найден");
            return "redirect:/user-for-activ";
        }
    }

    @GetMapping("/search/username")
    public String searchByUsername(@RequestParam(required = false) String username,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   Model model) {
        if (username == null || username.trim().isEmpty()) {
            return listUsers(page, size, null, model);
        }
        return listUsers(page, size, username, model);
    }

    @GetMapping("/search/email")
    public String searchByEmail(@RequestParam(required = false) String email,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (email == null || email.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Пожалуйста, введите email для поиска");
            return "redirect:/user-for-activ";
        }
        Optional<UserForActivModel> user = userForActivService.findByEmail(email.trim());
        if (user.isPresent()) {
            model.addAttribute("users", List.of(user.get()));
            model.addAttribute("searchResult", "Результат поиска по email: " + email);
            model.addAttribute("totalCount", 1);
            model.addAttribute("currentPage", 0);
            model.addAttribute("totalPages", 1);
            return "userForActivList";
        } else {
            redirectAttributes.addFlashAttribute("error", "Пользователь с email " + email + " не найден");
            return "redirect:/user-for-activ";
        }
    }
}