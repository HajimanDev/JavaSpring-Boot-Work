package com.example.demo.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Запрос на создание или обновление жанра")
public class GenreRequestDto {

    @Schema(description = "ID жанра (только для обновления)", example = "1")
    private Integer id;

    @Schema(description = "Название жанра", example = "Rock", required = true)
    @NotBlank(message = "Название жанра не может быть пустым")
    @Size(min = 2, max = 50, message = "Название жанра должно быть от 2 до 50 символов")
    private String name;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}

