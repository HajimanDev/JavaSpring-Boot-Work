package com.example.demo.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "artists")
public class ArtistModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @NotBlank(message = "Псевдоним не может быть пустым")
    @Size(min = 2, max = 100, message = "Псевдоним должен быть от 2 до 100 символов")
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @NotBlank(message = "Настоящее имя не может быть пустым")
    @Size(min = 2, max = 150, message = "Настоящее имя должно быть от 2 до 150 символов")
    @Column(name = "real_name", nullable = false, length = 150)
    private String realName;

    @NotBlank(message = "Биография не может быть пустой")
    @Size(max = 5000, message = "Биография не может превышать 5000 символов")
    @Column(name = "bio", nullable = false, length = 5000)
    private String bio;

    @Past(message = "Дата рождения должна быть в прошлом")
    @NotNull(message = "Дата рождения не может быть пустой")
    @Column(name = "birth_date")
    private LocalDate birthDate;

    @ManyToMany(mappedBy = "artists")
    private List<TrackModel> tracks = new ArrayList<>();

    @Column(name = "vk_url", length = 255)
    private String vkUrl;

    @Column(name = "instagram_url", length = 255)
    private String instagramUrl;

    @Column(name = "youtube_url", length = 255)
    private String youtubeUrl;

    @Column(name = "telegram_url", length = 255)
    private String telegramUrl;

    @Column(name = "photo_url", length = 855)
    private String photoUrl;

    public ArtistModel() {}

    public ArtistModel(String name, String realName, String bio, LocalDate birthDate, String vkUrl,
                       String instagramUrl, String youtubeUrl, String telegramUrl, String photoUrl) {
        this.name = name;
        this.realName = realName;
        this.bio = bio;
        this.birthDate = birthDate;
        this.vkUrl = vkUrl;
        this.instagramUrl = instagramUrl;
        this.youtubeUrl = youtubeUrl;
        this.telegramUrl = telegramUrl;
        this.photoUrl = photoUrl;
    }

    public ArtistModel(int id, String name, String realName, String bio, LocalDate birthDate, String vkUrl,
                       String instagramUrl, String youtubeUrl, String telegramUrl, String photoUrl) {
        this.id = id;
        this.name = name;
        this.realName = realName;
        this.bio = bio;
        this.birthDate = birthDate;
        this.vkUrl = vkUrl;
        this.instagramUrl = instagramUrl;
        this.youtubeUrl = youtubeUrl;
        this.telegramUrl = telegramUrl;
        this.photoUrl = photoUrl;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRealName() { return realName; }
    public void setRealName(String realName) { this.realName = realName; }

    public String getBio() { return bio; }
    public void setBio(String bio) { this.bio = bio; }

    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }

    public String getVkUrl() { return vkUrl; }
    public void setVkUrl(String vkUrl) { this.vkUrl = vkUrl; }

    public String getInstagramUrl() { return instagramUrl; }
    public void setInstagramUrl(String instagramUrl) { this.instagramUrl = instagramUrl; }

    public String getYoutubeUrl() { return youtubeUrl; }
    public void setYoutubeUrl(String youtubeUrl) { this.youtubeUrl = youtubeUrl; }

    public String getTelegramUrl() { return telegramUrl; }
    public void setTelegramUrl(String telegramUrl) { this.telegramUrl = telegramUrl; }

    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }

    public List<TrackModel> getTracks() {
        return tracks;
    }

    public void setTracks(List<TrackModel> tracks) {
        this.tracks = tracks;
    }
}