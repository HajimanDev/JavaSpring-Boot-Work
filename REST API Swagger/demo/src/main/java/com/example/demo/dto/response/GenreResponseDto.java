package com.example.demo.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Ответ с данными жанра")
public class GenreResponseDto {

    @Schema(description = "Уникальный ID", example = "1")
    private int id;

    @Schema(description = "Название жанра", example = "Rock")
    private String name;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}