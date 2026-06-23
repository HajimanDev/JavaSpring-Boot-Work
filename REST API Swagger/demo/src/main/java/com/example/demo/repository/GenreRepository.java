package com.example.demo.repository;

import com.example.demo.model.GenreModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface GenreRepository extends JpaRepository<GenreModel, Integer> {

    Optional<GenreModel> findByName(String name);

    Optional<GenreModel> findByNameIgnoreCase(String name);

    List<GenreModel> findByNameContainingIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);

    @Query("SELECT g FROM GenreModel g WHERE LOWER(g.name) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<GenreModel> searchByName(@Param("search") String search);

    Page<GenreModel> findAll(Pageable pageable);
}