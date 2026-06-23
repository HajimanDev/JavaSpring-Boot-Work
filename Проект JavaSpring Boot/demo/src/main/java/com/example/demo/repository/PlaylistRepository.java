package com.example.demo.repository;

import com.example.demo.model.PlaylistModel;
import com.example.demo.model.PlaylistModel.PlaylistType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PlaylistRepository extends JpaRepository<PlaylistModel, Integer> {

    List<PlaylistModel> findByNameContainingIgnoreCase(String name);

    List<PlaylistModel> findByUserId(int userId);

    List<PlaylistModel> findByPlaylistType(PlaylistType playlistType);

    List<PlaylistModel> findByIsPublicTrue();

    @Query("SELECT p FROM PlaylistModel p WHERE " +
            "LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(p.description) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "CAST(p.user.id AS string) LIKE CONCAT('%', :search, '%')")
    List<PlaylistModel> searchAllFields(@Param("search") String search);

    Page<PlaylistModel> findAll(Pageable pageable);

    @Query("SELECT p FROM PlaylistModel p LEFT JOIN FETCH p.tracks WHERE p.id = :id")
    Optional<PlaylistModel> findByIdWithTracks(@Param("id") int id);
}