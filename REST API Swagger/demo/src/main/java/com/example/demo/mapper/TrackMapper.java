package com.example.demo.mapper;

import com.example.demo.dto.request.TrackRequestDto;
import com.example.demo.dto.response.TrackResponseDto;
import com.example.demo.model.ArtistModel;
import com.example.demo.model.GenreModel;
import com.example.demo.model.LyricModel;
import com.example.demo.model.TrackModel;
import com.example.demo.repository.ArtistRepository;
import com.example.demo.repository.GenreRepository;
import com.example.demo.repository.LyricRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.stream.Collectors;

@Component
public class TrackMapper {

    @Autowired
    private ArtistRepository artistRepository;

    @Autowired
    private GenreRepository genreRepository;

    @Autowired
    private LyricRepository lyricRepository;

    public TrackModel toEntity(TrackRequestDto dto) {
        if (dto == null) return null;

        TrackModel entity = new TrackModel();
        if (dto.getId() != null) {
            entity.setId(dto.getId());
        }
        entity.setTitle(dto.getTitle());
        entity.setDuration(dto.getDuration());
        entity.setAudioUrl(dto.getAudioUrl());
        entity.setCoverUrl(dto.getCoverUrl());
        entity.setReleaseDate(dto.getReleaseDate());
        entity.setCreatedAt(LocalDateTime.now());

        if (dto.getLyricId() != null) {
            lyricRepository.findById(dto.getLyricId()).ifPresent(entity::setLyric);
        }

        if (dto.getArtistIds() != null && !dto.getArtistIds().isEmpty()) {
            entity.setArtists(dto.getArtistIds().stream()
                    .map(artistRepository::findById)
                    .filter(java.util.Optional::isPresent)
                    .map(java.util.Optional::get)
                    .collect(Collectors.toList()));
        } else {
            entity.setArtists(new ArrayList<>());
        }

        if (dto.getGenreIds() != null && !dto.getGenreIds().isEmpty()) {
            entity.setGenres(dto.getGenreIds().stream()
                    .map(genreRepository::findById)
                    .filter(java.util.Optional::isPresent)
                    .map(java.util.Optional::get)
                    .collect(Collectors.toList()));
        } else {
            entity.setGenres(new ArrayList<>());
        }

        return entity;
    }

    public TrackResponseDto toResponseDto(TrackModel entity) {
        if (entity == null) return null;

        TrackResponseDto dto = new TrackResponseDto();
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setDuration(entity.getDuration());
        dto.setAudioUrl(entity.getAudioUrl());
        dto.setCoverUrl(entity.getCoverUrl());
        dto.setReleaseDate(entity.getReleaseDate());
        dto.setCreatedAt(entity.getCreatedAt());

        return dto;
    }
}