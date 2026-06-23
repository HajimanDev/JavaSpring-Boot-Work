package com.example.demo.mapper;

import com.example.demo.dto.request.RoleRequestDto;
import com.example.demo.dto.response.RoleResponseDto;
import com.example.demo.model.RoleModel;
import org.springframework.stereotype.Component;

@Component
public class RoleMapper {

    public RoleModel toEntity(RoleRequestDto dto) {
        if (dto == null) return null;

        RoleModel entity = new RoleModel();
        if (dto.getId() != null) {
            entity.setId(dto.getId());
        }
        entity.setName(dto.getName());

        return entity;
    }

    public RoleResponseDto toResponseDto(RoleModel entity) {
        if (entity == null) return null;

        RoleResponseDto dto = new RoleResponseDto();
        dto.setId(entity.getId());
        dto.setName(entity.getName());

        return dto;
    }
}