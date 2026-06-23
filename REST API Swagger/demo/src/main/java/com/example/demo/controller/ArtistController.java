package com.example.demo.controller;

import com.example.demo.dto.request.ArtistRequestDto;
import com.example.demo.dto.response.ArtistResponseDto;
import com.example.demo.mapper.ArtistMapper;
import com.example.demo.model.ArtistModel;
import com.example.demo.service.ArtistService;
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
@RequestMapping("/api/artists")
@Tag(name = "Artist API", description = "Управление музыкальными исполнителями")
@SecurityRequirement(name = "bearer-jwt")
public class ArtistController {

    @Autowired
    private ArtistService artistService;

    @Autowired
    private ArtistMapper artistMapper;

    @Operation(summary = "Получить всех исполнителей", description = "Возвращает список всех исполнителей с пагинацией")
    @GetMapping
    public ResponseEntity<List<ArtistResponseDto>> getAll(
            @Parameter(description = "Номер страницы (начиная с 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Количество записей на странице", example = "10")
            @RequestParam(defaultValue = "10") int size) {

        List<ArtistResponseDto> artists = artistService.findWithPagination(page, size)
                .stream()
                .map(artistMapper::toResponseDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(artists);
    }

    @Operation(summary = "Получить исполнителя по ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Исполнитель найден"),
            @ApiResponse(responseCode = "404", description = "Исполнитель не найден")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ArtistResponseDto> getById(@PathVariable int id) {
        return artistService.findById(id)
                .map(artistMapper::toResponseDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Поиск исполнителей", description = "Поиск по псевдониму, настоящему имени или биографии")
    @GetMapping("/search")
    public ResponseEntity<List<ArtistResponseDto>> search(
            @Parameter(description = "Поисковый запрос", example = "Weeknd")
            @RequestParam String query) {

        List<ArtistResponseDto> results = artistService.search(query)
                .stream()
                .map(artistMapper::toResponseDto)
                .collect(Collectors.toList());

        return ResponseEntity.ok(results);
    }

    @Operation(summary = "Создать нового исполнителя")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Исполнитель создан"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации"),
            @ApiResponse(responseCode = "409", description = "Исполнитель с таким именем уже существует")
    })
    @PostMapping
    public ResponseEntity<ArtistResponseDto> create(@Valid @RequestBody ArtistRequestDto request) {
        ArtistModel entity = artistMapper.toEntity(request);
        ArtistModel saved = artistService.addArtist(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(artistMapper.toResponseDto(saved));
    }

    @Operation(summary = "Обновить исполнителя")
    @PutMapping("/{id}")
    public ResponseEntity<ArtistResponseDto> update(
            @PathVariable int id,
            @Valid @RequestBody ArtistRequestDto request) {

        if (artistService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        request.setId(id);
        ArtistModel entity = artistMapper.toEntity(request);
        ArtistModel updated = artistService.updateArtist(entity);
        return ResponseEntity.ok(artistMapper.toResponseDto(updated));
    }

    @Operation(summary = "Удалить исполнителя")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        if (artistService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        artistService.deleteArtist(id);
        return ResponseEntity.noContent().build();
    }
}