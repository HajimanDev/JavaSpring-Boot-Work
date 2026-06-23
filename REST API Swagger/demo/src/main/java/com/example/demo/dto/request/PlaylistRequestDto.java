package com.example.demo.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "Запрос на создание или обновление плейлиста")
public class PlaylistRequestDto {

    @Schema(description = "ID плейлиста (только для обновления)", example = "1")
    private Integer id;

    @Schema(description = "Тип плейлиста", example = "PLAYLIST", required = true,
            allowableValues = {"ALBUM", "FAVORITES", "POPULAR", "PLAYLIST"})
    @NotNull(message = "Тип плейлиста не может быть пустым")
    private String playlistType;

    @Schema(description = "Название плейлиста", example = "My Favorite Songs", required = true)
    @NotBlank(message = "Название плейлиста не может быть пустым")
    @Size(min = 1, max = 200, message = "Название плейлиста должно быть от 1 до 200 символов")
    private String name;

    @Schema(description = "Описание плейлиста", example = "Сборник лучших песен")
    @Size(max = 2000, message = "Описание не может превышать 2000 символов")
    private String description;

    @Schema(description = "URL обложки", example = "https://example.com/playlist-cover.jpg")
    private String coverUrl;

    @Schema(description = "ID пользователя (владельца)", example = "1", required = true)
    @NotNull(message = "ID пользователя не может быть пустым")
    private Integer userId;

    @Schema(description = "Дата релиза", example = "2024-01-15")
    private LocalDate releaseDate;

    @Schema(description = "Публичный ли плейлист", example = "true")
    private boolean isPublic;

    @Schema(description = "Список ID треков", example = "[1, 2, 3]")
    private List<Integer> trackIds;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getPlaylistType() { return playlistType; }
    public void setPlaylistType(String playlistType) { this.playlistType = playlistType; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
    public LocalDate getReleaseDate() { return releaseDate; }
    public void setReleaseDate(LocalDate releaseDate) { this.releaseDate = releaseDate; }
    public boolean isPublic() { return isPublic; }
    public void setPublic(boolean isPublic) { this.isPublic = isPublic; }
    public List<Integer> getTrackIds() { return trackIds; }
    public void setTrackIds(List<Integer> trackIds) { this.trackIds = trackIds; }
}