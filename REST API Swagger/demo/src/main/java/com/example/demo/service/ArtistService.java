package com.example.demo.service;

import com.example.demo.model.ArtistModel;
import java.util.List;
import java.util.Optional;

public interface ArtistService {

    List<ArtistModel> findAll();

    Optional<ArtistModel> findById(int id);

    ArtistModel addArtist(ArtistModel artist);

    ArtistModel updateArtist(ArtistModel artist);

    void deleteArtist(int id);
    List<ArtistModel> findAllById(List<Integer> ids);
    List<ArtistModel> findByName(String name);

    List<ArtistModel> search(String searchTerm);

    List<ArtistModel> findWithPagination(int page, int size);

    int getTotalCount();
}