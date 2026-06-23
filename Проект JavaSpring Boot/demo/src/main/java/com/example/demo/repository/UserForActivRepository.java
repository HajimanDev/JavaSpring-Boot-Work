package com.example.demo.repository;

import com.example.demo.model.UserForActivModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserForActivRepository extends JpaRepository<UserForActivModel, Integer> {

    Optional<UserForActivModel> findByActivEmail(String email);

    Optional<UserForActivModel> findByActivEmailIgnoreCase(String email);

    Optional<UserForActivModel> findByActivUsername(String username);

    Optional<UserForActivModel> findByActivUsernameIgnoreCase(String username);

    List<UserForActivModel> findByActivUsernameContainingIgnoreCase(String username);

    @Query("SELECT u FROM UserForActivModel u WHERE " +
            "CAST(u.id AS string) LIKE CONCAT('%', :search, '%') OR " +
            "LOWER(u.activEmail) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(u.activUsername) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<UserForActivModel> searchAllFields(@Param("search") String search);

    Page<UserForActivModel> findAll(Pageable pageable);
}