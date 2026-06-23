package com.example.demo.service;

import com.example.demo.model.UserForActivModel;
import java.util.List;
import java.util.Optional;

public interface UserForActivService {

    List<UserForActivModel> findAll();

    Optional<UserForActivModel> findById(int id);

    Optional<UserForActivModel> findByEmail(String email);

    Optional<UserForActivModel> findByUsername(String username);

    UserForActivModel addUserForActiv(UserForActivModel user);

    UserForActivModel updateUserForActiv(UserForActivModel user);

    void deleteUserForActiv(int id);

    List<UserForActivModel> search(String searchTerm);

    List<UserForActivModel> searchByUsername(String username);

    List<UserForActivModel> findWithPagination(int page, int size);

    int getTotalCount();

    void updateLastLogin(int userId);


}