package com.example.demo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "tracks")
public class TrackModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotBlank(message = "Название трека не может быть пустым")
    @Size(min = 1, max = 200, message = "Название трека должно быть от 1 до 200 символов")
    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Positive(message = "Длительность трека должна быть больше 0")
    @DecimalMin(value = "0.1", message = "Длительность трека должна быть больше 0")
    @DecimalMax(value = "60.0", message = "Длительность трека не может превышать 60 минут")
    @Column(name = "duration", nullable = false)
    private double duration;

    @Column(name = "audio_url", length = 500)
    private String audioUrl;

    @Column(name = "cover_url", length = 855)
    private String coverUrl;

    @OneToOne
    @JoinColumn(name = "lyric_id", unique = true)
    private LyricModel lyric;

    @OneToOne(mappedBy = "track")
    private PopularTrackModel popularTrack;

    @OneToMany(mappedBy = "track", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<UserActivityModel> userActivity = new ArrayList<>();

    @ManyToMany
    @JoinTable(name = "track_artists", joinColumns = @JoinColumn(name = "track_id"),
                inverseJoinColumns = @JoinColumn(name = "artist_id"))
    private List<ArtistModel> artists = new ArrayList<>();



    @PastOrPresent(message = "Дата релиза не может быть в будущем")
    @Column(name = "release_date")
    private LocalDate releaseDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @ManyToMany
    @JoinTable(
            name = "track_genres",
            joinColumns = @JoinColumn(name = "track_id"),
            inverseJoinColumns = @JoinColumn(name = "genre_id")
    )
    private List<GenreModel> genres = new ArrayList<>();

    @ManyToMany(mappedBy = "tracks")
    private List<PlaylistModel> playlists = new ArrayList<>();



    public TrackModel() {}

    public TrackModel(String title, double duration, String audioUrl,
                      String coverUrl, LyricModel lyric, List<UserActivityModel> userActivity, LocalDate releaseDate, PopularTrackModel popularTrack) {
        this.title = title;
        this.duration = duration;
        this.audioUrl = audioUrl;
        this.coverUrl = coverUrl;
        this.lyric = lyric;
        this.userActivity = userActivity;
        this.releaseDate = releaseDate;
        this.createdAt = LocalDateTime.now();
        this.popularTrack = popularTrack;
    }

    public TrackModel(int id, String title, double duration, String audioUrl,
                      String coverUrl, LyricModel lyric, List<UserActivityModel> userActivity, LocalDate releaseDate,
                      LocalDateTime createdAt, PopularTrackModel popularTrack ) {
        this.id = id;
        this.title = title;
        this.duration = duration;
        this.audioUrl = audioUrl;
        this.coverUrl = coverUrl;
        this.lyric = lyric;
        this.userActivity = userActivity;
        this.releaseDate = releaseDate;
        this.createdAt = createdAt;
        this.popularTrack = popularTrack;
    }

    public TrackModel(String title, double duration, String audioUrl,
                      String coverUrl, LocalDate releaseDate) {
        this.title = title;
        this.duration = duration;
        this.audioUrl = audioUrl;
        this.coverUrl = coverUrl;
        this.lyric = null;
        this.userActivity = null;
        this.releaseDate = releaseDate;
        this.createdAt = LocalDateTime.now();
        this.popularTrack = null;
    }

    public TrackModel(int id, String title, double duration, String audioUrl,
                      String coverUrl, LocalDate releaseDate,
                      LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.duration = duration;
        this.audioUrl = audioUrl;
        this.coverUrl = coverUrl;
        this.lyric = null;
        this.userActivity = null;
        this.releaseDate = releaseDate;
        this.createdAt = createdAt;
        this.popularTrack = null;
    }

    public TrackModel(String trim, double duration, String s, String s1, LyricModel lyric, LocalDate releaseDate) {
    }


    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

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

    public LyricModel getLyric() {
        return lyric;
    }

    public void setLyric(LyricModel lyric){
        this.lyric = lyric;
    }

    public List<UserActivityModel> getUserActivity(){
        return  userActivity;
    }

    public void setUserActivity(List<UserActivityModel> userActivity){
        this.userActivity = userActivity;
    }
    public LocalDate getReleaseDate() { return releaseDate; }
    public void setReleaseDate(LocalDate releaseDate) { this.releaseDate = releaseDate; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public PopularTrackModel getPopularTrack(){
        return popularTrack;
    }

    public void  setPopularTrack(PopularTrackModel popularTrack){
        this.popularTrack = popularTrack;
    }

    public List<ArtistModel> getArtists() {
        return artists;
    }

    public void setArtists(List<ArtistModel> artists) {
        this.artists = artists;
    }

    public List<GenreModel> getGenres() {
        return genres;
    }

    public void setGenres(List<GenreModel> genres) {
        this.genres = genres;
    }

    public List<PlaylistModel> getPlaylists() {
        return playlists;
    }

    public void setPlaylists(List<PlaylistModel> playlists) {
        this.playlists = playlists;
    }
}
