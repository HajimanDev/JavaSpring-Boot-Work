package com.example.demo.controller;

import com.example.demo.model.PopularTrackModel;
import com.example.demo.model.TrackModel;
import com.example.demo.service.PopularTrackService;
import com.example.demo.service.TrackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/popular-tracks")
public class PopularTrackController {

    @Autowired
    private PopularTrackService popularTrackService;

    @Autowired
    private TrackService trackService;



    @GetMapping
    public String listPopularTracks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            Model model) {

        size = Math.min(size, 10);

        List<PopularTrackModel> tracks;
        int totalCount;

        if (search != null && !search.trim().isEmpty()) {
            tracks = popularTrackService.search(search);
            totalCount = tracks.size();
            int start = page * size;
            int end = Math.min(start + size, totalCount);
            if (start < totalCount) {
                tracks = tracks.subList(start, end);
            } else {
                tracks = List.of();
            }
            model.addAttribute("searchTerm", search);
        } else {
            tracks = popularTrackService.findWithPagination(page, size);
            totalCount = popularTrackService.getTotalCount();
        }

        int totalPages = (int) Math.ceil((double) totalCount / size);

        model.addAttribute("tracks", tracks);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalCount", totalCount);

        model.addAttribute("allTracks", trackService.findAll());


        String[] periods = {
                PopularTrackModel.PERIOD_WEEKLY,
                PopularTrackModel.PERIOD_MONTHLY,
                PopularTrackModel.PERIOD_YEARLY,
                PopularTrackModel.PERIOD_ALL_TIME
        };
        model.addAttribute("periods", periods);

        return "popularTrackList";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("allTracks", trackService.findAll());
        String[] periods = {
                PopularTrackModel.PERIOD_WEEKLY,
                PopularTrackModel.PERIOD_MONTHLY,
                PopularTrackModel.PERIOD_YEARLY,
                PopularTrackModel.PERIOD_ALL_TIME
        };
        model.addAttribute("periods", periods);
        return "popularTrackAdd";
    }



    @PostMapping("/add")
    public String addPopularTrack(@RequestParam Integer trackId,
                                  @RequestParam int position,
                                  @RequestParam String period,
                                  RedirectAttributes redirectAttributes) {
        try {
            if (trackId == null || trackId <= 0) {
                redirectAttributes.addFlashAttribute("error", "Трек должен быть выбран");
                return "redirect:/popular-tracks";
            }
            if (position <= 0) {
                redirectAttributes.addFlashAttribute("error", "Позиция должна быть больше 0");
                return "redirect:/popular-tracks";
            }

            TrackModel track = trackService.findById(trackId)
                    .orElseThrow(() -> new RuntimeException("Трек не найден"));

            PopularTrackModel popularTrack = new PopularTrackModel(track, position, period);
            popularTrackService.addPopularTrack(popularTrack);

            redirectAttributes.addFlashAttribute("success", "Популярный трек успешно добавлен");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Произошла ошибка при добавлении записи");
        }
        return "redirect:/popular-tracks";
    }

    @GetMapping("/edit/{id}")
    public String editPopularTrack(@PathVariable(value = "id") int id,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        Optional<PopularTrackModel> track = popularTrackService.findById(id);
        if (track.isPresent()) {
            model.addAttribute("track", track.get());
            model.addAttribute("tracks", trackService.findAll());
            String[] periods = {
                    PopularTrackModel.PERIOD_WEEKLY,
                    PopularTrackModel.PERIOD_MONTHLY,
                    PopularTrackModel.PERIOD_YEARLY,
                    PopularTrackModel.PERIOD_ALL_TIME
            };
            model.addAttribute("periods", periods);
            return "popularTrackEdit";
        } else {
            redirectAttributes.addFlashAttribute("error", "Запись с ID " + id + " не найдена");
            return "redirect:/popular-tracks";
        }
    }

    @PostMapping("/update")
    public String updatePopularTrack(@RequestParam int id,
                                     @RequestParam Integer trackId,
                                     @RequestParam int position,
                                     @RequestParam String period,
                                     RedirectAttributes redirectAttributes) {
        try {
            if (trackId == null || trackId <= 0) {
                redirectAttributes.addFlashAttribute("error", "Трек должен быть выбран");
                return "redirect:/popular-tracks";
            }
            if (position <= 0) {
                redirectAttributes.addFlashAttribute("error", "Позиция должна быть больше 0");
                return "redirect:/popular-tracks";
            }

            TrackModel track = trackService.findById(trackId)
                    .orElseThrow(() -> new RuntimeException("Трек не найден"));

            PopularTrackModel existingTrack = popularTrackService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Запись не найдена"));

            existingTrack.setTrack(track);
            existingTrack.setPosition(position);
            existingTrack.setPeriod(period);

            popularTrackService.updatePopularTrack(existingTrack);
            redirectAttributes.addFlashAttribute("success", "Запись успешно обновлена");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Произошла ошибка при обновлении записи");
        }
        return "redirect:/popular-tracks";
    }

    @PostMapping("/delete/{id}")
    public String deletePopularTrack(@PathVariable(value = "id") int id,
                                     RedirectAttributes redirectAttributes) {
        try {
            popularTrackService.deletePopularTrack(id);
            redirectAttributes.addFlashAttribute("success", "Запись успешно удалена");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Произошла ошибка при удалении записи");
        }
        return "redirect:/popular-tracks";
    }

    @GetMapping("/search/id")
    public String searchById(@RequestParam(required = false) Integer id,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (id == null) {
            redirectAttributes.addFlashAttribute("error", "Пожалуйста, введите ID для поиска");
            return "redirect:/popular-tracks";
        }
        Optional<PopularTrackModel> track = popularTrackService.findById(id);
        if (track.isPresent()) {
            model.addAttribute("tracks", List.of(track.get()));
            model.addAttribute("searchResult", "Результат поиска по ID: " + id);
            model.addAttribute("totalCount", 1);
            model.addAttribute("currentPage", 0);
            model.addAttribute("totalPages", 1);
            String[] periods = {
                    PopularTrackModel.PERIOD_WEEKLY,
                    PopularTrackModel.PERIOD_MONTHLY,
                    PopularTrackModel.PERIOD_YEARLY,
                    PopularTrackModel.PERIOD_ALL_TIME
            };
            model.addAttribute("periods", periods);
            return "popularTrackList";
        } else {
            redirectAttributes.addFlashAttribute("error", "Запись с ID " + id + " не найдена");
            return "redirect:/popular-tracks";
        }
    }

    @GetMapping("/search/track")
    public String searchByTrackId(@RequestParam(required = false) Integer trackId,
                                  @RequestParam(defaultValue = "0") int page,
                                  @RequestParam(defaultValue = "10") int size,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (trackId == null) {
            redirectAttributes.addFlashAttribute("error", "Пожалуйста, введите ID трека");
            return "redirect:/popular-tracks";
        }

        Optional<TrackModel> track = trackService.findById(trackId);
        if (track.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Трек с ID " + trackId + " не найден");
            return "redirect:/popular-tracks";
        }

        List<PopularTrackModel> tracks = popularTrackService.findByTrack(track.get());
        int totalCount = tracks.size();
        int start = page * size;
        int end = Math.min(start + size, totalCount);
        if (start < totalCount) {
            tracks = tracks.subList(start, end);
        } else {
            tracks = List.of();
        }
        int totalPages = (int) Math.ceil((double) totalCount / size);
        model.addAttribute("tracks", tracks);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("searchResult", "Результаты для трека: " + track.get().getTitle());
        String[] periods = {
                PopularTrackModel.PERIOD_WEEKLY,
                PopularTrackModel.PERIOD_MONTHLY,
                PopularTrackModel.PERIOD_YEARLY,
                PopularTrackModel.PERIOD_ALL_TIME
        };
        model.addAttribute("periods", periods);
        return "popularTrackList";
    }

    @GetMapping("/search/period")
    public String searchByPeriod(@RequestParam(required = false) String period,
                                 @RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "10") int size,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (period == null || period.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Пожалуйста, выберите период");
            return "redirect:/popular-tracks";
        }
        List<PopularTrackModel> tracks = popularTrackService.findByPeriod(period);
        int totalCount = tracks.size();
        int start = page * size;
        int end = Math.min(start + size, totalCount);
        if (start < totalCount) {
            tracks = tracks.subList(start, end);
        } else {
            tracks = List.of();
        }
        int totalPages = (int) Math.ceil((double) totalCount / size);
        model.addAttribute("tracks", tracks);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("searchResult", "Популярные треки за период: " + period);
        String[] periods = {
                PopularTrackModel.PERIOD_WEEKLY,
                PopularTrackModel.PERIOD_MONTHLY,
                PopularTrackModel.PERIOD_YEARLY,
                PopularTrackModel.PERIOD_ALL_TIME
        };
        model.addAttribute("periods", periods);
        return "popularTrackList";
    }
}