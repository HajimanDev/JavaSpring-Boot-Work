package com.example.demo.repository;

import com.example.demo.model.UserActivityModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface UserActivityRepository extends JpaRepository<UserActivityModel, Integer> {

    List<UserActivityModel> findByUserForActivId(int userForActivId);

    List<UserActivityModel> findByTrackId(int trackId);

    List<UserActivityModel> findByListenedAtBetween(LocalDateTime start, LocalDateTime end);

    List<UserActivityModel> findByUserForActivIdOrderByListenedAtDesc(int userForActivId);

    @Query("SELECT u FROM UserActivityModel u WHERE " +
            "CAST(u.id AS string) LIKE CONCAT('%', :search, '%') OR " +
            "CAST(u.userForActiv.id AS string) LIKE CONCAT('%', :search, '%') OR " +
            "CAST(u.track.id AS string) LIKE CONCAT('%', :search, '%') OR " +
            "CAST(u.listenedSeconds AS string) LIKE CONCAT('%', :search, '%')")
    List<UserActivityModel> searchAllFields(@Param("search") String search);

    @Query("SELECT u FROM UserActivityModel u WHERE u.userForActiv.id = :userId ORDER BY u.listenedSeconds DESC")
    List<UserActivityModel> findUserTopTracks(@Param("userId") int userId, Pageable pageable);

    void deleteByUserForActivId(int userForActivId);

    void deleteByTrackId(int trackId);

    Page<UserActivityModel> findAll(Pageable pageable);
}