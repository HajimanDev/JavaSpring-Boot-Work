package com.example.demo.repository;

import com.example.demo.model.LyricModel;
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
public interface TrackRepository extends JpaRepository<TrackModel, Integer> {

    Optional<TrackModel> findByTitle(String title);

    Optional<TrackModel> findByTitleIgnoreCase(String title);

    List<TrackModel> findByTitleContainingIgnoreCase(String title);


    List<TrackModel> findByLyricId(int lyricId);

    Optional<TrackModel> findByLyric(LyricModel lyric);

    @Query("SELECT t FROM TrackModel t WHERE " +
            "CAST(t.id AS string) LIKE CONCAT('%', :search, '%') OR " +
            "LOWER(t.title) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "CAST(t.duration AS string) LIKE CONCAT('%', :search, '%') OR " +
            "CAST(t.lyric.id AS string) LIKE CONCAT('%', :search, '%')")
    List<TrackModel> searchAllFields(@Param("search") String search);

    Page<TrackModel> findAll(Pageable pageable);
}