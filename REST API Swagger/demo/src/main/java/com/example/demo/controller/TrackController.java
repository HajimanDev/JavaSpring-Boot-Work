package com.example.demo.controller;

import com.example.demo.dto.request.TrackRequestDto;
import com.example.demo.dto.response.TrackResponseDto;
import com.example.demo.mapper.TrackMapper;
import com.example.demo.model.TrackModel;
import com.example.demo.service.TrackService;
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
@RequestMapping("/api/tracks")
@Tag(name = "Track API", description = "Управление музыкальными треками")
@SecurityRequirement(name = "bearer-jwt")
public class TrackController {

    @Autowired
    private TrackService trackService;

    @Autowired
    private TrackMapper trackMapper;

    @Operation(summary = "Получить все треки")
    @GetMapping
    public ResponseEntity<List<TrackResponseDto>> getAll() {
        List<TrackResponseDto> tracks = trackService.findAll()
                .stream()
                .map(trackMapper::toResponseDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(tracks);
    }

    @Operation(summary = "Получить трек по ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Трек найден"),
            @ApiResponse(responseCode = "404", description = "Трек не найден")
    })
    @GetMapping("/{id}")
    public ResponseEntity<TrackResponseDto> getById(@PathVariable int id) {
        return trackService.findById(id)
                .map(trackMapper::toResponseDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Поиск треков по названию")
    @GetMapping("/search")
    public ResponseEntity<List<TrackResponseDto>> search(
            @Parameter(description = "Поисковый запрос", example = "Blinding")
            @RequestParam String query) {
        List<TrackResponseDto> results = trackService.searchByTitle(query)
                .stream()
                .map(trackMapper::toResponseDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(results);
    }

    @Operation(summary = "Создать новый трек")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Трек создан"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации")
    })
    @PostMapping
    public ResponseEntity<TrackResponseDto> create(@Valid @RequestBody TrackRequestDto request) {
        TrackModel entity = trackMapper.toEntity(request);
        TrackModel saved = trackService.addTrack(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(trackMapper.toResponseDto(saved));
    }

    @Operation(summary = "Обновить трек")
    @PutMapping("/{id}")
    public ResponseEntity<TrackResponseDto> update(
            @PathVariable int id,
            @Valid @RequestBody TrackRequestDto request) {
        if (trackService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        request.setId(id);
        TrackModel entity = trackMapper.toEntity(request);
        TrackModel updated = trackService.updateTrack(entity);
        return ResponseEntity.ok(trackMapper.toResponseDto(updated));
    }

    @Operation(summary = "Удалить трек")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        if (trackService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        trackService.deleteTrack(id);
        return ResponseEntity.noContent().build();
    }
}