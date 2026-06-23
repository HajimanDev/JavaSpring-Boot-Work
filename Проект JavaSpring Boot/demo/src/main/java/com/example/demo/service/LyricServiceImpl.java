package com.example.demo.service;

import com.example.demo.model.LyricModel;
import com.example.demo.repository.LyricRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class LyricServiceImpl implements LyricService {

    @Autowired
    private LyricRepository lyricRepository;

    @Override
    public List<LyricModel> findAll() {
        return lyricRepository.findAll();
    }

    @Override
    public Optional<LyricModel> findById(int id) {
        return lyricRepository.findById(id);
    }

    @Override
    public Optional<LyricModel> findByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return Optional.empty();
        }
        return lyricRepository.findByNameTextIgnoreCase(name.trim());
    }

    @Override
    public List<LyricModel> findByArtist(String artistName) {
        if (artistName == null || artistName.trim().isEmpty()) {
            return findAll();
        }
        return lyricRepository.findByArtistNameContainingIgnoreCase(artistName.trim());
    }

    @Override
    public List<LyricModel> findByLanguage(String language) {
        if (language == null || language.trim().isEmpty()) {
            return findAll();
        }
        return lyricRepository.findByLanguageContainingIgnoreCase(language.trim());
    }

    @Override
    @Transactional
    public LyricModel addLyric(@Valid LyricModel lyric) {
        if (lyric.getLanguage() == null || lyric.getLanguage().trim().isEmpty()) {
            lyric.setLanguage("Не указан");
        }
        return lyricRepository.save(lyric);
    }

    @Override
    @Transactional
    public LyricModel updateLyric(@Valid LyricModel lyric) {
        if (!lyricRepository.existsById(lyric.getId())) {
            throw new RuntimeException("Текст с ID " + lyric.getId() + " не найден");
        }
        if (lyric.getLanguage() == null || lyric.getLanguage().trim().isEmpty()) {
            lyric.setLanguage("Не указан");
        }
        return lyricRepository.save(lyric);
    }

    @Override
    @Transactional
    public void deleteLyric(int id) {
        if (!lyricRepository.existsById(id)) {
            throw new RuntimeException("Текст с ID " + id + " не найден");
        }
        lyricRepository.deleteById(id);
    }

    @Override
    public List<LyricModel> search(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return findAll();
        }
        return lyricRepository.searchAllFields(searchTerm.trim());
    }

    @Override
    public List<LyricModel> searchByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return findAll();
        }
        return lyricRepository.findByNameTextContainingIgnoreCase(name.trim());
    }

    @Override
    public List<LyricModel> findWithPagination(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return lyricRepository.findAll(pageable).getContent();
    }

    @Override
    public int getTotalCount() {
        return (int) lyricRepository.count();
    }
}