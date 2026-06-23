package com.example.demo.service;

import com.example.demo.model.UserActivityModel;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface UserActivityService {

    List<UserActivityModel> findAll();

    Optional<UserActivityModel> findById(int id);

    List<UserActivityModel> findByUserId(int activUserId);

    List<UserActivityModel> findByTrackId(int trackId);

    List<UserActivityModel> findByDateRange(LocalDateTime start, LocalDateTime end);

    List<UserActivityModel> findRecentActivities(int limit);

    List<UserActivityModel> findUserTopTracks(int activUserId, int limit);

    UserActivityModel addUserActivity(UserActivityModel activity);

    UserActivityModel updateUserActivity(UserActivityModel activity);

    void deleteUserActivity(int id);

    void deleteByUserId(int activUserId);

    void deleteByTrackId(int trackId);

    List<UserActivityModel> search(String searchTerm);

    List<UserActivityModel> findWithPagination(int page, int size);

    int getTotalCount();
}