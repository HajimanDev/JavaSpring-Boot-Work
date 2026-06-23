package com.example.demo.service;

import com.example.demo.model.RoleModel;
import com.example.demo.repository.RoleRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class RoleServiceImpl implements RoleService {

    public static final int ROLE_ADMIN_ID = 1;
    public static final int ROLE_USER_ID = 2;

    @Autowired
    private RoleRepository roleRepository;

    @Override
    public List<RoleModel> findAll() {
        return roleRepository.findAll();
    }

    @Override
    public Optional<RoleModel> findById(int id) {
        return roleRepository.findById(id);
    }

    @Override
    public Optional<RoleModel> findByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return Optional.empty();
        }
        return roleRepository.findByNameIgnoreCase(name.trim());
    }

    @Override
    @Transactional
    public RoleModel addRole(@Valid RoleModel role) {
        if (roleRepository.existsByNameIgnoreCase(role.getName().trim())) {
            throw new RuntimeException("Роль с названием '" + role.getName() + "' уже существует");
        }
        return roleRepository.save(role);
    }

    @Override
    @Transactional
    public RoleModel updateRole(@Valid RoleModel role) {
        if (!roleRepository.existsById(role.getId())) {
            throw new RuntimeException("Роль с ID " + role.getId() + " не найдена");
        }
        if (role.getId() == ROLE_ADMIN_ID || role.getId() == ROLE_USER_ID) {
            throw new RuntimeException("Системные роли нельзя изменять");
        }
        Optional<RoleModel> existingRole = roleRepository.findByNameIgnoreCase(role.getName().trim());
        if (existingRole.isPresent() && existingRole.get().getId() != role.getId()) {
            throw new RuntimeException("Роль с названием '" + role.getName() + "' уже существует");
        }
        return roleRepository.save(role);
    }

    @Override
    @Transactional
    public void deleteRole(int id) {
        if (!roleRepository.existsById(id)) {
            throw new RuntimeException("Роль с ID " + id + " не найдена");
        }
        if (id == ROLE_ADMIN_ID || id == ROLE_USER_ID) {
            throw new RuntimeException("Системные роли нельзя удалить");
        }
        roleRepository.deleteById(id);
    }

    @Override
    public List<RoleModel> search(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return findAll();
        }
        return roleRepository.searchAllFields(searchTerm.trim());
    }

    @Override
    public List<RoleModel> searchByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return findAll();
        }
        return roleRepository.findByNameContainingIgnoreCase(name.trim());
    }

    @Override
    public List<RoleModel> findWithPagination(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return roleRepository.findAll(pageable).getContent();
    }

    @Override
    public int getTotalCount() {
        return (int) roleRepository.count();
    }
}