package com.example.demo.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Запрос на создание или обновление роли")
public class RoleRequestDto {

    @Schema(description = "ID роли (только для обновления)", example = "1")
    private Integer id;

    @Schema(description = "Название роли", example = "ADMIN", required = true)
    @NotBlank(message = "Название роли не может быть пустым")
    @Size(min = 2, max = 50, message = "Название роли должно быть от 2 до 50 символов")
    @Pattern(regexp = "^[A-Z][A-Z0-9_]*$", message = "Название роли должно быть в верхнем регистре")
    private String name;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}