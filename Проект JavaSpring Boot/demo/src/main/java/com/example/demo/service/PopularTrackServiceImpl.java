package com.example.demo.service;

import com.example.demo.model.PopularTrackModel;
import com.example.demo.model.TrackModel;
import com.example.demo.repository.PopularTrackRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class PopularTrackServiceImpl implements PopularTrackService {

    @Autowired
    private PopularTrackRepository popularTrackRepository;

    @Override
    public List<PopularTrackModel> findAll() {
        return popularTrackRepository.findAll();
    }

    @Override
    public Optional<PopularTrackModel> findById(int id) {
        return popularTrackRepository.findById(id);
    }


    @Override
    public List<PopularTrackModel> findByTrack(TrackModel track) {
        return popularTrackRepository.findByTrack(track);
    }



    @Override
    public List<PopularTrackModel> findByPeriod(String period) {
        if (period == null || period.isEmpty()) {
            return findAll();
        }
        return popularTrackRepository.findByPeriod(period);
    }

    @Override
    public List<PopularTrackModel> findByPosition(int position) {
        return popularTrackRepository.findByPosition(position);
    }

    @Override
    public List<PopularTrackModel> getTopTracksByPeriod(String period, int limit) {
        if (period == null || period.isEmpty()) {
            throw new RuntimeException("Период не может быть пустым");
        }
        if (limit <= 0) {
            limit = 10;
        }
        return popularTrackRepository.findByPeriodOrderByPositionAsc(period).stream()
                .limit(limit)
                .toList();
    }

    @Override
    @Transactional
    public PopularTrackModel addPopularTrack(@Valid PopularTrackModel popularTrack) {
        if (popularTrack.getPeriod() == null || popularTrack.getPeriod().isEmpty()) {
            popularTrack.setPeriod(PopularTrackModel.PERIOD_WEEKLY);
        }
        return popularTrackRepository.save(popularTrack);
    }

    @Override
    @Transactional
    public PopularTrackModel updatePopularTrack(@Valid PopularTrackModel popularTrack) {
        if (!popularTrackRepository.existsById(popularTrack.getId())) {
            throw new RuntimeException("Запись с ID " + popularTrack.getId() + " не найдена");
        }
        return popularTrackRepository.save(popularTrack);
    }

    @Override
    @Transactional
    public void deletePopularTrack(int id) {
        if (!popularTrackRepository.existsById(id)) {
            throw new RuntimeException("Запись с ID " + id + " не найдена");
        }
        popularTrackRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void deleteByTrackId(int trackId) {
        popularTrackRepository.deleteByTrackId(trackId);
    }

    @Override
    @Transactional
    public void deleteByPeriod(String period) {
        popularTrackRepository.deleteByPeriod(period);
    }

    @Override
    public List<PopularTrackModel> search(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return findAll();
        }
        return popularTrackRepository.searchAllFields(searchTerm.trim());
    }

    @Override
    public List<PopularTrackModel> findWithPagination(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return popularTrackRepository.findAll(pageable).getContent();
    }

    @Override
    public int getTotalCount() {
        return (int) popularTrackRepository.count();
    }
}