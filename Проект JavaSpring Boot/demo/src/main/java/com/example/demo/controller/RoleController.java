package com.example.demo.controller;

import com.example.demo.model.RoleModel;
import com.example.demo.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/roles")
public class RoleController {

    @Autowired
    private RoleService roleService;

    @GetMapping
    public String listRoles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            Model model) {

        size = Math.min(size, 10);

        List<RoleModel> roles;
        int totalCount;

        if (search != null && !search.trim().isEmpty()) {
            roles = roleService.search(search);
            totalCount = roles.size();
            int start = page * size;
            int end = Math.min(start + size, totalCount);
            if (start < totalCount) {
                roles = roles.subList(start, end);
            } else {
                roles = List.of();
            }
            model.addAttribute("searchTerm", search);
        } else {
            roles = roleService.findWithPagination(page, size);
            totalCount = roleService.getTotalCount();
        }

        int totalPages = (int) Math.ceil((double) totalCount / size);

        model.addAttribute("roles", roles);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalCount", totalCount);

        return "roleList";
    }

    @PostMapping("/add")
    public String addRole(@RequestParam String name,
                          RedirectAttributes redirectAttributes) {
        try {
            if (name == null || name.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Название роли не может быть пустым");
                return "redirect:/roles";
            }
            RoleModel role = new RoleModel(name.trim().toUpperCase());
            roleService.addRole(role);
            redirectAttributes.addFlashAttribute("success", "Роль \"" + name.trim() + "\" успешно добавлена");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Произошла ошибка при добавлении роли");
        }
        return "redirect:/roles";
    }

    @GetMapping("/edit/{id}")
    public String editRole(@PathVariable(value = "id") int id,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        Optional<RoleModel> role = roleService.findById(id);
        if (role.isPresent()) {
            model.addAttribute("role", role.get());
            return "roleEdit";
        } else {
            redirectAttributes.addFlashAttribute("error", "Роль с ID " + id + " не найдена");
            return "redirect:/roles";
        }
    }

    @PostMapping("/update")
    public String updateRole(@RequestParam int id,
                             @RequestParam String name,
                             RedirectAttributes redirectAttributes) {
        try {
            if (name == null || name.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Название роли не может быть пустым");
                return "redirect:/roles";
            }
            RoleModel role = new RoleModel(id, name.trim().toUpperCase());
            roleService.updateRole(role);
            redirectAttributes.addFlashAttribute("success", "Роль успешно обновлена");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Произошла ошибка при обновлении роли");
        }
        return "redirect:/roles";
    }

    @PostMapping("/delete/{id}")
    public String deleteRole(@PathVariable(value = "id") int id,
                             RedirectAttributes redirectAttributes) {
        try {
            roleService.deleteRole(id);
            redirectAttributes.addFlashAttribute("success", "Роль успешно удалена");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Произошла ошибка при удалении роли");
        }
        return "redirect:/roles";
    }

    @GetMapping("/search/id")
    public String searchById(@RequestParam(required = false) Integer id,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (id == null) {
            redirectAttributes.addFlashAttribute("error", "Пожалуйста, введите ID для поиска");
            return "redirect:/roles";
        }
        Optional<RoleModel> role = roleService.findById(id);
        if (role.isPresent()) {
            model.addAttribute("roles", List.of(role.get()));
            model.addAttribute("searchResult", "Результат поиска по ID: " + id);
            model.addAttribute("totalCount", 1);
            model.addAttribute("currentPage", 0);
            model.addAttribute("totalPages", 1);
            return "roleList";
        } else {
            redirectAttributes.addFlashAttribute("error", "Роль с ID " + id + " не найдена");
            return "redirect:/roles";
        }
    }

    @GetMapping("/search/name")
    public String searchByName(@RequestParam(required = false) String name,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size,
                               Model model) {
        if (name == null || name.trim().isEmpty()) {
            return listRoles(page, size, null, model);
        }
        return listRoles(page, size, name, model);
    }
}