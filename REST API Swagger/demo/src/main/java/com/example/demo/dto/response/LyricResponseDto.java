package com.example.demo.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Ответ с данными текста песни")
public class LyricResponseDto {

    @Schema(description = "Уникальный ID", example = "1")
    private int id;

    @Schema(description = "Название текста", example = "Blinding Lights lyrics")
    private String nameText;

    @Schema(description = "Текст песни")
    private String text;

    @Schema(description = "Язык текста", example = "English")
    private String language;

    @Schema(description = "Имя артиста", example = "The Weeknd")
    private String artistName;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNameText() { return nameText; }
    public void setNameText(String nameText) { this.nameText = nameText; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    public String getArtistName() { return artistName; }
    public void setArtistName(String artistName) { this.artistName = artistName; }
}