package com.example.demo.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Ответ с JWT токеном после успешного входа")
public class AuthResponseDto {

    @Schema(description = "JWT токен доступа", example = "eyJhbGciOiJIUzUxMiJ9.eyJzdWI...")
    private String token;

    @Schema(description = "Тип токена", example = "Bearer")
    private String type = "Bearer";

    @Schema(description = "Email пользователя", example = "admin@example.com")
    private String email;

    @Schema(description = "Имя пользователя", example = "admin")
    private String username;

    @Schema(description = "Роль пользователя", example = "ADMIN")
    private String role;

    public AuthResponseDto(String token, String email, String username, String role) {
        this.token = token;
        this.email = email;
        this.username = username;
        this.role = role;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}