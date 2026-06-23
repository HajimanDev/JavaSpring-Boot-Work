package com.example.demo.repository;

import com.example.demo.model.LyricModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface LyricRepository extends JpaRepository<LyricModel, Integer> {

    Optional<LyricModel> findByNameText(String nameText);

    Optional<LyricModel> findByNameTextIgnoreCase(String nameText);

    List<LyricModel> findByNameTextContainingIgnoreCase(String nameText);

    List<LyricModel> findByArtistNameContainingIgnoreCase(String artistName);

    List<LyricModel> findByLanguageContainingIgnoreCase(String language);

    @Query("SELECT l FROM LyricModel l WHERE " +
            "LOWER(l.nameText) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(l.artistName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(l.language) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<LyricModel> searchAllFields(@Param("search") String search);

    Page<LyricModel> findAll(Pageable pageable);
}