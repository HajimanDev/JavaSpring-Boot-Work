package com.example.demo.mapper;

import com.example.demo.dto.request.PopularTrackRequestDto;
import com.example.demo.dto.response.PopularTrackResponseDto;
import com.example.demo.model.PopularTrackModel;
import com.example.demo.repository.TrackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class PopularTrackMapper {

    @Autowired
    private TrackRepository trackRepository;

    public PopularTrackModel toEntity(PopularTrackRequestDto dto) {
        if (dto == null) return null;

        PopularTrackModel entity = new PopularTrackModel();
        if (dto.getId() != null) {
            entity.setId(dto.getId());
        }
        entity.setPosition(dto.getPosition());
        entity.setPeriod(dto.getPeriod());

        if (dto.getTrackId() != null) {
            entity.setTrack(trackRepository.findById(dto.getTrackId())
                    .orElseThrow(() -> new RuntimeException("Трек с ID " + dto.getTrackId() + " не найден")));
        }

        return entity;
    }

    public PopularTrackResponseDto toResponseDto(PopularTrackModel entity) {
        if (entity == null) return null;

        PopularTrackResponseDto dto = new PopularTrackResponseDto();
        dto.setId(entity.getId());
        dto.setPosition(entity.getPosition());
        dto.setPeriod(entity.getPeriod());
        dto.setMedal(entity.getMedal());
        dto.setCalculatedAt(entity.getCalculatedAt());

        if (entity.getTrack() != null) {
            dto.setTrackId(entity.getTrack().getId());
            dto.setTrackTitle(entity.getTrack().getTitle());
        }

        return dto;
    }
}