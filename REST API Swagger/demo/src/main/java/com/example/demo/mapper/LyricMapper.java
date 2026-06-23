package com.example.demo.mapper;

import com.example.demo.dto.request.LyricRequestDto;
import com.example.demo.dto.response.LyricResponseDto;
import com.example.demo.model.LyricModel;
import com.example.demo.model.TrackModel;
import com.example.demo.repository.TrackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class LyricMapper {

    @Autowired
    private TrackRepository trackRepository;

    public LyricModel toEntity(LyricRequestDto dto) {
        if (dto == null) return null;

        LyricModel entity = new LyricModel();
        if (dto.getId() != null) {
            entity.setId(dto.getId());
        }
        entity.setNameText(dto.getNameText());
        entity.setText(dto.getText());
        entity.setLanguage(dto.getLanguage());
        entity.setArtistName(dto.getArtistName());

        if (dto.getTrackId() != null) {
            trackRepository.findById(dto.getTrackId()).ifPresent(entity::setTrack);
        }

        return entity;
    }

    public LyricResponseDto toResponseDto(LyricModel entity) {
        if (entity == null) return null;

        LyricResponseDto dto = new LyricResponseDto();
        dto.setId(entity.getId());
        dto.setNameText(entity.getNameText());
        dto.setText(entity.getText());
        dto.setLanguage(entity.getLanguage());
        dto.setArtistName(entity.getArtistName());

        return dto;
    }
}