package com.example.demo.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

@Schema(description = "Запрос на создание или обновление исполнителя")
public class ArtistRequestDto {

    @Schema(description = "ID исполнителя (только для обновления)", example = "1")
    private Integer id;

    @Schema(description = "Сценический псевдоним", example = "The Weeknd", required = true)
    @NotBlank(message = "Псевдоним не может быть пустым")
    @Size(min = 2, max = 100, message = "Псевдоним должен быть от 2 до 100 символов")
    private String name;

    @Schema(description = "Настоящее имя", example = "Abel Tesfaye", required = true)
    @NotBlank(message = "Настоящее имя не может быть пустым")
    @Size(min = 2, max = 150, message = "Настоящее имя должно быть от 2 до 150 символов")
    private String realName;

    @Schema(description = "Биография", example = "Канадский певец и автор песен...")
    @NotBlank(message = "Биография не может быть пустой")
    @Size(max = 5000, message = "Биография не может превышать 5000 символов")
    private String bio;

    @Schema(description = "Дата рождения", example = "1990-02-16")
    @Past(message = "Дата рождения должна быть в прошлом")
    @NotNull(message = "Дата рождения не может быть пустой")
    private LocalDate birthDate;

    @Schema(description = "Ссылка на VK", example = "https://vk.com/weeknd")
    private String vkUrl;

    @Schema(description = "Ссылка на Instagram", example = "https://instagram.com/theweeknd")
    private String instagramUrl;

    @Schema(description = "Ссылка на YouTube", example = "https://youtube.com/@theweeknd")
    private String youtubeUrl;

    @Schema(description = "Ссылка на Telegram", example = "https://t.me/weeknd")
    private String telegramUrl;

    @Schema(description = "URL фото", example = "https://example.com/weeknd.jpg")
    private String photoUrl;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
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
}
