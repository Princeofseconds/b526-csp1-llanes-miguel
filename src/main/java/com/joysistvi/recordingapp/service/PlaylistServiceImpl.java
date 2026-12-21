package com.joysistvi.recordingapp.service;

import com.joysistvi.recordingapp.model.Playlist;
import com.joysistvi.recordingapp.repository.PlaylistRepository;
import com.joysistvi.recordingapp.repository.UserRepository;
import java.util.ArrayList;
import java.util.List;

public class PlaylistServiceImpl implements PlaylistService {
    private final PlaylistRepository playlistRepository;
    private final UserRepository userRepository;

    public PlaylistServiceImpl(PlaylistRepository playlistRepository) {
        this(playlistRepository, null);
    }

    public PlaylistServiceImpl(PlaylistRepository playlistRepository, UserRepository userRepository) {
        this.playlistRepository = playlistRepository;
        this.userRepository = userRepository;
    }

    @Override
    public List<Playlist> getAllActivePlaylists() {
        return playlistRepository.findAllActive();
    }

    @Override
    public List<Playlist> getAllArchivedPlaylists() {
        return playlistRepository.findAllArchived();
    }

    @Override
    public Playlist getPlaylistById(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Playlist ID must be greater than 0.");
            return null;
        }
        return playlistRepository.findById(id);
    }

    @Override
    public boolean createPlaylist(String name, int userId) {
        if (!isValidPlaylistInput(name, userId)) {
            return false;
        }
        return playlistRepository.save(new Playlist(name.trim(), userId));
    }

    @Override
    public boolean updatePlaylist(int id, String name, int userId) {
        if (id <= 0) {
            System.out.println("Validation Error: Playlist ID must be greater than 0.");
            return false;
        }
        if (!isValidPlaylistInput(name, userId)) {
            return false;
        }
        return playlistRepository.update(new Playlist(id, name.trim(), userId));
    }

    @Override
    public boolean deletePlaylist(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Playlist ID must be greater than 0.");
            return false;
        }
        return playlistRepository.deleteById(id);
    }

    @Override
    public boolean archivePlaylist(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Playlist ID must be greater than 0.");
            return false;
        }
        return playlistRepository.archiveById(id);
    }

    @Override
    public boolean restorePlaylist(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Playlist ID must be greater than 0.");
            return false;
        }
        return playlistRepository.restoreById(id);
    }

    @Override
    public List<Playlist> searchPlaylists(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return new ArrayList<>();
        }
        return playlistRepository.searchByName(keyword.trim());
    }

    private boolean isValidPlaylistInput(String name, int userId) {
        if (name == null || name.trim().isEmpty()) {
            System.out.println("Validation Error: Playlist name cannot be blank.");
            return false;
        }
        if (userId <= 0) {
            System.out.println("Validation Error: User ID must be greater than 0.");
            return false;
        }
        if (userRepository != null && userRepository.findById(userId) == null) {
            System.out.println("Validation Error: User ID " + userId + " was not found.");
            return false;
        }
        return true;
    }
}
