package com.example.demo.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Schema(description = "Ответ с данными трека")
public class TrackResponseDto {

    @Schema(description = "Уникальный ID", example = "1")
    private int id;

    @Schema(description = "Название трека", example = "Blinding Lights")
    private String title;

    @Schema(description = "Длительность трека", example = "3.20")
    private double duration;

    @Schema(description = "URL аудиофайла", example = "https://example.com/blinding-lights.mp3")
    private String audioUrl;

    @Schema(description = "URL обложки", example = "https://example.com/cover.jpg")
    private String coverUrl;

    @Schema(description = "Дата релиза", example = "2019-11-29")
    private LocalDate releaseDate;

    @Schema(description = "Дата добавления")
    private LocalDateTime createdAt;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public double getDuration() { return duration; }
    public void setDuration(double duration) { this.duration = duration; }
    public String getAudioUrl() { return audioUrl; }
    public void setAudioUrl(String audioUrl) { this.audioUrl = audioUrl; }
    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
    public LocalDate getReleaseDate() { return releaseDate; }
    public void setReleaseDate(LocalDate releaseDate) { this.releaseDate = releaseDate; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}