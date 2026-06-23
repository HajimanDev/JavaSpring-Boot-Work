package com.example.demo.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Запрос на создание или обновление текста песни")
public class LyricRequestDto {

    @Schema(description = "ID текста (только для обновления)", example = "1")
    private Integer id;

    @Schema(description = "Название текста", example = "Blinding Lights lyrics", required = true)
    @NotBlank(message = "Название текста не может быть пустым")
    @Size(min = 1, max = 200, message = "Название текста должно быть от 1 до 200 символов")
    private String nameText;

    @Schema(description = "Текст песни", example = "I've been tryna call...", required = true)
    @NotBlank(message = "Текст не может быть пустым")
    @Size(max = 10000, message = "Текст не может превышать 10000 символов")
    private String text;

    @Schema(description = "Язык текста", example = "English")
    private String language;

    @Schema(description = "Имя артиста", example = "The Weeknd", required = true)
    @NotBlank(message = "Имя артиста не может быть пустым")
    @Size(min = 1, max = 150, message = "Имя артиста должно быть от 1 до 150 символов")
    private String artistName;

    @Schema(description = "ID трека (для связи)", example = "1")
    private Integer trackId;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNameText() { return nameText; }
    public void setNameText(String nameText) { this.nameText = nameText; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public String getArtistName() { return artistName; }
    public void setArtistName(String artistName) { this.artistName = artistName; }
    public Integer getTrackId() { return trackId; }
    public void setTrackId(Integer trackId) { this.trackId = trackId; }
}