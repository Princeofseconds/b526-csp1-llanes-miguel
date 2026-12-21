package com.joysistvi.recordingapp.repository;

import com.joysistvi.recordingapp.model.Playlist;
import java.util.List;

// Repository(Data Tier) -> Data Access Logic and Data Persistence
public interface PlaylistRepository {

    List<Playlist> findAllActive();
    List<Playlist> findAllArchived();
    boolean save(Playlist playlist);
    boolean update(Playlist playlist);
    boolean deleteById(int id);
    boolean archiveById(int id);
    boolean restoreById(int id);
    List<Playlist> searchByName(String keyword);
    Playlist findById(int id);
}
