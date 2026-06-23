package com.example.demo.service;

import com.example.demo.model.Role;
import com.example.demo.model.UserModel;
import org.springframework.security.core.userdetails.UserDetailsService;
import java.util.List;
import java.util.Optional;

public interface UserService extends UserDetailsService {

    List<UserModel> findAll();

    Optional<UserModel> findById(int id);

    Optional<UserModel> findByEmail(String email);

    Optional<UserModel> findByUsername(String username);

    List<UserModel> findByRole(Role role);

    UserModel addUser(UserModel user);

    UserModel updateUser(UserModel user);

    void deleteUser(int id);

    List<UserModel> search(String searchTerm);

    List<UserModel> searchByUsername(String username);

    List<UserModel> findWithPagination(int page, int size);

    int getTotalCount();

    void updateLastLogin(int userId);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);
}