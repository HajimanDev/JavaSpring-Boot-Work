package com.example.demo.controller;

import com.example.demo.model.TrackModel;
import com.example.demo.model.LyricModel;
import com.example.demo.model.ArtistModel;
import com.example.demo.model.GenreModel;
import com.example.demo.service.TrackService;
import com.example.demo.service.LyricService;
import com.example.demo.service.ArtistService;
import com.example.demo.service.GenreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/tracks")
public class TrackController {

    @Autowired
    private TrackService trackService;

    @Autowired
    private LyricService lyricService;

    @Autowired
    private ArtistService artistService;

    @Autowired
    private GenreService genreService;

    @GetMapping
    public String listTracks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            Model model) {

        size = Math.min(size, 10);

        List<TrackModel> tracks;
        int totalCount;

        if (search != null && !search.trim().isEmpty()) {
            tracks = trackService.search(search);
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
            tracks = trackService.findWithPagination(page, size);
            totalCount = trackService.getTotalCount();
        }

        int totalPages = (int) Math.ceil((double) totalCount / size);

        model.addAttribute("tracks", tracks);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalCount", totalCount);

        model.addAttribute("lyrics", lyricService.findAll());
        model.addAttribute("artists", artistService.findAll());
        model.addAttribute("genres", genreService.findAll());

        return "trackList";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("lyrics", lyricService.findAll());
        model.addAttribute("artists", artistService.findAll());
        model.addAttribute("genres", genreService.findAll());
        return "trackAdd";
    }

    @PostMapping("/add")
    public String addTrack(@RequestParam String title,
                           @RequestParam double duration,
                           @RequestParam(required = false) String audioUrl,
                           @RequestParam(required = false) String coverUrl,
                           @RequestParam(required = false) Integer lyricId,
                           @RequestParam(required = false) LocalDate releaseDate,
                           @RequestParam(required = false) List<Integer> artistIds,
                           @RequestParam(required = false) List<Integer> genreIds,
                           RedirectAttributes redirectAttributes) {
        try {
            if (title == null || title.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Название трека не может быть пустым");
                return "redirect:/tracks";
            }
            if (duration <= 0) {
                redirectAttributes.addFlashAttribute("error", "Длительность трека должна быть больше 0");
                return "redirect:/tracks";
            }

            LyricModel lyric = null;
            if (lyricId != null && lyricId > 0) {
                Optional<LyricModel> lyricOpt = lyricService.findById(lyricId);
                if (lyricOpt.isPresent()) {
                    lyric = lyricOpt.get();
                }
            }

            TrackModel track = new TrackModel();
            track.setTitle(title.trim());
            track.setDuration(duration);
            track.setAudioUrl(audioUrl != null && !audioUrl.trim().isEmpty() ? audioUrl.trim() : "");
            track.setCoverUrl(coverUrl != null && !coverUrl.trim().isEmpty() ? coverUrl.trim() : "");
            track.setLyric(lyric);
            track.setReleaseDate(releaseDate != null ? releaseDate : LocalDate.now());

            TrackModel savedTrack = trackService.addTrack(track);

            if (artistIds != null && !artistIds.isEmpty()) {
                List<ArtistModel> artists = artistService.findAllById(artistIds);
                savedTrack.getArtists().addAll(artists);
            }

            if (genreIds != null && !genreIds.isEmpty()) {
                List<GenreModel> genres = genreService.findAllById(genreIds);
                savedTrack.getGenres().addAll(genres);
            }

            if ((artistIds != null && !artistIds.isEmpty()) || (genreIds != null && !genreIds.isEmpty())) {
                trackService.updateTrack(savedTrack);
            }

            redirectAttributes.addFlashAttribute("success", "Трек \"" + title.trim() + "\" успешно добавлен");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Произошла ошибка при добавлении трека: " + e.getMessage());
        }
        return "redirect:/tracks";
    }

    @GetMapping("/edit/{id}")
    public String editTrack(@PathVariable(value = "id") int id,
                            Model model,
                            RedirectAttributes redirectAttributes) {
        Optional<TrackModel> track = trackService.findById(id);
        if (track.isPresent()) {
            model.addAttribute("track", track.get());
            model.addAttribute("lyrics", lyricService.findAll());
            model.addAttribute("artists", artistService.findAll());
            model.addAttribute("genres", genreService.findAll());
            return "trackEdit";
        } else {
            redirectAttributes.addFlashAttribute("error", "Трек с ID " + id + " не найден");
            return "redirect:/tracks";
        }
    }

    @PostMapping("/update")
    public String updateTrack(@RequestParam int id,
                              @RequestParam String title,
                              @RequestParam double duration,
                              @RequestParam(required = false) String audioUrl,
                              @RequestParam(required = false) String coverUrl,
                              @RequestParam(required = false) Integer lyricId,
                              @RequestParam(required = false) LocalDate releaseDate,
                              @RequestParam(required = false) List<Integer> artistIds,
                              @RequestParam(required = false) List<Integer> genreIds,
                              RedirectAttributes redirectAttributes) {
        try {
            if (title == null || title.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Название трека не может быть пустым");
                return "redirect:/tracks";
            }
            if (duration <= 0) {
                redirectAttributes.addFlashAttribute("error", "Длительность трека должна быть больше 0");
                return "redirect:/tracks";
            }

            TrackModel existingTrack = trackService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Трек не найден"));

            LyricModel lyric = null;
            if (lyricId != null && lyricId > 0) {
                Optional<LyricModel> lyricOpt = lyricService.findById(lyricId);
                if (lyricOpt.isPresent()) {
                    lyric = lyricOpt.get();
                }
            }

            existingTrack.setTitle(title.trim());
            existingTrack.setDuration(duration);
            existingTrack.setAudioUrl(audioUrl != null && !audioUrl.trim().isEmpty() ? audioUrl.trim() : "");
            existingTrack.setCoverUrl(coverUrl != null && !coverUrl.trim().isEmpty() ? coverUrl.trim() : "");
            existingTrack.setLyric(lyric);
            existingTrack.setReleaseDate(releaseDate != null ? releaseDate : existingTrack.getReleaseDate());

            // Обновляем артистов
            existingTrack.getArtists().clear();
            if (artistIds != null && !artistIds.isEmpty()) {
                List<ArtistModel> artists = artistService.findAllById(artistIds);
                existingTrack.getArtists().addAll(artists);
            }

            existingTrack.getGenres().clear();
            if (genreIds != null && !genreIds.isEmpty()) {
                List<GenreModel> genres = genreService.findAllById(genreIds);
                existingTrack.getGenres().addAll(genres);
            }

            trackService.updateTrack(existingTrack);
            redirectAttributes.addFlashAttribute("success", "Трек успешно обновлен");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            redirectAttributes.addFlashAttribute("error", "Произошла ошибка при обновлении трека: " + e.getMessage());
        }
        return "redirect:/tracks";
    }

    @PostMapping("/delete/{id}")
    public String deleteTrack(@PathVariable(value = "id") int id,
                              RedirectAttributes redirectAttributes) {
        try {
            trackService.deleteTrack(id);
            redirectAttributes.addFlashAttribute("success", "Трек успешно удален");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Произошла ошибка при удалении трека");
        }
        return "redirect:/tracks";
    }

    @GetMapping("/search/id")
    public String searchById(@RequestParam(required = false) Integer id,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (id == null) {
            redirectAttributes.addFlashAttribute("error", "Пожалуйста, введите ID для поиска");
            return "redirect:/tracks";
        }
        Optional<TrackModel> track = trackService.findById(id);
        if (track.isPresent()) {
            model.addAttribute("tracks", List.of(track.get()));
            model.addAttribute("searchResult", "Результат поиска по ID: " + id);
            model.addAttribute("totalCount", 1);
            model.addAttribute("currentPage", 0);
            model.addAttribute("totalPages", 1);
            model.addAttribute("lyrics", lyricService.findAll());
            model.addAttribute("artists", artistService.findAll());
            model.addAttribute("genres", genreService.findAll());
            return "trackList";
        } else {
            redirectAttributes.addFlashAttribute("error", "Трек с ID " + id + " не найден");
            return "redirect:/tracks";
        }
    }

    @GetMapping("/search/title")
    public String searchByTitle(@RequestParam(required = false) String title,
                                @RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "10") int size,
                                Model model) {
        if (title == null || title.trim().isEmpty()) {
            return listTracks(page, size, null, model);
        }
        return listTracks(page, size, title, model);
    }
}