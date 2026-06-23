package com.example.demo.service;

import com.example.demo.model.ArtistModel;
import com.example.demo.repository.ArtistRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class ArtistServiceImpl implements ArtistService {

    @Autowired
    private ArtistRepository artistRepository;

    @Override
    public List<ArtistModel> findAll() {
        return artistRepository.findAll();
    }

    @Override
    public Optional<ArtistModel> findById(int id) {
        return artistRepository.findById(id);
    }

    @Override
    @Transactional
    public ArtistModel addArtist(@Valid ArtistModel artist) {
        if (artist.getVkUrl() == null || artist.getVkUrl().trim().isEmpty()) {
            artist.setVkUrl("Не найдено");
        }
        if (artist.getInstagramUrl() == null || artist.getInstagramUrl().trim().isEmpty()) {
            artist.setInstagramUrl("Не найдено");
        }
        if (artist.getYoutubeUrl() == null || artist.getYoutubeUrl().trim().isEmpty()) {
            artist.setYoutubeUrl("Не найдено");
        }
        if (artist.getTelegramUrl() == null || artist.getTelegramUrl().trim().isEmpty()) {
            artist.setTelegramUrl("Не найдено");
        }
        if (artist.getPhotoUrl() == null || artist.getPhotoUrl().trim().isEmpty()) {
            artist.setPhotoUrl("Не найдено");
        }
        return artistRepository.save(artist);
    }

    @Override
    @Transactional
    public ArtistModel updateArtist(@Valid ArtistModel artist) {
        if (!artistRepository.existsById(artist.getId())) {
            throw new RuntimeException("Исполнитель с ID " + artist.getId() + " не найден");
        }
        if (artist.getVkUrl() == null || artist.getVkUrl().trim().isEmpty()) {
            artist.setVkUrl("Не найдено");
        }
        if (artist.getInstagramUrl() == null || artist.getInstagramUrl().trim().isEmpty()) {
            artist.setInstagramUrl("Не найдено");
        }
        if (artist.getYoutubeUrl() == null || artist.getYoutubeUrl().trim().isEmpty()) {
            artist.setYoutubeUrl("Не найдено");
        }
        if (artist.getTelegramUrl() == null || artist.getTelegramUrl().trim().isEmpty()) {
            artist.setTelegramUrl("Не найдено");
        }
        if (artist.getPhotoUrl() == null || artist.getPhotoUrl().trim().isEmpty()) {
            artist.setPhotoUrl("Не найдено");
        }
        return artistRepository.save(artist);
    }

    @Override
    @Transactional
    public void deleteArtist(int id) {
        if (!artistRepository.existsById(id)) {
            throw new RuntimeException("Исполнитель с ID " + id + " не найден");
        }
        artistRepository.deleteById(id);
    }

    @Override
    public List<ArtistModel> findByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return findAll();
        }
        return artistRepository.findByNameContainingIgnoreCase(name);
    }

    @Override
    public List<ArtistModel> search(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return findAll();
        }
        return artistRepository.searchAllFields(searchTerm);
    }

    @Override
    public List<ArtistModel> findAllById(List<Integer> ids) {
        return artistRepository.findAllById(ids);
    }

    @Override
    public List<ArtistModel> findWithPagination(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return artistRepository.findAll(pageable).getContent();
    }

    @Override
    public int getTotalCount() {
        return (int) artistRepository.count();
    }
}