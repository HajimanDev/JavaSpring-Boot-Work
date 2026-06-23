package com.example.demo.service;

import com.example.demo.model.PlaylistModel;
import com.example.demo.model.PlaylistModel.PlaylistType;
import com.example.demo.repository.PlaylistRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class PlaylistServiceImpl implements PlaylistService {

    @Autowired
    private PlaylistRepository playlistRepository;

    @Override
    public List<PlaylistModel> findAll() {
        return playlistRepository.findAll();
    }

    @Override
    public Optional<PlaylistModel> findById(int id) {
        return playlistRepository.findById(id);
    }

    @Override
    public List<PlaylistModel> findByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return findAll();
        }
        return playlistRepository.findByNameContainingIgnoreCase(name.trim());
    }

    @Override
    public List<PlaylistModel> findByUserId(int userId) {
        return playlistRepository.findByUserId(userId);
    }

    @Override
    public List<PlaylistModel> findByType(PlaylistType type) {
        return playlistRepository.findByPlaylistType(type);
    }

    @Override
    public List<PlaylistModel> findPublicPlaylists() {
        return playlistRepository.findByIsPublicTrue();
    }

    @Override
    @Transactional
    public PlaylistModel addPlaylist(@Valid PlaylistModel playlist) {
        if (playlist.getCoverUrl() == null || playlist.getCoverUrl().trim().isEmpty()) {
            playlist.setCoverUrl("https://default-cover.url/default.jpg");
        }
        if (playlist.getReleaseDate() == null) {
            playlist.setReleaseDate(LocalDate.now());
        }
        return playlistRepository.save(playlist);
    }

    @Override
    @Transactional
    public PlaylistModel updatePlaylist(@Valid PlaylistModel playlist) {
        if (!playlistRepository.existsById(playlist.getId())) {
            throw new RuntimeException("Плейлист с ID " + playlist.getId() + " не найден");
        }
        if (playlist.getCoverUrl() == null || playlist.getCoverUrl().trim().isEmpty()) {
            playlist.setCoverUrl("https://default-cover.url/default.jpg");
        }
        return playlistRepository.save(playlist);
    }

    @Override
    @Transactional
    public void deletePlaylist(int id) {
        if (!playlistRepository.existsById(id)) {
            throw new RuntimeException("Плейлист с ID " + id + " не найден");
        }
        playlistRepository.deleteById(id);
    }

    @Override
    public List<PlaylistModel> search(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return findAll();
        }
        return playlistRepository.searchAllFields(searchTerm.trim());
    }

    @Override
    public PlaylistModel findByIdWithTracks(int id) {
        return playlistRepository.findByIdWithTracks(id)
                .orElseThrow(() -> new RuntimeException("Плейлист не найден"));
    }

    @Override
    public List<PlaylistModel> findWithPagination(int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return playlistRepository.findAll(pageable).getContent();
    }

    @Override
    public int getTotalCount() {
        return (int) playlistRepository.count();
    }
}