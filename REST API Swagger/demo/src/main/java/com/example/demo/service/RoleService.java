package com.example.demo.service;

import com.example.demo.model.RoleModel;
import java.util.List;
import java.util.Optional;

public interface RoleService {

    List<RoleModel> findAll();

    Optional<RoleModel> findById(int id);

    Optional<RoleModel> findByName(String name);

    RoleModel addRole(RoleModel role);

    RoleModel updateRole(RoleModel role);

    void deleteRole(int id);

    List<RoleModel> search(String searchTerm);

    List<RoleModel> searchByName(String name);

    List<RoleModel> findWithPagination(int page, int size);

    int getTotalCount();
}