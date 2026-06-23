package com.example.demo.mapper;

import com.example.demo.dto.request.GenreRequestDto;
import com.example.demo.dto.response.GenreResponseDto;
import com.example.demo.model.GenreModel;
import org.springframework.stereotype.Component;

@Component
public class GenreMapper {

    public GenreModel toEntity(GenreRequestDto dto) {
        if (dto == null) return null;

        GenreModel entity = new GenreModel();
        if (dto.getId() != null) {
            entity.setId(dto.getId());
        }
        entity.setName(dto.getName());

        return entity;
    }

    public GenreResponseDto toResponseDto(GenreModel entity) {
        if (entity == null) return null;

        GenreResponseDto dto = new GenreResponseDto();
        dto.setId(entity.getId());
        dto.setName(entity.getName());

        return dto;
    }
}