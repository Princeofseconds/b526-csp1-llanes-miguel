package com.joysistvi.recordingapp.repository;

import com.joysistvi.recordingapp.model.Playlist;
import com.joysistvi.recordingapp.model.Song;
import java.util.List;

// Repository(Data Tier) -> Data Access Logic and Data Persistence
public interface PlaylistRepository {

    List<Playlist> findAllActive();
    List<Playlist> findAllArchived();
    List<Playlist> findAllActiveByUserId(int userId);
    List<Playlist> findAllArchivedByUserId(int userId);
    boolean save(Playlist playlist);
    boolean update(Playlist playlist);
    boolean deleteById(int id);
    boolean archiveById(int id);
    boolean restoreById(int id);
    List<Playlist> searchByName(String keyword);
    List<Playlist> searchByNameAndUserId(String keyword, int userId);
    Playlist findById(int id);
    Playlist findByIdAndUserId(int id, int userId);
    List<Song> findSongsByPlaylistId(int playlistId);
    boolean addSongToPlaylist(int playlistId, int songId);
    boolean removeSongFromPlaylist(int playlistId, int songId);
}
