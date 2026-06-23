package com.example.demo.service;

import com.example.demo.model.GenreModel;
import com.example.demo.repository.GenreRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class GenreServiceImpl implements GenreService {

    @Autowired
    private GenreRepository genreRepository;

    @Override
    public List<GenreModel> findAll() {
        return genreRepository.findAll();
    }

    @Override
    public Optional<GenreModel> findById(int id) {
        return genreRepository.findById(id);
    }

    @Override
    public Optional<GenreModel> findByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return Optional.empty();
        }
        return genreRepository.findByNameIgnoreCase(name.trim());
    }

    @Override
    public List<GenreModel> searchByName(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return findAll();
        }
        return genreRepository.searchByName(searchTerm.trim());
    }

    @Override
    @Transactional
    public GenreModel addGenre(@Valid GenreModel genre) {
        if (genreRepository.existsByNameIgnoreCase(genre.getName().trim())) {
            throw new RuntimeException("Жанр \"" + genre.getName() + "\" уже существует");
        }
        return genreRepository.save(genre);
    }

    @Override
    @Transactional
    public GenreModel updateGenre(@Valid GenreModel genre) {
        if (!genreRepository.existsById(genre.getId())) {
            throw new RuntimeException("Жанр с ID " + genre.getId() + " не найден");
        }
        Optional<GenreModel> existingGenre = genreRepository.findByNameIgnoreCase(genre.getName().trim());
        if (existingGenre.isPresent() && existingGenre.get().getId() != genre.getId()) {
            throw new RuntimeException("Жанр \"" + genre.getName() + "\" уже существует");
        }
        return genreRepository.save(genre);
    }

    @Override
    @Transactional
    public void deleteGenre(int id) {
        if (!genreRepository.existsById(id)) {
            throw new RuntimeException("Жанр с ID " + id + " не найден");
        }
        genreRepository.deleteById(id);
    }

    @Override
    public List<GenreModel> findWithPagination(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return genreRepository.findAll(pageable).getContent();
    }

    @Override
    public List<GenreModel> findAllById(List<Integer> ids) {
        return genreRepository.findAllById(ids);
    }

    @Override
    public int getTotalCount() {
        return (int) genreRepository.count();
    }

    @Override
    public boolean existsByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        return genreRepository.existsByNameIgnoreCase(name.trim());
    }
}