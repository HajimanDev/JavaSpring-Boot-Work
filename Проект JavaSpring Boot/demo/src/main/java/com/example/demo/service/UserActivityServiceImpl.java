package com.example.demo.service;

import com.example.demo.model.UserActivityModel;
import com.example.demo.repository.UserActivityRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UserActivityServiceImpl implements UserActivityService {

    @Autowired
    private UserActivityRepository userActivityRepository;

    @Override
    public List<UserActivityModel> findAll() {
        return userActivityRepository.findAll();
    }

    @Override
    public Optional<UserActivityModel> findById(int id) {
        return userActivityRepository.findById(id);
    }

    @Override
    public List<UserActivityModel> findByUserId(int activUserId) {
        return userActivityRepository.findByUserForActivId(activUserId);
    }

    @Override
    public List<UserActivityModel> findByTrackId(int trackId) {
        return userActivityRepository.findByTrackId(trackId);
    }

    @Override
    public List<UserActivityModel> findByDateRange(LocalDateTime start, LocalDateTime end) {
        if (start == null || end == null) {
            throw new RuntimeException("Даты начала и окончания должны быть указаны");
        }
        return userActivityRepository.findByListenedAtBetween(start, end);
    }

    @Override
    public List<UserActivityModel> findRecentActivities(int limit) {
        if (limit <= 0) {
            limit = 10;
        }
        Pageable pageable = PageRequest.of(0, limit);
        return userActivityRepository.findAll(pageable).getContent();
    }

    @Override
    public List<UserActivityModel> findUserTopTracks(int activUserId, int limit) {
        if (limit <= 0) {
            limit = 10;
        }
        Pageable pageable = PageRequest.of(0, limit);
        return userActivityRepository.findUserTopTracks(activUserId, pageable);
    }

    @Override
    @Transactional
    public UserActivityModel addUserActivity(@Valid UserActivityModel activity) {
        return userActivityRepository.save(activity);
    }

    @Override
    @Transactional
    public UserActivityModel updateUserActivity(@Valid UserActivityModel activity) {
        if (!userActivityRepository.existsById(activity.getId())) {
            throw new RuntimeException("Активность с ID " + activity.getId() + " не найдена");
        }
        return userActivityRepository.save(activity);
    }

    @Override
    @Transactional
    public void deleteUserActivity(int id) {
        if (!userActivityRepository.existsById(id)) {
            throw new RuntimeException("Активность с ID " + id + " не найдена");
        }
        userActivityRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void deleteByUserId(int activUserId) {
        userActivityRepository.deleteByUserForActivId(activUserId);
    }

    @Override
    @Transactional
    public void deleteByTrackId(int trackId) {
        userActivityRepository.deleteByTrackId(trackId);
    }

    @Override
    public List<UserActivityModel> search(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return findAll();
        }
        return userActivityRepository.searchAllFields(searchTerm.trim());
    }

    @Override
    public List<UserActivityModel> findWithPagination(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return userActivityRepository.findAll(pageable).getContent();
    }

    @Override
    public int getTotalCount() {
        return (int) userActivityRepository.count();
    }
}