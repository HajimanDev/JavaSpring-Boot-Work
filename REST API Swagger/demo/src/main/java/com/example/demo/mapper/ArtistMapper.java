package com.example.demo.mapper;

import com.example.demo.dto.request.ArtistRequestDto;
import com.example.demo.dto.response.ArtistResponseDto;
import com.example.demo.model.ArtistModel;
import org.springframework.stereotype.Component;

@Component
public class ArtistMapper {

    public ArtistModel toEntity(ArtistRequestDto dto) {
        if (dto == null) return null;

        ArtistModel entity = new ArtistModel();
        if (dto.getId() != null) {
            entity.setId(dto.getId());
        }
        entity.setName(dto.getName());
        entity.setRealName(dto.getRealName());
        entity.setBio(dto.getBio());
        entity.setBirthDate(dto.getBirthDate());
        entity.setVkUrl(dto.getVkUrl());
        entity.setInstagramUrl(dto.getInstagramUrl());
        entity.setYoutubeUrl(dto.getYoutubeUrl());
        entity.setTelegramUrl(dto.getTelegramUrl());
        entity.setPhotoUrl(dto.getPhotoUrl());

        return entity;
    }

    public ArtistResponseDto toResponseDto(ArtistModel entity) {
        if (entity == null) return null;

        ArtistResponseDto dto = new ArtistResponseDto();
        dto.setId(entity.getId());
        dto.setName(entity.getName());
        dto.setRealName(entity.getRealName());
        dto.setBio(entity.getBio());
        dto.setBirthDate(entity.getBirthDate());
        dto.setVkUrl(entity.getVkUrl());
        dto.setInstagramUrl(entity.getInstagramUrl());
        dto.setYoutubeUrl(entity.getYoutubeUrl());
        dto.setTelegramUrl(entity.getTelegramUrl());
        dto.setPhotoUrl(entity.getPhotoUrl());

        return dto;
    }
}