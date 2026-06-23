package com.example.demo.controller;

import com.example.demo.dto.request.RoleRequestDto;
import com.example.demo.dto.response.RoleResponseDto;
import com.example.demo.mapper.RoleMapper;
import com.example.demo.model.RoleModel;
import com.example.demo.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/roles")
@Tag(name = "Role API", description = "Управление ролями пользователей")
@SecurityRequirement(name = "bearer-jwt")
public class RoleController {

    @Autowired
    private RoleService roleService;

    @Autowired
    private RoleMapper roleMapper;

    @Operation(summary = "Получить все роли")
    @GetMapping
    public ResponseEntity<List<RoleResponseDto>> getAll() {
        List<RoleResponseDto> roles = roleService.findAll()
                .stream()
                .map(roleMapper::toResponseDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(roles);
    }

    @Operation(summary = "Получить роль по ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Роль найдена"),
            @ApiResponse(responseCode = "404", description = "Роль не найдена")
    })
    @GetMapping("/{id}")
    public ResponseEntity<RoleResponseDto> getById(@PathVariable int id) {
        return roleService.findById(id)
                .map(roleMapper::toResponseDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Создать новую роль")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Роль создана"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации"),
            @ApiResponse(responseCode = "409", description = "Роль с таким названием уже существует")
    })
    @PostMapping
    public ResponseEntity<RoleResponseDto> create(@Valid @RequestBody RoleRequestDto request) {
        RoleModel entity = roleMapper.toEntity(request);
        RoleModel saved = roleService.addRole(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(roleMapper.toResponseDto(saved));
    }

    @Operation(summary = "Обновить роль")
    @PutMapping("/{id}")
    public ResponseEntity<RoleResponseDto> update(
            @PathVariable int id,
            @Valid @RequestBody RoleRequestDto request) {
        if (roleService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        request.setId(id);
        RoleModel entity = roleMapper.toEntity(request);
        RoleModel updated = roleService.updateRole(entity);
        return ResponseEntity.ok(roleMapper.toResponseDto(updated));
    }

    @Operation(summary = "Удалить роль")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Роль удалена"),
            @ApiResponse(responseCode = "404", description = "Роль не найдена"),
            @ApiResponse(responseCode = "400", description = "Системные роли (ADMIN, USER) нельзя удалить")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        if (roleService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        roleService.deleteRole(id);
        return ResponseEntity.noContent().build();
    }
}