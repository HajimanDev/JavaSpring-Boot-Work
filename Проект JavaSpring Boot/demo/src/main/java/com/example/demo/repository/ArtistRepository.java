package com.example.demo.repository;

import com.example.demo.model.ArtistModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ArtistRepository extends JpaRepository<ArtistModel, Integer> {

    Optional<ArtistModel> findByName(String name);

    List<ArtistModel> findByNameContainingIgnoreCase(String name);

    List<ArtistModel> findByRealNameContainingIgnoreCase(String realName);

    @Query("SELECT a FROM ArtistModel a WHERE " +
            "LOWER(a.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(a.realName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(a.bio) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<ArtistModel> searchAllFields(@Param("search") String search);

    Page<ArtistModel> findAll(Pageable pageable);
}