package com.example.demo.service;

import com.example.demo.model.RoleModel;
import com.example.demo.model.UserModel;
import com.example.demo.repository.UserRepository;
import com.example.demo.repository.RoleRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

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
    public List<UserModel> findByRoleId(int roleId) {
        return userRepository.findByRoleId(roleId);
    }

    @Override
    @Transactional
    public UserModel addUser(@Valid UserModel user) {
        if (userRepository.findByEmailIgnoreCase(user.getEmail()).isPresent()) {
            throw new RuntimeException("Пользователь с email " + user.getEmail() + " уже существует");
        }
        if (userRepository.findByUserNameIgnoreCase(user.getUserName()).isPresent()) {
            throw new RuntimeException("Пользователь с именем " + user.getUserName() + " уже существует");
        }

        // Если роль не установлена, устанавливаем роль USER (ID=2)
        if (user.getRole() == null) {
            RoleModel defaultRole = roleRepository.findById(2)
                    .orElseThrow(() -> new RuntimeException("Роль пользователя (ID=2) не найдена"));
            user.setRole(defaultRole);
        }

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
        Optional<UserModel> existingByEmail = userRepository.findByEmailIgnoreCase(user.getEmail());
        if (existingByEmail.isPresent() && existingByEmail.get().getId() != user.getId()) {
            throw new RuntimeException("Пользователь с email " + user.getEmail() + " уже существует");
        }
        Optional<UserModel> existingByUsername = userRepository.findByUserNameIgnoreCase(user.getUserName());
        if (existingByUsername.isPresent() && existingByUsername.get().getId() != user.getId()) {
            throw new RuntimeException("Пользователь с именем " + user.getUserName() + " уже существует");
        }

        if (user.getAvatarUrl() == null || user.getAvatarUrl().trim().isEmpty()) {
            user.setAvatarUrl("https://default-avatar.url/default.jpg");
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
}