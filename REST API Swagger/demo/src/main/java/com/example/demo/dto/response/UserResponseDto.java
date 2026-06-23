package com.example.demo.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;

@Schema(description = "Ответ с данными пользователя")
public class UserResponseDto {

    @Schema(description = "Уникальный ID", example = "1")
    private int id;

    @Schema(description = "Email", example = "user@example.com")
    private String email;

    @Schema(description = "Имя пользователя", example = "john_doe")
    private String userName;

    @Schema(description = "URL аватара", example = "https://example.com/avatar.jpg")
    private String avatarUrl;

    @Schema(description = "Название роли", example = "USER")
    private String roleName;

    @Schema(description = "Дата регистрации")
    private LocalDateTime createdAt;

    @Schema(description = "Дата последнего входа")
    private LocalDateTime lastLogin;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }
    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }
    public String getRoleName() { return roleName; }
    public void setRoleName(String roleName) { this.roleName = roleName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getLastLogin() { return lastLogin; }
    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }
}