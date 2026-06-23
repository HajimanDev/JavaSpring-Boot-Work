package com.example.demo.controller;

import com.example.demo.model.PlaylistModel;
import com.example.demo.model.PlaylistModel.PlaylistType;
import com.example.demo.model.UserModel;
import com.example.demo.model.TrackModel;
import com.example.demo.service.PlaylistService;
import com.example.demo.service.UserService;
import com.example.demo.service.TrackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/playlists")
public class PlaylistController {

    @Autowired
    private PlaylistService playlistService;

    @Autowired
    private UserService userService;

    @Autowired
    private TrackService trackService;

    @GetMapping
    public String listPlaylists(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search,
            Model model) {

        size = Math.min(size, 10);

        List<PlaylistModel> playlists;
        int totalCount;

        if (search != null && !search.trim().isEmpty()) {
            playlists = playlistService.search(search);
            totalCount = playlists.size();
            int start = page * size;
            int end = Math.min(start + size, totalCount);
            if (start < totalCount) {
                playlists = playlists.subList(start, end);
            } else {
                playlists = List.of();
            }
            model.addAttribute("searchTerm", search);
        } else {
            playlists = playlistService.findWithPagination(page, size);
            totalCount = playlistService.getTotalCount();
        }

        int totalPages = (int) Math.ceil((double) totalCount / size);

        model.addAttribute("playlists", playlists);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("playlistTypes", PlaylistType.values());

        return "playlistList";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("users", userService.findAll());
        model.addAttribute("tracks", trackService.findAll());
        model.addAttribute("playlistTypes", PlaylistType.values());
        return "playlistAdd";
    }

    @PostMapping("/add")
    public String addPlaylist(@RequestParam PlaylistType playlistType,
                              @RequestParam String name,
                              @RequestParam(required = false) String description,
                              @RequestParam(required = false) String coverUrl,
                              @RequestParam Integer userId,
                              @RequestParam(required = false) LocalDate releaseDate,
                              @RequestParam(defaultValue = "false") boolean isPublic,
                              @RequestParam(required = false) List<Integer> trackIds,
                              RedirectAttributes redirectAttributes) {
        try {
            if (name == null || name.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Название плейлиста не может быть пустым");
                return "redirect:/playlists";
            }
            if (userId == null || userId <= 0) {
                redirectAttributes.addFlashAttribute("error", "Пользователь должен быть выбран");
                return "redirect:/playlists";
            }

            UserModel user = userService.findById(userId)
                    .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

            PlaylistModel playlist = new PlaylistModel(
                    playlistType,
                    name.trim(),
                    description != null ? description.trim() : "",
                    coverUrl != null ? coverUrl.trim() : "",
                    user,
                    releaseDate != null ? releaseDate : LocalDate.now(),
                    isPublic
            );

            PlaylistModel savedPlaylist = playlistService.addPlaylist(playlist);

            if (trackIds != null && !trackIds.isEmpty()) {
                List<TrackModel> tracks = trackService.findAllById(trackIds);
                savedPlaylist.getTracks().addAll(tracks);
                playlistService.updatePlaylist(savedPlaylist);
            }

            redirectAttributes.addFlashAttribute("success", "Плейлист \"" + name.trim() + "\" успешно добавлен");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Произошла ошибка при добавлении плейлиста");
        }
        return "redirect:/playlists";
    }

    @GetMapping("/edit/{id}")
    public String editPlaylist(@PathVariable int id, Model model) {
        PlaylistModel playlist = playlistService.findByIdWithTracks(id);
        model.addAttribute("playlist", playlist);
        model.addAttribute("users", userService.findAll());
        model.addAttribute("tracks", trackService.findAll());
        model.addAttribute("playlistTypes", PlaylistType.values());
        return "playlistEdit";
    }

    @PostMapping("/update")
    public String updatePlaylist(@RequestParam int id,
                                 @RequestParam PlaylistType playlistType,
                                 @RequestParam String name,
                                 @RequestParam(required = false) String description,
                                 @RequestParam(required = false) String coverUrl,
                                 @RequestParam Integer userId,
                                 @RequestParam(required = false) LocalDate releaseDate,
                                 @RequestParam(defaultValue = "false") boolean isPublic,
                                 @RequestParam(required = false) List<Integer> trackIds,
                                 RedirectAttributes redirectAttributes) {
        try {
            if (name == null || name.trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Название плейлиста не может быть пустым");
                return "redirect:/playlists";
            }
            if (userId == null || userId <= 0) {
                redirectAttributes.addFlashAttribute("error", "Пользователь должен быть выбран");
                return "redirect:/playlists";
            }

            UserModel user = userService.findById(userId)
                    .orElseThrow(() -> new RuntimeException("Пользователь не найден"));

            PlaylistModel existingPlaylist = playlistService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Плейлист не найден"));

            existingPlaylist.setPlaylistType(playlistType);
            existingPlaylist.setName(name.trim());
            existingPlaylist.setDescription(description != null ? description.trim() : "");
            existingPlaylist.setCoverUrl(coverUrl != null ? coverUrl.trim() : "");
            existingPlaylist.setUser(user);
            existingPlaylist.setReleaseDate(releaseDate != null ? releaseDate : existingPlaylist.getReleaseDate());
            existingPlaylist.setPublic(isPublic);

            if (trackIds != null && !trackIds.isEmpty()) {
                List<TrackModel> tracks = trackService.findAllById(trackIds);
                existingPlaylist.getTracks().clear();
                existingPlaylist.getTracks().addAll(tracks);
            }

            playlistService.updatePlaylist(existingPlaylist);
            redirectAttributes.addFlashAttribute("success", "Плейлист успешно обновлен");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Произошла ошибка при обновлении плейлиста");
        }
        return "redirect:/playlists";
    }

