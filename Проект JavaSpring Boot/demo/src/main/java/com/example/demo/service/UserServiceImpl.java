package com.example.demo.service;

import com.example.demo.model.Role;
import com.example.demo.model.UserModel;
import com.example.demo.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь с email " + email + " не найден"));
    }

    @Override
    public List<UserModel> findAll() {
        return userRepository.findAll();
    }

    @Override
    public Optional<UserModel> findById(int id) {
        return userRepository.findById(id);
    }

    @Override
    public Optional<UserModel> findByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return Optional.empty();
        }
        return userRepository.findByEmailIgnoreCase(email.trim());
    }

    @Override
    public Optional<UserModel> findByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return Optional.empty();
        }
        return userRepository.findByUserNameIgnoreCase(username.trim());
    }

    @Override
    public List<UserModel> findByRole(Role role) {
        return userRepository.findByRole(role);
    }

    @Override
    @Transactional
    public UserModel addUser(@Valid UserModel user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Пользователь с email " + user.getEmail() + " уже существует");
        }
        if (userRepository.existsByUserName(user.getUserName())) {
            throw new RuntimeException("Пользователь с именем " + user.getUserName() + " уже существует");
        }

        user.setPasswordHash(passwordEncoder.encode(user.getPassword()));

        if (user.getAvatarUrl() == null || user.getAvatarUrl().trim().isEmpty()) {
            user.setAvatarUrl("https://default-avatar.url/default.jpg");
        }

        return userRepository.save(user);
    }

    @Override
    @Transactional
    public UserModel updateUser(@Valid UserModel user) {
        if (!userRepository.existsById(user.getId())) {
            throw new RuntimeException("Пользователь с ID " + user.getId() + " не найден");
        }
        return userRepository.save(user);
    }

    @Override
    @Transactional
    public void deleteUser(int id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("Пользователь с ID " + id + " не найден");
        }
        userRepository.deleteById(id);
    }

    @Override
    public List<UserModel> search(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return findAll();
        }
        return userRepository.searchAllFields(searchTerm.trim());
    }

    @Override
    public List<UserModel> searchByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return findAll();
        }
        return userRepository.findByUserNameContainingIgnoreCase(username.trim());
    }

    @Override
    public List<UserModel> findWithPagination(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return userRepository.findAll(pageable).getContent();
    }

    @Override
    public int getTotalCount() {
        return (int) userRepository.count();
    }

    @Override
    @Transactional
    public void updateLastLogin(int userId) {
        userRepository.findById(userId).ifPresent(user -> {
            user.setLastLogin(LocalDateTime.now());
            userRepository.save(user);
        });
    }

    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }

    @Override
    public boolean existsByUsername(String username) {
        return userRepository.existsByUserName(username);
    }
}