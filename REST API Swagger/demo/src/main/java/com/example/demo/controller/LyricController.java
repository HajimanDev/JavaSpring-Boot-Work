package com.example.demo.controller;

import com.example.demo.dto.request.LyricRequestDto;
import com.example.demo.dto.response.LyricResponseDto;
import com.example.demo.mapper.LyricMapper;
import com.example.demo.model.LyricModel;
import com.example.demo.service.LyricService;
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
@RequestMapping("/api/lyrics")
@Tag(name = "Lyric API", description = "Управление текстами песен")
@SecurityRequirement(name = "bearer-jwt")
public class LyricController {

    @Autowired
    private LyricService lyricService;

    @Autowired
    private LyricMapper lyricMapper;

    @Operation(summary = "Получить все тексты песен")
    @GetMapping
    public ResponseEntity<List<LyricResponseDto>> getAll() {
        List<LyricResponseDto> lyrics = lyricService.findAll()
                .stream()
                .map(lyricMapper::toResponseDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(lyrics);
    }

    @Operation(summary = "Получить текст по ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Текст найден"),
            @ApiResponse(responseCode = "404", description = "Текст не найден")
    })
    @GetMapping("/{id}")
    public ResponseEntity<LyricResponseDto> getById(@PathVariable int id) {
        return lyricService.findById(id)
                .map(lyricMapper::toResponseDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Поиск текстов по артисту")
    @GetMapping("/search/by-artist")
    public ResponseEntity<List<LyricResponseDto>> searchByArtist(
            @Parameter(description = "Имя артиста", example = "The Weeknd")
            @RequestParam String artistName) {
        List<LyricResponseDto> results = lyricService.findByArtist(artistName)
                .stream()
                .map(lyricMapper::toResponseDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(results);
    }

    @Operation(summary = "Поиск текстов по языку")
    @GetMapping("/search/by-language")
    public ResponseEntity<List<LyricResponseDto>> searchByLanguage(
            @Parameter(description = "Язык", example = "English")
            @RequestParam String language) {
        List<LyricResponseDto> results = lyricService.findByLanguage(language)
                .stream()
                .map(lyricMapper::toResponseDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(results);
    }

    @Operation(summary = "Создать новый текст песни")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Текст создан"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации")
    })
    @PostMapping
    public ResponseEntity<LyricResponseDto> create(@Valid @RequestBody LyricRequestDto request) {
        LyricModel entity = lyricMapper.toEntity(request);
        LyricModel saved = lyricService.addLyric(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(lyricMapper.toResponseDto(saved));
    }

    @Operation(summary = "Обновить текст песни")
    @PutMapping("/{id}")
    public ResponseEntity<LyricResponseDto> update(
            @PathVariable int id,
            @Valid @RequestBody LyricRequestDto request) {
        if (lyricService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        request.setId(id);
        LyricModel entity = lyricMapper.toEntity(request);
        LyricModel updated = lyricService.updateLyric(entity);
        return ResponseEntity.ok(lyricMapper.toResponseDto(updated));
    }

    @Operation(summary = "Удалить текст песни")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        if (lyricService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        lyricService.deleteLyric(id);
        return ResponseEntity.noContent().build();
    }
}