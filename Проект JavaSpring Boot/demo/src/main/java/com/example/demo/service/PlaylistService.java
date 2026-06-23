package com.example.demo.service;

import com.example.demo.model.PlaylistModel;
import com.example.demo.model.PlaylistModel.PlaylistType;
import java.util.List;
import java.util.Optional;

public interface PlaylistService {

    List<PlaylistModel> findAll();

    Optional<PlaylistModel> findById(int id);

    List<PlaylistModel> findByName(String name);

    List<PlaylistModel> findByUserId(int userId);

    List<PlaylistModel> findByType(PlaylistType type);

    List<PlaylistModel> findPublicPlaylists();

    PlaylistModel addPlaylist(PlaylistModel playlist);

    PlaylistModel updatePlaylist(PlaylistModel playlist);

    void deletePlaylist(int id);

    List<PlaylistModel> search(String searchTerm);

    PlaylistModel findByIdWithTracks(int id);

    List<PlaylistModel> findWithPagination(int page, int size);

    int getTotalCount();
}