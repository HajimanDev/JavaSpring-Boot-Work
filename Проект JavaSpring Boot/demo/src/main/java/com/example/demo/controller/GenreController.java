package com.example.demo.controller;

import com.example.demo.model.GenreModel;
import com.example.demo.service.GenreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;
import java.util.Optional;

@Controller
public class GenreController {

    @Autowired
    private GenreService genreService;

    @GetMapping("/genres")
    public String listGenres(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            Model model) {

        size = Math.min(size, 10);

        List<GenreModel> genres;
        int totalCount;

        if (search != null && !search.trim().isEmpty()) {
            genres = genreService.searchByName(search);
            totalCount = genres.size();
            int start = page * size;
            int end = Math.min(start + size, totalCount);
            if (start < totalCount) {
                genres = genres.subList(start, end);
            } else {
                genres = List.of();
            }
            model.addAttribute("searchTerm", search);
        } else {
            genres = genreService.findWithPagination(page, size);
            totalCount = genreService.getTotalCount();
        }
        int totalPages = (int) Math.ceil((double) totalCount / size);

        model.addAttribute("genres", genres);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalCount", totalCount);

        return "genreList";
    }

    @PostMapping("/genres/add")
    public String addGenre(@RequestParam String name,
                           RedirectAttributes redirectAttributes) {
        try {
            if (name == null || name.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Название жанра не может быть пустым");
                return "redirect:/genres";
            }
            GenreModel genre = new GenreModel(name.trim());
            genreService.addGenre(genre);
            redirectAttributes.addFlashAttribute("success", "Жанр \"" + name.trim() + "\" успешно добавлен");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Произошла ошибка при добавлении жанра");
        }
        return "redirect:/genres";
    }

    @GetMapping("/genres/edit/{id}")
    public String editGenre(@PathVariable(value = "id") int id, Model model, RedirectAttributes redirectAttributes){
        Optional<GenreModel> genre = genreService.findById(id);
        if(genre.isPresent()){
            model.addAttribute("genre", genre.get());
            return "genreEdit";
        } else {
            redirectAttributes.addFlashAttribute("error", "Жанр с ID " + id + " не найден");
            return "redirect:/genres";
        }
    }

    @PostMapping("/genres/update")
    public String updateGenre(@RequestParam int id, @RequestParam String name, RedirectAttributes redirectAttributes){
        try {
            if (name == null || name.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Название жанра не может быть пустым");
                return "redirect:/genres";
            }
            GenreModel genre = new GenreModel(id, name.trim());
            genreService.updateGenre(genre);
            redirectAttributes.addFlashAttribute("success", "Жанр успешно обновлен");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Произошла ошибка при обновлении жанра");
        }
        return "redirect:/genres";
    }

    @PostMapping("/genres/delete/{id}")
    public String deleteGenre(@PathVariable(value = "id") int id, RedirectAttributes redirectAttributes){
        Optional<GenreModel> genre = genreService.findById(id);
        if(genre.isPresent()){
            genreService.deleteGenre(id);
            redirectAttributes.addFlashAttribute("success", "Жанр успешно удален");
        } else {
            redirectAttributes.addFlashAttribute("error", "Жанр с ID " + id + " не найден");
        }
        return "redirect:/genres";
    }

    @GetMapping("/genres/search/id")
    public String searchById(@RequestParam(required = false) Integer id,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (id == null) {
            redirectAttributes.addFlashAttribute("error", "Пожалуйста, введите ID для поиска");
            return "redirect:/genres";
        }
        Optional<GenreModel> genre = genreService.findById(id);
        if (genre.isPresent()) {
            model.addAttribute("genres", List.of(genre.get()));
            model.addAttribute("searchResult", "Результат поиска по ID: " + id);
            model.addAttribute("totalCount", 1);
            model.addAttribute("currentPage", 0);
            model.addAttribute("totalPages", 1);
            return "genreList";
        } else {
            redirectAttributes.addFlashAttribute("error", "Жанр с ID " + id + " не найден");
            return "redirect:/genres";
        }
    }

    @GetMapping("/genres/search/name")
    public String searchByName(@RequestParam(required = false) String name,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size,
                               Model model) {
        if (name == null || name.trim().isEmpty()) {
            return listGenres(page, size, null, model);
        }
        return listGenres(page, size, name, model);
    }
}