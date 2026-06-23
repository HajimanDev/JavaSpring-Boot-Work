package com.example.demo.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Ответ с данными популярного трека")
public class PopularTrackResponseDto {

    @Schema(description = "Уникальный ID", example = "1")
    private int id;

    @Schema(description = "ID трека", example = "1")
    private Integer trackId;

    @Schema(description = "Название трека", example = "Blinding Lights")
    private String trackTitle;

    @Schema(description = "Позиция в чарте", example = "1")
    private int position;

    @Schema(description = "Период", example = "Еженедельно")
    private String period;

    @Schema(description = "Медаль", example = "Первое место")
    private String medal;

    @Schema(description = "Дата расчёта")
    private LocalDateTime calculatedAt;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Integer getTrackId() { return trackId; }
    public void setTrackId(Integer trackId) { this.trackId = trackId; }
    public String getTrackTitle() { return trackTitle; }
    public void setTrackTitle(String trackTitle) { this.trackTitle = trackTitle; }
    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }
    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }
    public String getMedal() { return medal; }
    public void setMedal(String medal) { this.medal = medal; }
    public LocalDateTime getCalculatedAt() { return calculatedAt; }
    public void setCalculatedAt(LocalDateTime calculatedAt) { this.calculatedAt = calculatedAt; }
}