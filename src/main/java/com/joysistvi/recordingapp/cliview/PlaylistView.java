package com.joysistvi.recordingapp.cliview;

import com.joysistvi.recordingapp.model.Playlist;
import com.joysistvi.recordingapp.model.Song;
import com.joysistvi.recordingapp.service.PlaylistService;
import com.joysistvi.recordingapp.service.SongService;
import java.util.List;
import java.util.Scanner;

public class PlaylistView {
    private final PlaylistService playlistService;
    private final SongService songService;
    private final Scanner scanner;

    public PlaylistView(PlaylistService playlistService, SongService songService, Scanner scanner) {
        this.playlistService = playlistService;
        this.songService = songService;
        this.scanner = scanner;
    }

    public void handleMenu() {
        while (true) {
            ConsoleUI.clearScreen();
            System.out.println("=== PLAYLIST MANAGEMENT ===");
            System.out.println("1. View All Active Playlists");
            System.out.println("2. Create Playlist");
            System.out.println("3. Update Playlist");
            System.out.println("4. Search Playlists");
            System.out.println("5. Archive Playlist");
            System.out.println("6. Restore Playlist");
            System.out.println("7. Delete Playlist");
            System.out.println("8. View Songs in Playlist");
            System.out.println("9. Add Song to Playlist");
            System.out.println("10. Remove Song from Playlist");
            System.out.println("0. Back");

            int choice = promptForInt("Choose an option: ");
            switch (choice) {
                case 1 -> {
                    displayAllPlaylists();
                    pressEnterToContinue();
                }
                case 2 -> {
                    promptCreatePlaylist();
                    pressEnterToContinue();
                }
                case 3 -> {
                    promptUpdatePlaylist();
                    pressEnterToContinue();
                }
                case 4 -> {
                    promptSearchPlaylists();
                    pressEnterToContinue();
                }
                case 5 -> {
                    promptArchivePlaylist();
                    pressEnterToContinue();
                }
                case 6 -> {
                    promptRestorePlaylist();
                    pressEnterToContinue();
                }
                case 7 -> {
                    promptDeletePlaylist();
                    pressEnterToContinue();
                }
                case 8 -> {
                    promptViewPlaylistSongs();
                    pressEnterToContinue();
                }
                case 9 -> {
                    promptAddSongToPlaylist();
                    pressEnterToContinue();
                }
                case 10 -> {
                    promptRemoveSongFromPlaylist();
                    pressEnterToContinue();
                }
                case 0 -> {
                    return;
                }
                default -> {
                    System.out.println("Invalid option. Please try again.");
                    pressEnterToContinue();
                }
            }
        }
    }

    public void displayAllPlaylists() {
        printPlaylistTable("\n----- Active Playlists -----", playlistService.getAllActivePlaylists(), "No active playlists found.");
    }

    public void displayArchivedPlaylists() {
        printPlaylistTable("\n----- Archived Playlists -----", playlistService.getAllArchivedPlaylists(), "No archived playlists found.");
    }

    public void promptCreatePlaylist() {
        System.out.println("\n=== CREATE Playlist ===");
        System.out.print("Enter playlist name: ");
        String name = scanner.nextLine();
        int userId = promptForInt("Enter owner user ID: ");

        boolean created = playlistService.createPlaylist(name, userId);
        if (created) {
            System.out.println("Playlist '" + name.trim() + "' created successfully!");
        } else {
            System.out.println("Failed to create playlist.");
        }
    }

    public void promptUpdatePlaylist() {
        System.out.println("\n=== UPDATE Playlist ===");
        displayAllPlaylists();
        int id = promptForInt("Enter playlist ID to update: ");

        Playlist current = playlistService.getPlaylistById(id);
        if (current == null) {
            System.out.println("Playlist not found or invalid ID.");
            return;
        }

        System.out.print("Enter new playlist name (press Enter to keep current [" + current.getName() + "]): ");
        String name = scanner.nextLine();
        if (name.trim().isEmpty()) {
            name = current.getName();
        } else {
            name = name.trim();
        }

        int userId = promptForOptionalInt(
                "Enter new owner user ID (press Enter to keep current [" + current.getUserId() + "]): ",
                current.getUserId());

        boolean updated = playlistService.updatePlaylist(id, name, userId);
        if (updated) {
            System.out.println("Playlist updated successfully!");
        } else {
            System.out.println("No playlist updated (check ID or input).");
        }
    }

    public void promptDeletePlaylist() {
        System.out.println("\n=== DELETE Playlist ===");
        displayAllPlaylists();
        int id = promptForInt("Enter playlist ID to permanently delete: ");

        boolean deleted = playlistService.deletePlaylist(id);
        if (deleted) {
            System.out.println("Playlist ID " + id + " deleted successfully!");
        } else {
            System.out.println("No playlist deleted (check ID or input).");
        }
    }

    public void promptArchivePlaylist() {
        System.out.println("\n=== ARCHIVE Playlist ===");
        displayAllPlaylists();
        int id = promptForInt("Enter playlist ID to archive: ");

        boolean archived = playlistService.archivePlaylist(id);
        if (archived) {
            System.out.println("Playlist ID " + id + " archived successfully!");
        } else {
            System.out.println("No playlist archived (check ID or input).");
        }
    }

