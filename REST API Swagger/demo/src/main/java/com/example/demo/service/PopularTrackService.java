package com.example.demo.service;

import com.example.demo.model.PopularTrackModel;
import com.example.demo.model.TrackModel;

import java.util.List;
import java.util.Optional;

public interface PopularTrackService {

    List<PopularTrackModel> findAll();

    Optional<PopularTrackModel> findById(int id);

    List<PopularTrackModel> findByPeriod(String period);

    List<PopularTrackModel> findByPosition(int position);

    List<PopularTrackModel> getTopTracksByPeriod(String period, int limit);

    PopularTrackModel addPopularTrack(PopularTrackModel popularTrack);

    PopularTrackModel updatePopularTrack(PopularTrackModel popularTrack);

    void deletePopularTrack(int id);

    void deleteByTrackId(int trackId);

    void deleteByPeriod(String period);

    List<PopularTrackModel> search(String searchTerm);

    List<PopularTrackModel> findWithPagination(int page, int size);

    int getTotalCount();

    List<PopularTrackModel> findByTrack(TrackModel track);

}