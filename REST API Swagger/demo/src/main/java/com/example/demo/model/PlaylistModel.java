package com.example.demo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "playlists")
public class PlaylistModel {

    public enum PlaylistType {
        ALBUM("Альбом"),
        FAVORITES("Избранное"),
        POPULAR("Популярные"),
        PLAYLIST("Плейлисты");

        private String value;

        PlaylistType(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotNull(message = "Тип плейлиста не может быть пустым")
    @Enumerated(EnumType.STRING)
    @Column(name = "playlist_type", nullable = false, length = 20)
    private PlaylistType playlistType;

    @NotBlank(message = "Название плейлиста не может быть пустым")
    @Size(min = 1, max = 200, message = "Название плейлиста должно быть от 1 до 200 символов")
    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Column(name = "description", length = 2000)
    private String description;

    @Column(name = "cover_url", length = 855)
    private String coverUrl;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private UserModel user;

    @ManyToMany
    @JoinTable(
            name = "playlist_tracks",
            joinColumns = @JoinColumn(name = "playlist_id"),
            inverseJoinColumns = @JoinColumn(name = "track_id")
    )
    private List<TrackModel> tracks = new ArrayList<>();


    @Column(name = "release_date")
    private LocalDate releaseDate;

    @Column(name = "is_public")
    private boolean isPublic;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public PlaylistModel() {}

    public PlaylistModel(PlaylistType playlistType, String name, String description,
                         String coverUrl, UserModel user, LocalDate releaseDate, boolean isPublic) {
        this.playlistType = playlistType;
        this.name = name;
        this.description = description;
        this.coverUrl = coverUrl;
        this.user = user;
        this.releaseDate = releaseDate;
        this.isPublic = isPublic;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public PlaylistModel(int id, PlaylistType playlistType, String name, String description,
                         String coverUrl, UserModel user, LocalDate releaseDate, boolean isPublic,
                         LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.playlistType = playlistType;
        this.name = name;
        this.description = description;
        this.coverUrl = coverUrl;
        this.user = user;
        this.releaseDate = releaseDate;
        this.isPublic = isPublic;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public PlaylistModel(PlaylistType playlistType, String name, String description,
                         String coverUrl, LocalDate releaseDate, boolean isPublic) {
        this.playlistType = playlistType;
        this.name = name;
        this.description = description;
        this.coverUrl = coverUrl;
        this.user = null;
        this.releaseDate = releaseDate;
        this.isPublic = isPublic;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public PlaylistModel(int id, PlaylistType playlistType, String name, String description,
                         String coverUrl, LocalDate releaseDate, boolean isPublic,
                         LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.playlistType = playlistType;
        this.name = name;
        this.description = description;
        this.coverUrl = coverUrl;
        this.user = null;
        this.releaseDate = releaseDate;
        this.isPublic = isPublic;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public PlaylistType getPlaylistType() { return playlistType; }
    public void setPlaylistType(PlaylistType playlistType) { this.playlistType = playlistType; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCoverUrl() { return coverUrl; }
    public void setCoverUrl(String coverUrl) { this.coverUrl = coverUrl; }

    public UserModel getUser() {
        return user;
    }

    public void setUser(UserModel user) {
        this.user = user;
    }

    public List<TrackModel> getTracks() {
        return tracks;
    }

    public void setTracks(List<TrackModel> tracks) {
        this.tracks = tracks;
    }



    public LocalDate getReleaseDate() { return releaseDate; }
    public void setReleaseDate(LocalDate releaseDate) { this.releaseDate = releaseDate; }

    public boolean isPublic() { return isPublic; }
    public void setPublic(boolean isPublic) { this.isPublic = isPublic; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}