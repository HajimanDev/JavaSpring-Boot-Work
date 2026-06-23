package com.example.demo.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "Ответ с данными плейлиста")
public class PlaylistResponseDto {

    @Schema(description = "Уникальный ID", example = "1")
    private int id;

    @Schema(description = "Тип плейлиста", example = "PLAYLIST")
    private String playlistType;

    @Schema(description = "Название плейлиста", example = "My Favorite Songs")
    private String name;

    @Schema(description = "Описание плейлиста")
    private String description;

    @Schema(description = "URL обложки")
    private String coverUrl;

    @Schema(description = "ID пользователя")
    private Integer userId;

    @Schema(description = "Имя пользователя")
    private String username;

    @Schema(description = "Дата релиза")
    private LocalDate releaseDate;

    @Schema(description = "Публичный ли плейлист")
    private boolean isPublic;

    @Schema(description = "Дата создания")
    private LocalDateTime createdAt;

    @Schema(description = "Дата обновления")
    private LocalDateTime updatedAt;

    @Schema(description = "Список треков")
    private List<TrackResponseDto> tracks;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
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
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public LocalDate getReleaseDate() { return releaseDate; }
    public void setReleaseDate(LocalDate releaseDate) { this.releaseDate = releaseDate; }
    public boolean isPublic() { return isPublic; }
    public void setPublic(boolean isPublic) { this.isPublic = isPublic; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public List<TrackResponseDto> getTracks() { return tracks; }
    public void setTracks(List<TrackResponseDto> tracks) { this.tracks = tracks; }
}