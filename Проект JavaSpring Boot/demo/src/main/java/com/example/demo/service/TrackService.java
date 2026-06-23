package com.example.demo.service;

import com.example.demo.model.TrackModel;
import java.util.List;
import java.util.Optional;

public interface TrackService {

    List<TrackModel> findAll();

    Optional<TrackModel> findById(int id);

    Optional<TrackModel> findByTitle(String title);

    List<TrackModel> findByLyricId(int lyricId);

    TrackModel addTrack(TrackModel track);

    TrackModel updateTrack(TrackModel track);

    List<TrackModel> findAllById(List<Integer> ids);

    void deleteTrack(int id);

    List<TrackModel> search(String searchTerm);

    List<TrackModel> searchByTitle(String title);

    List<TrackModel> findWithPagination(int page, int size);

    int getTotalCount();
}