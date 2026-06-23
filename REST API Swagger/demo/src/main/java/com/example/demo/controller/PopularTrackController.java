package com.example.demo.controller;

import com.example.demo.dto.request.PopularTrackRequestDto;
import com.example.demo.dto.response.PopularTrackResponseDto;
import com.example.demo.mapper.PopularTrackMapper;
import com.example.demo.model.PopularTrackModel;
import com.example.demo.service.PopularTrackService;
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
@RequestMapping("/api/popular-tracks")
@Tag(name = "Popular Track API", description = "Управление популярными треками (чарты)")
@SecurityRequirement(name = "bearer-jwt")
public class PopularTrackController {

    @Autowired
    private PopularTrackService popularTrackService;

    @Autowired
    private PopularTrackMapper popularTrackMapper;

    @Operation(summary = "Получить все популярные треки")
    @GetMapping
    public ResponseEntity<List<PopularTrackResponseDto>> getAll() {
        List<PopularTrackResponseDto> tracks = popularTrackService.findAll()
                .stream()
                .map(popularTrackMapper::toResponseDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(tracks);
    }

    @Operation(summary = "Получить запись по ID")
    @GetMapping("/{id}")
    public ResponseEntity<PopularTrackResponseDto> getById(@PathVariable int id) {
        return popularTrackService.findById(id)
                .map(popularTrackMapper::toResponseDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Получить популярные треки по периоду")
    @GetMapping("/period/{period}")
    public ResponseEntity<List<PopularTrackResponseDto>> getByPeriod(
            @Parameter(description = "Период", example = "Еженедельно")
            @PathVariable String period) {
        List<PopularTrackResponseDto> tracks = popularTrackService.findByPeriod(period)
                .stream()
                .map(popularTrackMapper::toResponseDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(tracks);
    }

    @Operation(summary = "Получить топ треков по периоду")
    @GetMapping("/top")
    public ResponseEntity<List<PopularTrackResponseDto>> getTopTracks(
            @Parameter(description = "Период", example = "Еженедельно")
            @RequestParam String period,
            @Parameter(description = "Лимит", example = "10")
            @RequestParam(defaultValue = "10") int limit) {
        List<PopularTrackResponseDto> tracks = popularTrackService.getTopTracksByPeriod(period, limit)
                .stream()
                .map(popularTrackMapper::toResponseDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(tracks);
    }

    @Operation(summary = "Создать запись популярного трека")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Запись создана"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации")
    })
    @PostMapping
    public ResponseEntity<PopularTrackResponseDto> create(@Valid @RequestBody PopularTrackRequestDto request) {
        PopularTrackModel entity = popularTrackMapper.toEntity(request);
        PopularTrackModel saved = popularTrackService.addPopularTrack(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(popularTrackMapper.toResponseDto(saved));
    }

    @Operation(summary = "Обновить запись")
    @PutMapping("/{id}")
    public ResponseEntity<PopularTrackResponseDto> update(
            @PathVariable int id,
            @Valid @RequestBody PopularTrackRequestDto request) {
        if (popularTrackService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        request.setId(id);
        PopularTrackModel entity = popularTrackMapper.toEntity(request);
        PopularTrackModel updated = popularTrackService.updatePopularTrack(entity);
        return ResponseEntity.ok(popularTrackMapper.toResponseDto(updated));
    }

    @Operation(summary = "Удалить запись")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        if (popularTrackService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        popularTrackService.deletePopularTrack(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Удалить все записи по периоду")
    @DeleteMapping("/period/{period}")
    public ResponseEntity<Void> deleteByPeriod(@PathVariable String period) {
        popularTrackService.deleteByPeriod(period);
        return ResponseEntity.noContent().build();
    }
}