    @PostMapping("/delete/{id}")
    public String deletePlaylist(@PathVariable(value = "id") int id,
                                 RedirectAttributes redirectAttributes) {
        try {
            playlistService.deletePlaylist(id);
            redirectAttributes.addFlashAttribute("success", "Плейлист успешно удален");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Произошла ошибка при удалении плейлиста");
        }
        return "redirect:/playlists";
    }

    @GetMapping("/manage-tracks/{id}")
    public String manageTracks(@PathVariable int id, Model model) {
        PlaylistModel playlist = playlistService.findByIdWithTracks(id);
        List<TrackModel> allTracks = trackService.findAll();
        List<TrackModel> playlistTracks = playlist.getTracks();

        // Треки, которых нет в плейлисте
        List<TrackModel> availableTracks = allTracks.stream()
                .filter(track -> !playlistTracks.contains(track))
                .toList();

        model.addAttribute("playlist", playlist);
        model.addAttribute("availableTracks", availableTracks);
        model.addAttribute("playlistTracks", playlistTracks);
        return "playlistTracks";
    }

    @PostMapping("/add-track")
    public String addTrackToPlaylist(@RequestParam int playlistId,
                                     @RequestParam int trackId,
                                     RedirectAttributes redirectAttributes) {
        try {
            PlaylistModel playlist = playlistService.findById(playlistId)
                    .orElseThrow(() -> new RuntimeException("Плейлист не найден"));
            TrackModel track = trackService.findById(trackId)
                    .orElseThrow(() -> new RuntimeException("Трек не найден"));

            if (!playlist.getTracks().contains(track)) {
                playlist.getTracks().add(track);
                playlistService.updatePlaylist(playlist);
                redirectAttributes.addFlashAttribute("success", "Трек \"" + track.getTitle() + "\" успешно добавлен в плейлист");
            } else {
                redirectAttributes.addFlashAttribute("error", "Трек уже есть в плейлисте");
            }
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/playlists/manage-tracks/" + playlistId;
    }

    @PostMapping("/remove-track")
    public String removeTrackFromPlaylist(@RequestParam int playlistId,
                                          @RequestParam int trackId,
                                          RedirectAttributes redirectAttributes) {
        try {
            PlaylistModel playlist = playlistService.findById(playlistId)
                    .orElseThrow(() -> new RuntimeException("Плейлист не найден"));
            TrackModel track = trackService.findById(trackId)
                    .orElseThrow(() -> new RuntimeException("Трек не найден"));

            playlist.getTracks().remove(track);
            playlistService.updatePlaylist(playlist);
            redirectAttributes.addFlashAttribute("success", "Трек \"" + track.getTitle() + "\" удален из плейлиста");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/playlists/manage-tracks/" + playlistId;
    }

    @GetMapping("/search/id")
    public String searchById(@RequestParam(required = false) Integer id,
                             Model model,
                             RedirectAttributes redirectAttributes) {
        if (id == null) {
            redirectAttributes.addFlashAttribute("error", "Пожалуйста, введите ID для поиска");
            return "redirect:/playlists";
        }
        Optional<PlaylistModel> playlist = playlistService.findById(id);
        if (playlist.isPresent()) {
            model.addAttribute("playlists", List.of(playlist.get()));
            model.addAttribute("searchResult", "Результат поиска по ID: " + id);
            model.addAttribute("totalCount", 1);
            model.addAttribute("currentPage", 0);
            model.addAttribute("totalPages", 1);
            model.addAttribute("playlistTypes", PlaylistType.values());
            return "playlistList";
        } else {
            redirectAttributes.addFlashAttribute("error", "Плейлист с ID " + id + " не найден");
            return "redirect:/playlists";
        }
    }

    @GetMapping("/search/name")
    public String searchByName(@RequestParam(required = false) String name,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size,
                               Model model) {
        if (name == null || name.trim().isEmpty()) {
            return listPlaylists(page, size, null, model);
        }
        return listPlaylists(page, size, name, model);
    }

    @GetMapping("/search/user")
    public String searchByUser(@RequestParam(required = false) Integer userId,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (userId == null) {
            redirectAttributes.addFlashAttribute("error", "Пожалуйста, введите ID пользователя");
            return "redirect:/playlists";
        }
        List<PlaylistModel> playlists = playlistService.findByUserId(userId);
        int totalCount = playlists.size();
        int start = page * size;
        int end = Math.min(start + size, totalCount);
        if (start < totalCount) {
            playlists = playlists.subList(start, end);
        } else {
            playlists = List.of();
        }
        int totalPages = (int) Math.ceil((double) totalCount / size);
        model.addAttribute("playlists", playlists);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("searchResult", "Плейлисты пользователя ID: " + userId);
        model.addAttribute("playlistTypes", PlaylistType.values());
        return "playlistList";
    }

    @GetMapping("/search/type")
    public String searchByType(@RequestParam(required = false) PlaylistType type,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "10") int size,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (type == null) {
            redirectAttributes.addFlashAttribute("error", "Пожалуйста, выберите тип плейлиста");
            return "redirect:/playlists";
        }
        List<PlaylistModel> playlists = playlistService.findByType(type);
        int totalCount = playlists.size();
        int start = page * size;
        int end = Math.min(start + size, totalCount);
        if (start < totalCount) {
            playlists = playlists.subList(start, end);
        } else {
            playlists = List.of();
        }
        int totalPages = (int) Math.ceil((double) totalCount / size);
        model.addAttribute("playlists", playlists);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("searchResult", "Плейлисты типа: " + type.getValue());
        model.addAttribute("playlistTypes", PlaylistType.values());
        return "playlistList";
    }
}