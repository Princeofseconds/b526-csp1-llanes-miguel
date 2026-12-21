package com.joysistvi.recordingapp.service;

import com.joysistvi.recordingapp.model.Playlist;
import com.joysistvi.recordingapp.model.Song;
import com.joysistvi.recordingapp.repository.PlaylistRepository;
import com.joysistvi.recordingapp.repository.SongRepository;
import com.joysistvi.recordingapp.repository.UserRepository;
import java.util.ArrayList;
import java.util.List;

public class PlaylistServiceImpl implements PlaylistService {
    private final PlaylistRepository playlistRepository;
    private final UserRepository userRepository;
    private final SongRepository songRepository;

    public PlaylistServiceImpl(PlaylistRepository playlistRepository) {
        this(playlistRepository, null, null);
    }

    public PlaylistServiceImpl(PlaylistRepository playlistRepository, UserRepository userRepository) {
        this(playlistRepository, userRepository, null);
    }

    public PlaylistServiceImpl(PlaylistRepository playlistRepository, UserRepository userRepository, SongRepository songRepository) {
        this.playlistRepository = playlistRepository;
        this.userRepository = userRepository;
        this.songRepository = songRepository;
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
    public List<Playlist> getActivePlaylistsByUser(int userId) {
        if (!isPositiveId(userId, "User ID")) {
            return new ArrayList<>();
        }
        return playlistRepository.findAllActiveByUserId(userId);
    }

    @Override
    public List<Playlist> getArchivedPlaylistsByUser(int userId) {
        if (!isPositiveId(userId, "User ID")) {
            return new ArrayList<>();
        }
        return playlistRepository.findAllArchivedByUserId(userId);
    }

    @Override
    public Playlist getPlaylistById(int id) {
        if (!isPositiveId(id, "Playlist ID")) {
            return null;
        }
        return playlistRepository.findById(id);
    }

    @Override
    public Playlist getPlaylistByIdAndUser(int id, int userId) {
        if (!isPositiveId(id, "Playlist ID") || !isPositiveId(userId, "User ID")) {
            return null;
        }
        return playlistRepository.findByIdAndUserId(id, userId);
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
        if (!isPositiveId(id, "Playlist ID") || !isValidPlaylistInput(name, userId)) {
            return false;
        }
        return playlistRepository.update(new Playlist(id, name.trim(), userId));
    }

    @Override
    public boolean deletePlaylist(int id) {
        if (!isPositiveId(id, "Playlist ID")) {
            return false;
        }
        return playlistRepository.deleteById(id);
    }

    @Override
    public boolean archivePlaylist(int id) {
        if (!isPositiveId(id, "Playlist ID")) {
            return false;
        }
        return playlistRepository.archiveById(id);
    }

    @Override
    public boolean restorePlaylist(int id) {
        if (!isPositiveId(id, "Playlist ID")) {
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

    @Override
    public List<Playlist> searchPlaylistsByUser(String keyword, int userId) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return new ArrayList<>();
        }
        if (!isPositiveId(userId, "User ID")) {
            return new ArrayList<>();
        }
        return playlistRepository.searchByNameAndUserId(keyword.trim(), userId);
    }

    @Override
    public List<Song> getSongsInPlaylist(int playlistId) {
        if (!isPositiveId(playlistId, "Playlist ID")) {
            return new ArrayList<>();
        }
        return playlistRepository.findSongsByPlaylistId(playlistId);
    }

    @Override
    public boolean addSongToPlaylist(int playlistId, int songId) {
        if (!isPositiveId(playlistId, "Playlist ID") || !isPositiveId(songId, "Song ID")) {
            return false;
        }
        if (playlistRepository.findById(playlistId) == null) {
            System.out.println("Validation Error: Playlist ID " + playlistId + " was not found.");
            return false;
        }
        if (songRepository != null && songRepository.findById(songId) == null) {
            System.out.println("Validation Error: Song ID " + songId + " was not found.");
            return false;
        }
        return playlistRepository.addSongToPlaylist(playlistId, songId);
    }

    @Override
    public boolean removeSongFromPlaylist(int playlistId, int songId) {
        if (!isPositiveId(playlistId, "Playlist ID") || !isPositiveId(songId, "Song ID")) {
            return false;
        }
        return playlistRepository.removeSongFromPlaylist(playlistId, songId);
    }

    private boolean isValidPlaylistInput(String name, int userId) {
        if (name == null || name.trim().isEmpty()) {
            System.out.println("Validation Error: Playlist name cannot be blank.");
            return false;
        }
        if (!isPositiveId(userId, "User ID")) {
            return false;
        }
        if (userRepository != null && userRepository.findById(userId) == null) {
            System.out.println("Validation Error: User ID " + userId + " was not found.");
            return false;
        }
        return true;
    }

    private boolean isPositiveId(int id, String label) {
        if (id <= 0) {
            System.out.println("Validation Error: " + label + " must be greater than 0.");
            return false;
        }
        return true;
    }
}
