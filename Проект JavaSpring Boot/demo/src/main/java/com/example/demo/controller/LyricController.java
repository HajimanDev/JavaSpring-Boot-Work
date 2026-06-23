package com.example.demo.controller;

import com.example.demo.model.LyricModel;
import com.example.demo.service.LyricService;
import com.example.demo.service.TrackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/lyrics")
public class LyricController {

    @Autowired
    private LyricService lyricService;

    @Autowired
    private TrackService trackService;

    @GetMapping
    public String listLyrics(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            Model model) {

        size = Math.min(size, 10);

        List<LyricModel> lyrics;
        int totalCount;

        if (search != null && !search.trim().isEmpty()) {
            lyrics = lyricService.search(search);
            totalCount = lyrics.size();
            int start = page * size;
            int end = Math.min(start + size, totalCount);
            if (start < totalCount) {
                lyrics = lyrics.subList(start, end);
            } else {
                lyrics = List.of();
            }
            model.addAttribute("searchTerm", search);
        } else {
            lyrics = lyricService.findWithPagination(page, size);
            totalCount = lyricService.getTotalCount();
        }

        int totalPages = (int) Math.ceil((double) totalCount / size);

        model.addAttribute("lyrics", lyrics);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalCount", totalCount);

        return "lyricList";
    }

    @PostMapping("/add")
    public String addLyric(@RequestParam String nameText,
                           @RequestParam String text,
                           @RequestParam String language,
                           @RequestParam String artistName,
                           RedirectAttributes redirectAttributes) {
        try {
            if (nameText == null || nameText.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Название текста не может быть пустым");
                return "redirect:/lyrics";
            }
            if (text == null || text.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Текст не может быть пустым");
                return "redirect:/lyrics";
            }
            if (artistName == null || artistName.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Имя артиста не может быть пустым");
                return "redirect:/lyrics";
            }



            LyricModel lyric = new LyricModel(nameText.trim(), text.trim(), language != null ? language.trim() : "", artistName.trim());
            lyricService.addLyric(lyric);
            redirectAttributes.addFlashAttribute("success", "Текст \"" + nameText.trim() + "\" успешно добавлен");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Произошла ошибка при добавлении текста");
        }
        return "redirect:/lyrics";
    }

    @GetMapping("/edit/{id}")
    public String editLyric(@PathVariable(value = "id") int id,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        Optional<LyricModel> lyric = lyricService.findById(id);
        if (lyric.isPresent()) {
            model.addAttribute("lyric", lyric.get());
            return "lyricEdit";
        } else {
            redirectAttributes.addFlashAttribute("error", "Текст с ID " + id + " не найден");
            return "redirect:/lyrics";
        }
    }

    @PostMapping("/update")
    public String updateLyric(@RequestParam int id,
                              @RequestParam String nameText,
                              @RequestParam String text,
                              @RequestParam String language,
                              @RequestParam String artistName,
                              RedirectAttributes redirectAttributes) {
        try {
            if (nameText == null || nameText.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Название текста не может быть пустым");
                return "redirect:/lyrics";
            }
            if (text == null || text.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Текст не может быть пустым");
                return "redirect:/lyrics";
            }
            if (artistName == null || artistName.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Имя артиста не может быть пустым");
                return "redirect:/lyrics";
            }
            LyricModel lyric = new LyricModel(id, nameText.trim(), text.trim(), language != null ? language.trim() : "", artistName.trim());
            lyricService.updateLyric(lyric);
            redirectAttributes.addFlashAttribute("success", "Текст успешно обновлен");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Произошла ошибка при обновлении текста");
        }
        return "redirect:/lyrics";
    }

    @PostMapping("/delete/{id}")
    public String deleteLyric(@PathVariable(value = "id") int id,
                              RedirectAttributes redirectAttributes) {
        try {
            lyricService.deleteLyric(id);
            redirectAttributes.addFlashAttribute("success", "Текст успешно удален");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Произошла ошибка при удалении текста");
        }
        return "redirect:/lyrics";
    }

    @GetMapping("/search/id")
    public String searchById(@RequestParam(required = false) Integer id,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (id == null) {
            redirectAttributes.addFlashAttribute("error", "Пожалуйста, введите ID для поиска");
            return "redirect:/lyrics";
        }
        Optional<LyricModel> lyric = lyricService.findById(id);
        if (lyric.isPresent()) {
            model.addAttribute("lyrics", List.of(lyric.get()));
            model.addAttribute("searchResult", "Результат поиска по ID: " + id);
            model.addAttribute("totalCount", 1);
            model.addAttribute("currentPage", 0);
            model.addAttribute("totalPages", 1);
            return "lyricList";
        } else {
            redirectAttributes.addFlashAttribute("error", "Текст с ID " + id + " не найден");
            return "redirect:/lyrics";
        }
    }

    @GetMapping("/search/name")
    public String searchByName(@RequestParam(required = false) String name,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size,
                               Model model) {
        if (name == null || name.trim().isEmpty()) {
            return listLyrics(page, size, null, model);
        }
        return listLyrics(page, size, name, model);
    }

    @GetMapping("/search/artist")
    public String searchByArtist(@RequestParam(required = false) String artistName,
                                 @RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "10") int size,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (artistName == null || artistName.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Пожалуйста, введите имя артиста для поиска");
            return "redirect:/lyrics";
        }
        List<LyricModel> lyrics = lyricService.findByArtist(artistName.trim());
        int totalCount = lyrics.size();
        int start = page * size;
        int end = Math.min(start + size, totalCount);
        if (start < totalCount) {
            lyrics = lyrics.subList(start, end);
        } else {
            lyrics = List.of();
        }
        int totalPages = (int) Math.ceil((double) totalCount / size);
        model.addAttribute("lyrics", lyrics);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("searchResult", "Тексты артиста: " + artistName);
        return "lyricList";
    }

    @GetMapping("/search/language")
    public String searchByLanguage(@RequestParam(required = false) String language,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        if (language == null || language.trim().isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Пожалуйста, введите язык для поиска");
            return "redirect:/lyrics";
        }
        List<LyricModel> lyrics = lyricService.findByLanguage(language.trim());
        int totalCount = lyrics.size();
        int start = page * size;
        int end = Math.min(start + size, totalCount);
        if (start < totalCount) {
            lyrics = lyrics.subList(start, end);
        } else {
            lyrics = List.of();
        }
        int totalPages = (int) Math.ceil((double) totalCount / size);
        model.addAttribute("lyrics", lyrics);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("searchResult", "Тексты на языке: " + language);
        return "lyricList";
    }
}