    public void promptRestorePlaylist() {
        System.out.println("\n=== RESTORE Playlist ===");
        displayArchivedPlaylists();
        List<Playlist> archivedPlaylists = playlistService.getAllArchivedPlaylists();
        if (archivedPlaylists == null || archivedPlaylists.isEmpty()) {
            System.out.println("There are no archived playlists to restore.");
            return;
        }

        int id = promptForInt("Enter playlist ID to restore: ");
        boolean restored = playlistService.restorePlaylist(id);
        if (restored) {
            System.out.println("Playlist ID " + id + " restored successfully!");
        } else {
            System.out.println("No archived playlist restored (check ID or input).");
        }
    }

    public void promptSearchPlaylists() {
        System.out.println("\n=== SEARCH Playlists ===");
        System.out.print("Enter search keyword: ");
        String keyword = scanner.nextLine();

        List<Playlist> matches = playlistService.searchPlaylists(keyword);
        printPlaylistTable("\n----- Search Results (Keyword: '" + keyword.trim() + "') -----",
                matches, "No matching active playlists found.");
    }

    public void promptViewPlaylistSongs() {
        System.out.println("\n=== VIEW PLAYLIST SONGS ===");
        displayAllPlaylists();
        int playlistId = promptForInt("Enter playlist ID: ");
        Playlist playlist = playlistService.getPlaylistById(playlistId);
        if (playlist == null) {
            System.out.println("Playlist not found or invalid ID.");
            return;
        }

        printSongTable("\n----- Songs in '" + playlist.getName() + "' -----",
                playlistService.getSongsInPlaylist(playlistId),
                "This playlist does not have songs yet.");
    }

    public void promptAddSongToPlaylist() {
        System.out.println("\n=== ADD SONG TO PLAYLIST ===");
        displayAllPlaylists();
        int playlistId = promptForInt("Enter playlist ID: ");
        Playlist playlist = playlistService.getPlaylistById(playlistId);
        if (playlist == null) {
            System.out.println("Playlist not found or invalid ID.");
            return;
        }

        printSongTable("\n----- Available Active Songs -----",
                songService.getAllActiveSongs(),
                "There are no active songs in the catalog.");
        int songId = promptForInt("Enter song ID to add: ");
        boolean added = playlistService.addSongToPlaylist(playlistId, songId);
        if (added) {
            System.out.println("Song added to playlist successfully.");
        } else {
            System.out.println("Song was not added. It may already be in the playlist or the IDs may be invalid.");
        }
    }

    public void promptRemoveSongFromPlaylist() {
        System.out.println("\n=== REMOVE SONG FROM PLAYLIST ===");
        displayAllPlaylists();
        int playlistId = promptForInt("Enter playlist ID: ");
        Playlist playlist = playlistService.getPlaylistById(playlistId);
        if (playlist == null) {
            System.out.println("Playlist not found or invalid ID.");
            return;
        }

        List<Song> songs = playlistService.getSongsInPlaylist(playlistId);
        printSongTable("\n----- Songs in '" + playlist.getName() + "' -----",
                songs,
                "This playlist does not have songs yet.");
        if (songs == null || songs.isEmpty()) {
            return;
        }

        int songId = promptForInt("Enter song ID to remove: ");
        boolean removed = playlistService.removeSongFromPlaylist(playlistId, songId);
        if (removed) {
            System.out.println("Song removed from playlist successfully.");
        } else {
            System.out.println("Song was not removed. Please check the song ID.");
        }
    }

    private void printPlaylistTable(String header, List<Playlist> playlists, String emptyMessage) {
        String border = "+------+---------------------------+--------------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-4s | %-25s | %-18s |%n", "ID", "Playlist Name", "Owner Username");
        System.out.println(border);

        if (playlists == null || playlists.isEmpty()) {
            String message = (emptyMessage != null && !emptyMessage.isEmpty())
                    ? emptyMessage
                    : "No playlists found.";
            System.out.printf("| %-53s |%n", ConsoleUI.truncate(message, 53));
            System.out.println(border);
            return;
        }

        for (Playlist playlist : playlists) {
            String name = playlist.getName() != null ? playlist.getName() : "";
            String username = playlist.getUsername() != null ? playlist.getUsername() : "";
            System.out.printf("| %-4d | %-25s | %-18s |%n",
                    playlist.getId(), ConsoleUI.truncate(name, 25), ConsoleUI.truncate(username, 18));
        }

        System.out.println(border);
    }

    private void printSongTable(String header, List<Song> songs, String emptyMessage) {
        String border = "+------+---------------------------+-----------------+------------+---------------------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-4s | %-25s | %-15s | %-10s | %-25s |%n",
                "ID", "Song Title", "Genre", "Length", "Album Name");
        System.out.println(border);

        if (songs == null || songs.isEmpty()) {
            System.out.printf("| %-91s |%n", ConsoleUI.truncate(emptyMessage, 91));
            System.out.println(border);
            return;
        }

        for (Song song : songs) {
            System.out.printf("| %-4d | %-25s | %-15s | %-10s | %-25s |%n",
                    song.getId(),
                    ConsoleUI.truncate(song.getTitle(), 25),
                    ConsoleUI.truncate(song.getGenre(), 15),
                    ConsoleUI.truncate(song.getLength(), 10),
                    ConsoleUI.truncate(song.getAlbumName(), 25));
        }
        System.out.println(border);
    }

    private void pressEnterToContinue() {
        ConsoleUI.pressEnterToContinue(scanner);
    }

    private int promptForOptionalInt(String promptMessage, int currentValue) {
        return ConsoleUI.promptForOptionalInt(scanner, promptMessage, currentValue);
    }

    private int promptForInt(String promptMessage) {
        return ConsoleUI.promptForInt(scanner, promptMessage);
    }
}
