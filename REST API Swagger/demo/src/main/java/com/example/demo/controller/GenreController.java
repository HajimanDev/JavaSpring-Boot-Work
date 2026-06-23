package com.example.demo.controller;

import com.example.demo.dto.request.GenreRequestDto;
import com.example.demo.dto.response.GenreResponseDto;
import com.example.demo.mapper.GenreMapper;
import com.example.demo.model.GenreModel;
import com.example.demo.service.GenreService;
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
@RequestMapping("/api/genres")
@Tag(name = "Genre API", description = "Управление музыкальными жанрами")
@SecurityRequirement(name = "bearer-jwt")
public class GenreController {

    @Autowired
    private GenreService genreService;

    @Autowired
    private GenreMapper genreMapper;

    @Operation(summary = "Получить все жанры")
    @GetMapping
    public ResponseEntity<List<GenreResponseDto>> getAll() {
        List<GenreResponseDto> genres = genreService.findAll()
                .stream()
                .map(genreMapper::toResponseDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(genres);
    }

    @Operation(summary = "Получить жанр по ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Жанр найден"),
            @ApiResponse(responseCode = "404", description = "Жанр не найден")
    })
    @GetMapping("/{id}")
    public ResponseEntity<GenreResponseDto> getById(@PathVariable int id) {
        return genreService.findById(id)
                .map(genreMapper::toResponseDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Поиск жанров по названию")
    @GetMapping("/search")
    public ResponseEntity<List<GenreResponseDto>> search(
            @Parameter(description = "Поисковый запрос", example = "Rock")
            @RequestParam String query) {
        List<GenreResponseDto> results = genreService.searchByName(query)
                .stream()
                .map(genreMapper::toResponseDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(results);
    }

    @Operation(summary = "Создать новый жанр")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Жанр создан"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации"),
            @ApiResponse(responseCode = "409", description = "Жанр с таким названием уже существует")
    })
    @PostMapping
    public ResponseEntity<GenreResponseDto> create(@Valid @RequestBody GenreRequestDto request) {
        GenreModel entity = genreMapper.toEntity(request);
        GenreModel saved = genreService.addGenre(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(genreMapper.toResponseDto(saved));
    }

    @Operation(summary = "Обновить жанр")
    @PutMapping("/{id}")
    public ResponseEntity<GenreResponseDto> update(
            @PathVariable int id,
            @Valid @RequestBody GenreRequestDto request) {
        if (genreService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        request.setId(id);
        GenreModel entity = genreMapper.toEntity(request);
        GenreModel updated = genreService.updateGenre(entity);
        return ResponseEntity.ok(genreMapper.toResponseDto(updated));
    }

    @Operation(summary = "Удалить жанр")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        if (genreService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        genreService.deleteGenre(id);
        return ResponseEntity.noContent().build();
    }
}