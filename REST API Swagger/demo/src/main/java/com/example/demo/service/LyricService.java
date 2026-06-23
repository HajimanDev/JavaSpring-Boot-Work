package com.example.demo.service;

import com.example.demo.model.LyricModel;
import java.util.List;
import java.util.Optional;

public interface LyricService {

    List<LyricModel> findAll();

    Optional<LyricModel> findById(int id);

    Optional<LyricModel> findByName(String name);

    List<LyricModel> findByArtist(String artistName);

    List<LyricModel> findByLanguage(String language);

    LyricModel addLyric(LyricModel lyric);

    LyricModel updateLyric(LyricModel lyric);

    void deleteLyric(int id);

    List<LyricModel> search(String searchTerm);

    List<LyricModel> searchByName(String name);

    List<LyricModel> findWithPagination(int page, int size);

    int getTotalCount();
}