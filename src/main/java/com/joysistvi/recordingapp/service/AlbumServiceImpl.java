package com.joysistvi.recordingapp.service;

import com.joysistvi.recordingapp.model.Album;
import com.joysistvi.recordingapp.repository.AlbumRepository;
import com.joysistvi.recordingapp.repository.ArtistRepository;
import java.util.ArrayList;
import java.util.List;

public class AlbumServiceImpl implements AlbumService {
    private final AlbumRepository albumRepository;
    private final ArtistRepository artistRepository;

    public AlbumServiceImpl(AlbumRepository albumRepository) {
        this(albumRepository, null);
    }

    public AlbumServiceImpl(AlbumRepository albumRepository, ArtistRepository artistRepository) {
        this.albumRepository = albumRepository;
        this.artistRepository = artistRepository;
    }

    @Override
    public List<Album> getAllActiveAlbums() {
        return albumRepository.findAllActive();
    }

    @Override
    public List<Album> getAllArchivedAlbums() {
        return albumRepository.findAllArchived();
    }

    @Override
    public Album getAlbumById(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Album ID must be greater than 0.");
            return null;
        }
        return albumRepository.findById(id);
    }

    @Override
    public boolean createAlbum(String name, int year, int artistId) {
        if (!isValidAlbumInput(name, year, artistId)) {
            return false;
        }
        return albumRepository.save(new Album(name.trim(), year, artistId));
    }

    @Override
    public boolean updateAlbum(int id, String name, int year, int artistId) {
        if (id <= 0) {
            System.out.println("Validation Error: Album ID must be greater than 0.");
            return false;
        }
        if (!isValidAlbumInput(name, year, artistId)) {
            return false;
        }
        Album updated = new Album(id, name.trim(), year, artistId);
        return albumRepository.update(updated);
    }

    @Override
    public boolean deleteAlbum(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Album ID must be greater than 0.");
            return false;
        }
        return albumRepository.deleteById(id);
    }

    @Override
    public boolean archiveAlbum(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Album ID must be greater than 0.");
            return false;
        }
        return albumRepository.archiveById(id);
    }

    @Override
    public boolean restoreAlbum(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: Album ID must be greater than 0.");
            return false;
        }
        return albumRepository.restoreById(id);
    }

    @Override
    public List<Album> searchAlbums(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return new ArrayList<>();
        }
        return albumRepository.searchByName(keyword.trim());
    }

    private boolean isValidAlbumInput(String name, int year, int artistId) {
        if (name == null || name.trim().isEmpty()) {
            System.out.println("Validation Error: Album name cannot be blank.");
            return false;
        }
        if (year < 1900 || year > 2100) {
            System.out.println("Validation Error: Album year must be between 1900 and 2100.");
            return false;
        }
        if (artistId <= 0) {
            System.out.println("Validation Error: Artist ID must be greater than 0.");
            return false;
        }
        if (artistRepository != null && artistRepository.findById(artistId) == null) {
            System.out.println("Validation Error: Artist ID " + artistId + " was not found.");
            return false;
        }
        return true;
    }
}
