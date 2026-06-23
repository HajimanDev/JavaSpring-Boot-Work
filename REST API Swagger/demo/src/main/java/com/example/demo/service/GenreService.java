package com.example.demo.service;

import com.example.demo.model.GenreModel;
import java.util.List;
import java.util.Optional;

public interface GenreService {

    List<GenreModel> findAll();

    Optional<GenreModel> findById(int id);

    Optional<GenreModel> findByName(String name);

    List<GenreModel> searchByName(String searchTerm);

    GenreModel addGenre(GenreModel genre);

    GenreModel updateGenre(GenreModel genre);

    void deleteGenre(int id);

    List<GenreModel> findWithPagination(int page, int size);

    int getTotalCount();

    List<GenreModel> findAllById(List<Integer> ids);

    boolean existsByName(String name);
}