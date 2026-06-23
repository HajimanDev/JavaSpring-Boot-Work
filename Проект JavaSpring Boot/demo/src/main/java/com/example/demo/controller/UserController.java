package com.example.demo.controller;

import com.example.demo.model.Role;
import com.example.demo.model.UserModel;
import com.example.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public String listUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            Model model) {

        size = Math.min(size, 10);

        List<UserModel> users;
        int totalCount;

        if (search != null && !search.trim().isEmpty()) {
            users = userService.search(search);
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
            users = userService.findWithPagination(page, size);
            totalCount = userService.getTotalCount();
        }

        int totalPages = (int) Math.ceil((double) totalCount / size);

        model.addAttribute("users", users);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("roles", Role.values());

        return "userList";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("roles", Role.values());
        return "userAdd";
    }

    @PostMapping("/add")
    public String addUser(@RequestParam String userName,
                          @RequestParam String email,
                          @RequestParam String passwordHash,
                          @RequestParam(required = false) String avatarUrl,
                          @RequestParam(defaultValue = "USER") Role role,
                          RedirectAttributes redirectAttributes) {
        try {
            if (userName == null || userName.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Имя пользователя не может быть пустым");
                return "redirect:/users";
            }
            if (email == null || email.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Email не может быть пустым");
                return "redirect:/users";
            }
            if (passwordHash == null || passwordHash.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Пароль не может быть пустым");
                return "redirect:/users";
            }

            UserModel user = new UserModel(
                    email.trim(),
                    passwordHash.trim(),
                    userName.trim(),
                    avatarUrl != null ? avatarUrl.trim() : "",
                    role
            );

            userService.addUser(user);
            redirectAttributes.addFlashAttribute("success", "Пользователь \"" + userName.trim() + "\" успешно добавлен");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Произошла ошибка при добавлении пользователя");
        }
        return "redirect:/users";
    }

    @GetMapping("/edit/{id}")
    public String editUser(@PathVariable(value = "id") int id,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        Optional<UserModel> user = userService.findById(id);
        if (user.isPresent()) {
            model.addAttribute("user", user.get());
            model.addAttribute("roles", Role.values());
            return "userEdit";
        } else {
            redirectAttributes.addFlashAttribute("error", "Пользователь с ID " + id + " не найден");
            return "redirect:/users";
        }
    }

    @PostMapping("/update")
    public String updateUser(@RequestParam int id,
                             @RequestParam String userName,
                             @RequestParam String email,
                             @RequestParam(required = false) String avatarUrl,
                             @RequestParam Role role,
                             RedirectAttributes redirectAttributes) {
        try {
            if (userName == null || userName.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Имя пользователя не может быть пустым");
                return "redirect:/users";
            }
            if (email == null || email.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Email не может быть пустым");
                return "redirect:/users";
            }

            Optional<UserModel> existingUser = userService.findById(id);
            if (existingUser.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Пользователь не найден");
                return "redirect:/users";
            }

            UserModel user = existingUser.get();
            user.setUserName(userName.trim());
            user.setEmail(email.trim());
            user.setAvatarUrl(avatarUrl != null ? avatarUrl.trim() : "");
            user.setRole(role);

            userService.updateUser(user);
            redirectAttributes.addFlashAttribute("success", "Пользователь успешно обновлен");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Произошла ошибка при обновлении пользователя");
        }
        return "redirect:/users";
    }

    @PostMapping("/delete/{id}")
    public String deleteUser(@PathVariable(value = "id") int id,
                             RedirectAttributes redirectAttributes) {
        try {
            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("success", "Пользователь успешно удален");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Произошла ошибка при удалении пользователя");
        }
        return "redirect:/users";
    }

    @GetMapping("/search/id")
    public String searchById(@RequestParam(required = false) Integer id,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (id == null) {
            redirectAttributes.addFlashAttribute("error", "Пожалуйста, введите ID для поиска");
            return "redirect:/users";
        }
        Optional<UserModel> user = userService.findById(id);
        if (user.isPresent()) {
            model.addAttribute("users", List.of(user.get()));
            model.addAttribute("searchResult", "Результат поиска по ID: " + id);
            model.addAttribute("totalCount", 1);
            model.addAttribute("currentPage", 0);
            model.addAttribute("totalPages", 1);
            model.addAttribute("roles", Role.values());
            return "userList";
        } else {
            redirectAttributes.addFlashAttribute("error", "Пользователь с ID " + id + " не найден");
            return "redirect:/users";
        }
    }

    @GetMapping("/search/name")
    public String searchByName(@RequestParam(required = false) String name,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size,
                               Model model) {
        if (name == null || name.trim().isEmpty()) {
            return listUsers(page, size, null, model);
        }
        return listUsers(page, size, name, model);
    }

    @GetMapping("/search/email")
    public String searchByEmail(@RequestParam(required = false) String email,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (email == null || email.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Пожалуйста, введите email для поиска");
            return "redirect:/users";
        }
        Optional<UserModel> user = userService.findByEmail(email.trim());
        if (user.isPresent()) {
            model.addAttribute("users", List.of(user.get()));
            model.addAttribute("searchResult", "Результат поиска по email: " + email);
            model.addAttribute("totalCount", 1);
            model.addAttribute("currentPage", 0);
            model.addAttribute("totalPages", 1);
            model.addAttribute("roles", Role.values());
            return "userList";
        } else {
            redirectAttributes.addFlashAttribute("error", "Пользователь с email " + email + " не найден");
            return "redirect:/users";
        }
    }

    @GetMapping("/search/role")
    public String searchByRole(@RequestParam(required = false) Role role,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size,
                               Model model) {
        if (role == null) {
            return listUsers(page, size, null, model);
        }
        List<UserModel> users = userService.findByRole(role);
        int totalCount = users.size();
        int start = page * size;
        int end = Math.min(start + size, totalCount);
        if (start < totalCount) {
            users = users.subList(start, end);
        } else {
            users = List.of();
        }
        int totalPages = (int) Math.ceil((double) totalCount / size);
        model.addAttribute("users", users);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("roles", Role.values());
        model.addAttribute("searchResult", "Пользователи с ролью: " + role.name());
        return "userList";
    }
}