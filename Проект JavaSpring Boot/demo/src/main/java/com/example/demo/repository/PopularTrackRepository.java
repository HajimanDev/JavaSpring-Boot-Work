package com.example.demo.repository;

import com.example.demo.model.PopularTrackModel;
import com.example.demo.model.TrackModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PopularTrackRepository extends JpaRepository<PopularTrackModel, Integer> {

    List<PopularTrackModel> findByTrackId(int trackId);

    List<PopularTrackModel> findByPeriod(String period);

    List<PopularTrackModel> findByPosition(int position);

    List<PopularTrackModel> findByPeriodOrderByPositionAsc(String period);

    @Query("SELECT p FROM PopularTrackModel p WHERE " +
            "CAST(p.id AS string) LIKE CONCAT('%', :search, '%') OR " +
            "CAST(p.track.id AS string) LIKE CONCAT('%', :search, '%') OR " +
            "CAST(p.position AS string) LIKE CONCAT('%', :search, '%') OR " +
            "LOWER(p.period) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<PopularTrackModel> searchAllFields(@Param("search") String search);

    void deleteByTrackId(int trackId);

    void deleteByPeriod(String period);

    List<PopularTrackModel> findByTrack(TrackModel track);

    Page<PopularTrackModel> findAll(Pageable pageable);
}