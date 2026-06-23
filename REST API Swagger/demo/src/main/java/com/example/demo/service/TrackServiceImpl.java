package com.example.demo.service;

import com.example.demo.model.TrackModel;
import com.example.demo.repository.TrackRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class TrackServiceImpl implements TrackService {

    @Autowired
    private TrackRepository trackRepository;

    @Override
    public List<TrackModel> findAll() {
        return trackRepository.findAll();
    }

    @Override
    public Optional<TrackModel> findById(int id) {
        return trackRepository.findById(id);
    }

    @Override
    public Optional<TrackModel> findByTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            return Optional.empty();
        }
        return trackRepository.findByTitleIgnoreCase(title.trim());
    }

    @Override
    public List<TrackModel> findByLyricId(int lyricId) {
        return trackRepository.findByLyricId(lyricId);
    }

    @Override
    @Transactional
    public TrackModel addTrack(@Valid TrackModel track) {
        if (track.getAudioUrl() == null || track.getAudioUrl().trim().isEmpty()) {
            track.setAudioUrl("Не указано");
        }
        if (track.getCoverUrl() == null || track.getCoverUrl().trim().isEmpty()) {
            track.setCoverUrl("https://default-cover.url/default.jpg");
        }
        if (track.getReleaseDate() == null) {
            track.setReleaseDate(LocalDate.now());
        }
        return trackRepository.save(track);
    }

    @Override
    public List<TrackModel> findAllById(List<Integer> ids) {
        return trackRepository.findAllById(ids);
    }

    @Override
    @Transactional
    public TrackModel updateTrack(@Valid TrackModel track) {
        if (!trackRepository.existsById(track.getId())) {
            throw new RuntimeException("Трек с ID " + track.getId() + " не найден");
        }
        if (track.getAudioUrl() == null || track.getAudioUrl().trim().isEmpty()) {
            track.setAudioUrl("Не указано");
        }
        if (track.getCoverUrl() == null || track.getCoverUrl().trim().isEmpty()) {
            track.setCoverUrl("https://default-cover.url/default.jpg");
        }
        if (track.getReleaseDate() == null) {
            track.setReleaseDate(LocalDate.now());
        }
        return trackRepository.save(track);
    }

    @Override
    @Transactional
    public void deleteTrack(int id) {
        if (!trackRepository.existsById(id)) {
            throw new RuntimeException("Трек с ID " + id + " не найден");
        }
        trackRepository.deleteById(id);
    }

    @Override
    public List<TrackModel> search(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return findAll();
        }
        return trackRepository.searchAllFields(searchTerm.trim());
    }

    @Override
    public List<TrackModel> searchByTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            return findAll();
        }
        return trackRepository.findByTitleContainingIgnoreCase(title.trim());
    }

    @Override
    public List<TrackModel> findWithPagination(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return trackRepository.findAll(pageable).getContent();
    }

    @Override
    public int getTotalCount() {
        return (int) trackRepository.count();
    }
}