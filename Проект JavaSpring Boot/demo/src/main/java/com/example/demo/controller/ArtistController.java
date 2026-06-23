package com.example.demo.controller;

import com.example.demo.model.ArtistModel;
import com.example.demo.service.ArtistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Controller
public class ArtistController {

    @Autowired
    private ArtistService artistService;

    @GetMapping("/artists")
    public String listArtist(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            Model model) {

        size = Math.min(size, 10);

        List<ArtistModel> artists;
        int totalCount;

        if (search != null && !search.trim().isEmpty()) {
            artists = artistService.search(search);
            totalCount = artists.size();
            int start = page * size;
            int end = Math.min(start + size, totalCount);
            if (start < totalCount) {
                artists = artists.subList(start, end);
            } else {
                artists = List.of();
            }
            model.addAttribute("searchTerm", search);
        } else {
            artists = artistService.findWithPagination(page, size);
            totalCount = artistService.getTotalCount();
        }
        int totalPages = (int) Math.ceil((double) totalCount / size);

        model.addAttribute("artists", artists);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalCount", totalCount);

        return "artistList";
    }

    @PostMapping("/artists/add")
    public String addArtist(@RequestParam String name,
                            @RequestParam String realName,
                            @RequestParam String bio,
                            @RequestParam LocalDate birthDate,
                            @RequestParam(required = false) String vkUrl,
                            @RequestParam(required = false) String instagramUrl,
                            @RequestParam(required = false) String youtubeUrl,
                            @RequestParam(required = false) String telegramUrl,
                            @RequestParam(required = false) String photoUrl,
                            RedirectAttributes redirectAttributes) {
        try {
            if (name == null || name.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Псевдоним не может быть пустым");
                return "redirect:/artists";
            }
            if (realName == null || realName.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Настоящее имя не может быть пустым");
                return "redirect:/artists";
            }
            if (bio == null || bio.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Биография не может быть пустой");
                return "redirect:/artists";
            }
            if (birthDate == null) {
                redirectAttributes.addFlashAttribute("error", "Дата рождения не может быть пустой");
                return "redirect:/artists";
            }

            ArtistModel artist = new ArtistModel(
                    name.trim(), realName.trim(), bio.trim(), birthDate,
                    vkUrl != null ? vkUrl.trim() : "",
                    instagramUrl != null ? instagramUrl.trim() : "",
                    youtubeUrl != null ? youtubeUrl.trim() : "",
                    telegramUrl != null ? telegramUrl.trim() : "",
                    photoUrl != null ? photoUrl.trim() : ""
            );

            artistService.addArtist(artist);
            redirectAttributes.addFlashAttribute("success", "Исполнитель \"" + name.trim() + "\" успешно добавлен");

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Произошла ошибка при добавлении исполнителя");
        }
        return "redirect:/artists";
    }

    @GetMapping("/artists/edit/{id}")
    public String editArtist(@PathVariable(value = "id") int id, Model model, RedirectAttributes redirectAttributes){
        Optional<ArtistModel> artist = artistService.findById(id);
        if(artist.isPresent()){
            model.addAttribute("artist", artist.get());
            return "artistEdit";
        } else {
            redirectAttributes.addFlashAttribute("error", "Исполнитель с ID " + id + " не найден");
            return "redirect:/artists";
        }
    }

    @PostMapping("/artists/update")
    public String updateArtist(@RequestParam int id, @RequestParam String name,
                               @RequestParam String realName,
                               @RequestParam String bio,
                               @RequestParam LocalDate birthDate,
                               @RequestParam(required = false) String vkUrl,
                               @RequestParam(required = false) String instagramUrl,
                               @RequestParam(required = false) String youtubeUrl,
                               @RequestParam(required = false) String telegramUrl,
                               @RequestParam(required = false) String photoUrl,
                               RedirectAttributes redirectAttributes){
        try {
            if (name == null || name.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Псевдоним не может быть пустым");
                return "redirect:/artists";
            }
            if (realName == null || realName.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Настоящее имя не может быть пустым");
                return "redirect:/artists";
            }
            if (bio == null || bio.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Биография не может быть пустой");
                return "redirect:/artists";
            }
            if (birthDate == null) {
                redirectAttributes.addFlashAttribute("error", "Дата рождения не может быть пустой");
                return "redirect:/artists";
            }

            ArtistModel artist = new ArtistModel(
                    id, name.trim(), realName.trim(), bio.trim(), birthDate,
                    vkUrl != null ? vkUrl.trim() : "",
                    instagramUrl != null ? instagramUrl.trim() : "",
                    youtubeUrl != null ? youtubeUrl.trim() : "",
                    telegramUrl != null ? telegramUrl.trim() : "",
                    photoUrl != null ? photoUrl.trim() : ""
            );

            artistService.updateArtist(artist);
            redirectAttributes.addFlashAttribute("success", "Исполнитель успешно обновлен");

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Произошла ошибка при обновлении исполнителя");
        }
        return "redirect:/artists";
    }

    @PostMapping("/artists/delete/{id}")
    public String deleteArtist(@PathVariable(value = "id") int id, RedirectAttributes redirectAttributes){
        Optional<ArtistModel> artist = artistService.findById(id);
        if(artist.isPresent()){
            artistService.deleteArtist(id);
            redirectAttributes.addFlashAttribute("success", "Исполнитель успешно удален");
        } else {
            redirectAttributes.addFlashAttribute("error", "Исполнитель с ID " + id + " не найден");
        }
        return "redirect:/artists";
    }

    @GetMapping("/artists/search/id")
    public String searchById(@RequestParam(required = false) Integer id,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (id == null) {
            redirectAttributes.addFlashAttribute("error", "Пожалуйста, введите ID для поиска");
            return "redirect:/artists";
        }
        Optional<ArtistModel> artist = artistService.findById(id);
        if (artist.isPresent()) {
            model.addAttribute("artists", List.of(artist.get()));
            model.addAttribute("searchResult", "Результат поиска по ID: " + id);
            model.addAttribute("totalCount", 1);
            model.addAttribute("currentPage", 0);
            model.addAttribute("totalPages", 1);
            return "artistList";
        } else {
            redirectAttributes.addFlashAttribute("error", "Исполнитель с ID " + id + " не найден");
            return "redirect:/artists";
        }
    }

    @GetMapping("/artists/search/name")
    public String searchByName(@RequestParam(required = false) String name,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size,
                               Model model) {
        if (name == null || name.trim().isEmpty()) {
            return listArtist(page, size, null, model);
        }
        return listArtist(page, size, name, model);
    }
}