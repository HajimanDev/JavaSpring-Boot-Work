package com.example.demo.controller;

import com.example.demo.model.UserActivityModel;
import com.example.demo.model.UserForActivModel;
import com.example.demo.model.TrackModel;
import com.example.demo.service.UserActivityService;
import com.example.demo.service.UserForActivService;
import com.example.demo.service.TrackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/user-activities-log")
public class UserActivitiesLogController {

    @Autowired
    private UserActivityService userActivityService;

    @Autowired
    private UserForActivService userForActivService;

    @Autowired
    private TrackService trackService;

    @GetMapping
    public String listLogs(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            Model model) {

        size = Math.min(size, 10);

        List<UserActivityModel> activities;
        int totalCount;

        if (search != null && !search.trim().isEmpty()) {
            activities = userActivityService.search(search);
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
            activities = userActivityService.findWithPagination(page, size);
            totalCount = userActivityService.getTotalCount();
        }

        int totalPages = (int) Math.ceil((double) totalCount / size);

        model.addAttribute("activities", activities);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalCount", totalCount);

        return "user-activities-log";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("users", userForActivService.findAll());
        model.addAttribute("tracks", trackService.findAll());
        return "user-activities-log-add";
    }

    @PostMapping("/add")
    public String addLog(@RequestParam int userId,
                         @RequestParam int trackId,
                         @RequestParam double listenedSeconds,
                         RedirectAttributes redirectAttributes) {
        try {
            UserForActivModel user = userForActivService.findById(userId)
                    .orElseThrow(() -> new RuntimeException("Пользователь с ID " + userId + " не найден в таблице user_for_activ"));

            TrackModel track = trackService.findById(trackId)
                    .orElseThrow(() -> new RuntimeException("Трек с ID " + trackId + " не найден"));

            UserActivityModel activity = new UserActivityModel();
            activity.setUserForActiv(user);
            activity.setTrack(track);
            activity.setListenedSeconds(listenedSeconds);
            activity.setListenedAt(LocalDateTime.now());

            userActivityService.addUserActivity(activity);

            redirectAttributes.addFlashAttribute("success", "Запись о прослушивании добавлена");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
        }
        return "redirect:/user-activities-log";
    }

    @GetMapping("/edit/{id}")
    public String editLog(@PathVariable int id, Model model, RedirectAttributes redirectAttributes) {
        Optional<UserActivityModel> activity = userActivityService.findById(id);
        if (activity.isPresent()) {
            model.addAttribute("activity", activity.get());
            model.addAttribute("users", userForActivService.findAll());
            model.addAttribute("tracks", trackService.findAll());
            return "user-activities-log-edit";
        } else {
            redirectAttributes.addFlashAttribute("error", "Запись с ID " + id + " не найдена");
            return "redirect:/user-activities-log";
        }
    }

    @PostMapping("/update")
    public String updateLog(@RequestParam int id,
                            @RequestParam int userId,
                            @RequestParam int trackId,
                            @RequestParam double listenedSeconds,
                            RedirectAttributes redirectAttributes) {
        try {
            Optional<UserActivityModel> existingActivity = userActivityService.findById(id);
            if (existingActivity.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Запись не найдена");
                return "redirect:/user-activities-log";
            }

            UserForActivModel user = userForActivService.findById(userId)
                    .orElseThrow(() -> new RuntimeException("Пользователь не найден"));
            TrackModel track = trackService.findById(trackId)
                    .orElseThrow(() -> new RuntimeException("Трек не найден"));

            UserActivityModel activity = existingActivity.get();
            activity.setUserForActiv(user);
            activity.setTrack(track);
            activity.setListenedSeconds(listenedSeconds);

            userActivityService.updateUserActivity(activity);
            redirectAttributes.addFlashAttribute("success", "Запись успешно обновлена");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/user-activities-log";
    }

    @PostMapping("/delete/{id}")
    public String deleteLog(@PathVariable int id, RedirectAttributes redirectAttributes) {
        try {
            userActivityService.deleteUserActivity(id);
            redirectAttributes.addFlashAttribute("success", "Запись успешно удалена");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/user-activities-log";
    }

    @GetMapping("/search/id")
    public String searchById(@RequestParam(required = false) Integer id,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (id == null) {
            redirectAttributes.addFlashAttribute("error", "Введите ID для поиска");
            return "redirect:/user-activities-log";
        }
        Optional<UserActivityModel> activity = userActivityService.findById(id);
        if (activity.isPresent()) {
            model.addAttribute("activities", List.of(activity.get()));
            model.addAttribute("searchResult", "Результат поиска по ID: " + id);
            model.addAttribute("totalCount", 1);
            model.addAttribute("currentPage", 0);
            model.addAttribute("totalPages", 1);
            return "user-activities-log";
        } else {
            redirectAttributes.addFlashAttribute("error", "Запись с ID " + id + " не найдена");
            return "redirect:/user-activities-log";
        }
    }

    @GetMapping("/search/user")
    public String searchByUser(@RequestParam(required = false) Integer userId,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (userId == null) {
            redirectAttributes.addFlashAttribute("error", "Введите ID пользователя");
            return "redirect:/user-activities-log";
        }
        List<UserActivityModel> activities = userActivityService.findByUserId(userId);
        if (!activities.isEmpty()) {
            model.addAttribute("activities", activities);
            model.addAttribute("searchResult", "Активность пользователя ID: " + userId);
            model.addAttribute("totalCount", activities.size());
            model.addAttribute("currentPage", 0);
            model.addAttribute("totalPages", 1);
            return "user-activities-log";
        } else {
            redirectAttributes.addFlashAttribute("error", "Активность для пользователя ID " + userId + " не найдена");
            return "redirect:/user-activities-log";
        }
    }

    @GetMapping("/search/track")
    public String searchByTrack(@RequestParam(required = false) Integer trackId,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (trackId == null) {
            redirectAttributes.addFlashAttribute("error", "Введите ID трека");
            return "redirect:/user-activities-log";
        }
        List<UserActivityModel> activities = userActivityService.findByTrackId(trackId);
        if (!activities.isEmpty()) {
            model.addAttribute("activities", activities);
            model.addAttribute("searchResult", "Прослушивания трека ID: " + trackId);
            model.addAttribute("totalCount", activities.size());
            model.addAttribute("currentPage", 0);
            model.addAttribute("totalPages", 1);
            return "user-activities-log";
        } else {
            redirectAttributes.addFlashAttribute("error", "Прослушивания для трека ID " + trackId + " не найдены");
            return "redirect:/user-activities-log";
        }
    }
}