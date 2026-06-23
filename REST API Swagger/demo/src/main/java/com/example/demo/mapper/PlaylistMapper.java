package com.example.demo.mapper;

import com.example.demo.dto.request.PlaylistRequestDto;
import com.example.demo.dto.response.PlaylistResponseDto;
import com.example.demo.dto.response.TrackResponseDto;
import com.example.demo.model.PlaylistModel;
import com.example.demo.model.TrackModel;
import com.example.demo.repository.TrackRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class PlaylistMapper {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TrackRepository trackRepository;

    @Autowired
    private TrackMapper trackMapper;

    public PlaylistModel toEntity(PlaylistRequestDto dto) {
        if (dto == null) return null;

        PlaylistModel entity = new PlaylistModel();

        if (dto.getId() != null) {
            entity.setId(dto.getId());
        }

        if (dto.getPlaylistType() != null) {
            entity.setPlaylistType(PlaylistModel.PlaylistType.valueOf(dto.getPlaylistType()));
        }

        entity.setName(dto.getName());
        entity.setDescription(dto.getDescription());
        entity.setCoverUrl(dto.getCoverUrl());
        entity.setReleaseDate(dto.getReleaseDate());
        entity.setPublic(dto.isPublic());

        if (dto.getUserId() != null) {
            entity.setUser(userRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new RuntimeException("Пользователь с ID " + dto.getUserId() + " не найден")));
        } else {
            throw new RuntimeException("userId не может быть null");
        }

        if (dto.getTrackIds() != null && !dto.getTrackIds().isEmpty()) {
            entity.setTracks(dto.getTrackIds().stream()
                    .map(trackId -> trackRepository.findById(trackId)
                            .orElseThrow(() -> new RuntimeException("Трек с ID " + trackId + " не найден")))
                    .collect(Collectors.toList()));
        }

        return entity;
    }

    public PlaylistResponseDto toResponseDto(PlaylistModel entity) {
        if (entity == null) return null;

        PlaylistResponseDto dto = new PlaylistResponseDto();
        dto.setId(entity.getId());
        dto.setPlaylistType(entity.getPlaylistType() != null ? entity.getPlaylistType().getValue() : null);
        dto.setName(entity.getName());
        dto.setDescription(entity.getDescription());
        dto.setCoverUrl(entity.getCoverUrl());
        dto.setReleaseDate(entity.getReleaseDate());
        dto.setPublic(entity.isPublic());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());

        if (entity.getUser() != null) {
            dto.setUserId(entity.getUser().getId());
            dto.setUsername(entity.getUser().getUserName());
        }

        if (entity.getTracks() != null && !entity.getTracks().isEmpty()) {
            dto.setTracks(entity.getTracks().stream()
                    .map(trackMapper::toResponseDto)
                    .collect(Collectors.toList()));
        }

        return dto;
    }
}