package com.example.demo.repository;

import com.example.demo.model.Role;
import com.example.demo.model.UserModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<UserModel, Integer> {

    Optional<UserModel> findByEmail(String email);

    Optional<UserModel> findByEmailIgnoreCase(String email);

    Optional<UserModel> findByUserName(String username);

    Optional<UserModel> findByUserNameIgnoreCase(String username);

    List<UserModel> findByRole(Role role);

    List<UserModel> findByUserNameContainingIgnoreCase(String username);

    boolean existsByEmail(String email);

    boolean existsByUserName(String userName);

    @Query("SELECT u FROM UserModel u WHERE " +
            "CAST(u.id AS string) LIKE CONCAT('%', :search, '%') OR " +
            "LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(u.userName) LIKE LOWER(CONCAT('%', :search, '%'))")
    List<UserModel> searchAllFields(@Param("search") String search);

    Page<UserModel> findAll(Pageable pageable);
}