package com.example.demo.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Запрос на создание или обновление популярного трека")
public class PopularTrackRequestDto {

    @Schema(description = "ID записи (только для обновления)", example = "1")
    private Integer id;

    @Schema(description = "ID трека", example = "1", required = true)
    @NotNull(message = "ID трека не может быть пустым")
    private Integer trackId;

    @Schema(description = "Позиция в чарте", example = "1", required = true)
    @Min(value = 1, message = "Позиция должна быть больше 0")
    @Max(value = 1000, message = "Позиция не может быть больше 1000")
    private int position;

    @Schema(description = "Период", example = "Еженедельно", required = true,
            allowableValues = {"Еженедельно", "Ежемесячно", "Ежегодно", "За все время"})
    @NotBlank(message = "Период не может быть пустым")
    private String period;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getTrackId() { return trackId; }
    public void setTrackId(Integer trackId) { this.trackId = trackId; }
    public int getPosition() { return position; }
    public void setPosition(int position) { this.position = position; }
    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }
}