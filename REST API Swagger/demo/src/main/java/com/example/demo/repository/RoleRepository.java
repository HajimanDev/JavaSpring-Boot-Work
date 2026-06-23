package com.example.demo.repository;

import com.example.demo.model.RoleModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<RoleModel, Integer> {

    Optional<RoleModel> findByName(String name);

    Optional<RoleModel> findByNameIgnoreCase(String name);

    List<RoleModel> findByNameContainingIgnoreCase(String name);

    boolean existsByNameIgnoreCase(String name);

    @Query("SELECT r FROM RoleModel r WHERE " +
            "CAST(r.id AS string) LIKE CONCAT('%', :search, '%') OR " +
            "LOWER(r.name) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<RoleModel> searchAllFields(@Param("search") String search);

    Page<RoleModel> findAll(Pageable pageable);
}