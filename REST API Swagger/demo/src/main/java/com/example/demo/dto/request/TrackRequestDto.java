package com.example.demo.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

@Schema(description = "Запрос на создание или обновление трека")
public class TrackRequestDto {

    @Schema(description = "ID трека (только для обновления)", example = "1")
    private Integer id;

    @Schema(description = "Название трека", example = "Blinding Lights", required = true)
    @NotBlank(message = "Название трека не может быть пустым")
    @Size(min = 1, max = 200, message = "Название трека должно быть от 1 до 200 символов")
    private String title;

    @Schema(description = "Длительность трека в минутах", example = "3.20", required = true)
    @Positive(message = "Длительность трека должна быть больше 0")
    @DecimalMin(value = "0.1", message = "Длительность трека должна быть больше 0")
    @DecimalMax(value = "60.0", message = "Длительность трека не может превышать 60 минут")
    private double duration;

    @Schema(description = "URL аудиофайла", example = "https://example.com/blinding-lights.mp3")
    private String audioUrl;

    @Schema(description = "URL обложки", example = "https://example.com/cover.jpg")
    private String coverUrl;

    @Schema(description = "ID текста песни", example = "1")
    private Integer lyricId;

    @Schema(description = "Дата релиза", example = "2019-11-29")
    @PastOrPresent(message = "Дата релиза не может быть в будущем")
    private LocalDate releaseDate;

    @Schema(description = "Список ID исполнителей", example = "[1, 2]")
    private java.util.List<Integer> artistIds;

    @Schema(description = "Список ID жанров", example = "[1, 2]")
    private java.util.List<Integer> genreIds;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public double getDuration() { return duration; }
    public void setDuration(double duration) { this.duration = duration; }
    public String getAudioUrl() { return audioUrl; }
    public void setAudioUrl(String audioUrl) { this.audioUrl = audioUrl; }
    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
    public Integer getLyricId() { return lyricId; }
    public void setLyricId(Integer lyricId) { this.lyricId = lyricId; }
    public LocalDate getReleaseDate() { return releaseDate; }
    public void setReleaseDate(LocalDate releaseDate) { this.releaseDate = releaseDate; }
    public java.util.List<Integer> getArtistIds() { return artistIds; }
    public void setArtistIds(java.util.List<Integer> artistIds) { this.artistIds = artistIds; }
    public java.util.List<Integer> getGenreIds() { return genreIds; }
    public void setGenreIds(java.util.List<Integer> genreIds) { this.genreIds = genreIds; }
}