package com.example.demo.mapper;

import com.example.demo.dto.request.UserRequestDto;
import com.example.demo.dto.response.UserResponseDto;
import com.example.demo.model.RoleModel;
import com.example.demo.model.UserModel;
import com.example.demo.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class UserMapper {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public UserModel toEntity(UserRequestDto dto) {
        if (dto == null) return null;

        UserModel entity = new UserModel();
        if (dto.getId() != null) {
            entity.setId(dto.getId());
        }
        entity.setEmail(dto.getEmail());
        entity.setUserName(dto.getUserName());
        entity.setAvatarUrl(dto.getAvatarUrl());
        entity.setCreatedAt(LocalDateTime.now());

        if (dto.getPasswordHash() != null) {
            entity.setPasswordHash(passwordEncoder.encode(dto.getPasswordHash()));
        }

        if (dto.getRoleId() != null) {
            roleRepository.findById(dto.getRoleId()).ifPresent(entity::setRole);
        } else {
            roleRepository.findById(2).ifPresent(entity::setRole);
        }

        return entity;
    }

    public UserResponseDto toResponseDto(UserModel entity) {
        if (entity == null) return null;

        UserResponseDto dto = new UserResponseDto();
        dto.setId(entity.getId());
        dto.setEmail(entity.getEmail());
        dto.setUserName(entity.getUserName());
        dto.setAvatarUrl(entity.getAvatarUrl());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setLastLogin(entity.getLastLogin());

        if (entity.getRole() != null) {
            dto.setRoleName(entity.getRole().getName());
        }

        return dto;
    }
}