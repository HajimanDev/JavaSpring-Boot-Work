package com.example.demo.controller;

import com.example.demo.dto.request.PlaylistRequestDto;
import com.example.demo.dto.response.PlaylistResponseDto;
import com.example.demo.mapper.PlaylistMapper;
import com.example.demo.model.PlaylistModel;
import com.example.demo.service.PlaylistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/playlists")
@Tag(name = "Playlist API", description = "Управление плейлистами")
@SecurityRequirement(name = "bearer-jwt")
public class PlaylistController {

    @Autowired
    private PlaylistService playlistService;

    @Autowired
    private PlaylistMapper playlistMapper;

    @Operation(summary = "Получить все плейлисты")
    @GetMapping
    public ResponseEntity<List<PlaylistResponseDto>> getAll() {
        List<PlaylistResponseDto> playlists = playlistService.findAll()
                .stream()
                .map(playlistMapper::toResponseDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(playlists);
    }

    @Operation(summary = "Получить плейлист по ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Плейлист найден"),
            @ApiResponse(responseCode = "404", description = "Плейлист не найден")
    })
    @GetMapping("/{id}")
    public ResponseEntity<PlaylistResponseDto> getById(@PathVariable int id) {
        return playlistService.findById(id)
                .map(playlistMapper::toResponseDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Получить плейлисты пользователя")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PlaylistResponseDto>> getByUserId(@PathVariable int userId) {
        List<PlaylistResponseDto> playlists = playlistService.findByUserId(userId)
                .stream()
                .map(playlistMapper::toResponseDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(playlists);
    }

    @Operation(summary = "Получить публичные плейлисты")
    @GetMapping("/public")
    public ResponseEntity<List<PlaylistResponseDto>> getPublicPlaylists() {
        List<PlaylistResponseDto> playlists = playlistService.findPublicPlaylists()
                .stream()
                .map(playlistMapper::toResponseDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(playlists);
    }

    @Operation(summary = "Поиск плейлистов по названию")
    @GetMapping("/search")
    public ResponseEntity<List<PlaylistResponseDto>> search(
            @Parameter(description = "Поисковый запрос", example = "Favorite")
            @RequestParam String query) {
        List<PlaylistResponseDto> results = playlistService.search(query)
                .stream()
                .map(playlistMapper::toResponseDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(results);
    }

    @Operation(summary = "Создать новый плейлист")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Плейлист создан"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации")
    })
    @PostMapping
    public ResponseEntity<PlaylistResponseDto> create(@Valid @RequestBody PlaylistRequestDto request) {
        PlaylistModel entity = playlistMapper.toEntity(request);
        PlaylistModel saved = playlistService.addPlaylist(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(playlistMapper.toResponseDto(saved));
    }

    @Operation(summary = "Обновить плейлист")
    @PutMapping("/{id}")
    public ResponseEntity<PlaylistResponseDto> update(
            @PathVariable int id,
            @Valid @RequestBody PlaylistRequestDto request) {
        if (playlistService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        request.setId(id);
        PlaylistModel entity = playlistMapper.toEntity(request);
        PlaylistModel updated = playlistService.updatePlaylist(entity);
        return ResponseEntity.ok(playlistMapper.toResponseDto(updated));
    }

    @Operation(summary = "Удалить плейлист")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        if (playlistService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        playlistService.deletePlaylist(id);
        return ResponseEntity.noContent().build();
    }
}