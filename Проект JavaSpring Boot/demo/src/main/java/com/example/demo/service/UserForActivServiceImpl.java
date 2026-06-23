package com.example.demo.service;

import com.example.demo.model.UserForActivModel;
import com.example.demo.repository.UserForActivRepository;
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
public class UserForActivServiceImpl implements UserForActivService {

    @Autowired
    private UserForActivRepository userForActivRepository;

    @Override
    public List<UserForActivModel> findAll() {
        return userForActivRepository.findAll();
    }

    @Override
    public Optional<UserForActivModel> findById(int id) {
        return userForActivRepository.findById(id);
    }

    @Override
    public Optional<UserForActivModel> findByEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return Optional.empty();
        }
        return userForActivRepository.findByActivEmailIgnoreCase(email.trim());
    }

    @Override
    public Optional<UserForActivModel> findByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return Optional.empty();
        }
        return userForActivRepository.findByActivUsernameIgnoreCase(username.trim());
    }

    @Override
    @Transactional
    public UserForActivModel addUserForActiv(@Valid UserForActivModel user) {
        if (userForActivRepository.findByActivEmailIgnoreCase(user.getActivEmail()).isPresent()) {
            throw new RuntimeException("Пользователь с email " + user.getActivEmail() + " уже существует");
        }
        if (userForActivRepository.findByActivUsernameIgnoreCase(user.getActivUsername()).isPresent()) {
            throw new RuntimeException("Пользователь с именем " + user.getActivUsername() + " уже существует");
        }
        return userForActivRepository.save(user);
    }

    @Override
    @Transactional
    public UserForActivModel updateUserForActiv(@Valid UserForActivModel user) {
        if (!userForActivRepository.existsById(user.getId())) {
            throw new RuntimeException("Пользователь с ID " + user.getId() + " не найден");
        }
        Optional<UserForActivModel> existingByEmail = userForActivRepository.findByActivEmailIgnoreCase(user.getActivEmail());
        if (existingByEmail.isPresent() && existingByEmail.get().getId() != user.getId()) {
            throw new RuntimeException("Пользователь с email " + user.getActivEmail() + " уже существует");
        }
        Optional<UserForActivModel> existingByUsername = userForActivRepository.findByActivUsernameIgnoreCase(user.getActivUsername());
        if (existingByUsername.isPresent() && existingByUsername.get().getId() != user.getId()) {
            throw new RuntimeException("Пользователь с именем " + user.getActivUsername() + " уже существует");
        }
        return userForActivRepository.save(user);
    }

    @Override
    @Transactional
    public void deleteUserForActiv(int id) {
        if (!userForActivRepository.existsById(id)) {
            throw new RuntimeException("Пользователь с ID " + id + " не найден");
        }
        userForActivRepository.deleteById(id);
    }

    @Override
    public List<UserForActivModel> search(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return findAll();
        }
        return userForActivRepository.searchAllFields(searchTerm.trim());
    }

    @Override
    public List<UserForActivModel> searchByUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return findAll();
        }
        return userForActivRepository.findByActivUsernameContainingIgnoreCase(username.trim());
    }

    @Override
    public List<UserForActivModel> findWithPagination(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return userForActivRepository.findAll(pageable).getContent();
    }

    @Override
    public int getTotalCount() {
        return (int) userForActivRepository.count();
    }

    @Override
    @Transactional
    public void updateLastLogin(int userId) {
        userForActivRepository.findById(userId).ifPresent(user -> {
            user.setLastLogin(LocalDateTime.now());
            userForActivRepository.save(user);
        });
    }
}