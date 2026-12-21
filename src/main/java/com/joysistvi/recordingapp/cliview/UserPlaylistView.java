package com.joysistvi.recordingapp.cliview;

import com.joysistvi.recordingapp.model.Playlist;
import com.joysistvi.recordingapp.model.Song;
import com.joysistvi.recordingapp.model.User;
import com.joysistvi.recordingapp.service.PlaylistService;
import com.joysistvi.recordingapp.service.SongService;
import java.util.List;
import java.util.Scanner;

// Playlist menu for a normal USER. Every action is limited to the logged-in owner.
public class UserPlaylistView {
    private final PlaylistService playlistService;
    private final SongService songService;
    private final Scanner scanner;

    public UserPlaylistView(PlaylistService playlistService, SongService songService, Scanner scanner) {
        this.playlistService = playlistService;
        this.songService = songService;
        this.scanner = scanner;
    }

    public void handleMenu(User currentUser) {
        while (true) {
            ConsoleUI.clearScreen();
            System.out.println("=== MY PLAYLISTS ===");
            System.out.println("Logged in as: " + currentUser.getUsername());
            System.out.println("1. View My Active Playlists");
            System.out.println("2. Create Playlist");
            System.out.println("3. Rename Playlist");
            System.out.println("4. Search My Playlists");
            System.out.println("5. View Songs in a Playlist");
            System.out.println("6. Add Song to Playlist");
            System.out.println("7. Remove Song from Playlist");
            System.out.println("8. Archive Playlist");
            System.out.println("9. Restore Playlist");
            System.out.println("10. Delete Playlist");
            System.out.println("0. Back");

            int choice = ConsoleUI.promptForInt(scanner, "Choose an option: ");
            switch (choice) {
                case 1 -> {
                    displayActivePlaylists(currentUser.getId());
                    ConsoleUI.pressEnterToContinue(scanner);
                }
                case 2 -> {
                    promptCreatePlaylist(currentUser.getId());
                    ConsoleUI.pressEnterToContinue(scanner);
                }
                case 3 -> {
                    promptRenamePlaylist(currentUser.getId());
                    ConsoleUI.pressEnterToContinue(scanner);
                }
                case 4 -> {
                    promptSearchPlaylists(currentUser.getId());
                    ConsoleUI.pressEnterToContinue(scanner);
                }
                case 5 -> {
                    promptViewPlaylistSongs(currentUser.getId());
                    ConsoleUI.pressEnterToContinue(scanner);
                }
                case 6 -> {
                    promptAddSongToPlaylist(currentUser.getId());
                    ConsoleUI.pressEnterToContinue(scanner);
                }
                case 7 -> {
                    promptRemoveSongFromPlaylist(currentUser.getId());
                    ConsoleUI.pressEnterToContinue(scanner);
                }
                case 8 -> {
                    promptArchivePlaylist(currentUser.getId());
                    ConsoleUI.pressEnterToContinue(scanner);
                }
                case 9 -> {
                    promptRestorePlaylist(currentUser.getId());
                    ConsoleUI.pressEnterToContinue(scanner);
                }
                case 10 -> {
                    promptDeletePlaylist(currentUser.getId());
                    ConsoleUI.pressEnterToContinue(scanner);
                }
                case 0 -> {
                    return;
                }
                default -> {
                    System.out.println("Invalid choice. Please try again.");
                    ConsoleUI.pressEnterToContinue(scanner);
                }
            }
        }
    }

    private void displayActivePlaylists(int userId) {
        printPlaylistTable("----- My Active Playlists -----",
                playlistService.getActivePlaylistsByUser(userId),
                "You do not have any active playlists yet.");
    }

    private void displayArchivedPlaylists(int userId) {
        printPlaylistTable("----- My Archived Playlists -----",
                playlistService.getArchivedPlaylistsByUser(userId),
                "You do not have any archived playlists.");
    }

    private void promptCreatePlaylist(int userId) {
        System.out.println("\n=== CREATE PLAYLIST ===");
        System.out.print("Playlist name: ");
        String name = scanner.nextLine();

        boolean created = playlistService.createPlaylist(name, userId);
        if (created) {
            System.out.println("Playlist created successfully.");
        } else {
            System.out.println("Playlist was not created. Please check your input.");
        }
    }

    private void promptRenamePlaylist(int userId) {
        System.out.println("\n=== RENAME PLAYLIST ===");
        displayActivePlaylists(userId);
        int playlistId = ConsoleUI.promptForInt(scanner, "Enter playlist ID to rename: ");
        Playlist playlist = requireEditableOwnedPlaylist(playlistId, userId);
        if (playlist == null) {
            return;
        }

        System.out.print("New name (press Enter to keep [" + playlist.getName() + "]): ");
        String newName = scanner.nextLine().trim();
        if (newName.isEmpty()) {
            newName = playlist.getName();
        }

        boolean updated = playlistService.updatePlaylist(playlistId, newName, userId);
        System.out.println(updated ? "Playlist renamed successfully." : "Playlist was not updated.");
    }

    private void promptSearchPlaylists(int userId) {
        System.out.println("\n=== SEARCH MY PLAYLISTS ===");
        System.out.print("Playlist name keyword: ");
        String keyword = scanner.nextLine();
        printPlaylistTable("----- Matching Playlists -----",
                playlistService.searchPlaylistsByUser(keyword, userId),
                "No matching playlists found.");
    }

    private void promptViewPlaylistSongs(int userId) {
        System.out.println("\n=== VIEW PLAYLIST SONGS ===");
        displayActivePlaylists(userId);
        int playlistId = ConsoleUI.promptForInt(scanner, "Enter playlist ID: ");
        Playlist playlist = requireEditableOwnedPlaylist(playlistId, userId);
        if (playlist == null) {
            return;
        }

        printSongTable("----- Songs in '" + playlist.getName() + "' -----",
                playlistService.getSongsInPlaylist(playlistId),
                "This playlist does not have songs yet.");
    }

    private void promptAddSongToPlaylist(int userId) {
        System.out.println("\n=== ADD SONG TO PLAYLIST ===");
        displayActivePlaylists(userId);
        int playlistId = ConsoleUI.promptForInt(scanner, "Enter playlist ID: ");
        Playlist playlist = requireEditableOwnedPlaylist(playlistId, userId);
        if (playlist == null) {
            return;
        }

        printSongTable("----- Available Active Songs -----",
                songService.getAllActiveSongs(),
                "There are no active songs in the catalog.");
        int songId = ConsoleUI.promptForInt(scanner, "Enter song ID to add: ");
        boolean added = playlistService.addSongToPlaylist(playlistId, songId);
        if (added) {
            System.out.println("Song added to playlist successfully.");
        } else {
            System.out.println("Song was not added. It may already be in the playlist or the IDs may be invalid.");
        }
    }

    private void promptRemoveSongFromPlaylist(int userId) {
        System.out.println("\n=== REMOVE SONG FROM PLAYLIST ===");
        displayActivePlaylists(userId);
        int playlistId = ConsoleUI.promptForInt(scanner, "Enter playlist ID: ");
        Playlist playlist = requireEditableOwnedPlaylist(playlistId, userId);
        if (playlist == null) {
            return;
        }

        List<Song> playlistSongs = playlistService.getSongsInPlaylist(playlistId);
        printSongTable("----- Songs in '" + playlist.getName() + "' -----",
                playlistSongs,
                "This playlist does not have songs yet.");
        if (playlistSongs == null || playlistSongs.isEmpty()) {
            return;
        }

        int songId = ConsoleUI.promptForInt(scanner, "Enter song ID to remove: ");
        boolean removed = playlistService.removeSongFromPlaylist(playlistId, songId);
        System.out.println(removed ? "Song removed from playlist successfully." : "Song was not removed. Please check the song ID.");
    }

    private void promptArchivePlaylist(int userId) {
        System.out.println("\n=== ARCHIVE PLAYLIST ===");
        displayActivePlaylists(userId);
        int playlistId = ConsoleUI.promptForInt(scanner, "Enter playlist ID to archive: ");
        Playlist playlist = requireEditableOwnedPlaylist(playlistId, userId);
        if (playlist == null) {
            return;
        }

        boolean archived = playlistService.archivePlaylist(playlistId);
        System.out.println(archived ? "Playlist archived successfully." : "Playlist was not archived.");
    }

    private void promptRestorePlaylist(int userId) {
        System.out.println("\n=== RESTORE PLAYLIST ===");
        displayArchivedPlaylists(userId);
        List<Playlist> archivedPlaylists = playlistService.getArchivedPlaylistsByUser(userId);
        if (archivedPlaylists == null || archivedPlaylists.isEmpty()) {
            return;
        }

        int playlistId = ConsoleUI.promptForInt(scanner, "Enter playlist ID to restore: ");
        Playlist playlist = requireOwnedPlaylist(playlistId, userId);
        if (playlist == null) {
            return;
        }

        boolean restored = playlistService.restorePlaylist(playlistId);
        System.out.println(restored ? "Playlist restored successfully." : "Playlist was not restored.");
    }

    private void promptDeletePlaylist(int userId) {
        System.out.println("\n=== DELETE PLAYLIST ===");
        displayActivePlaylists(userId);
        int playlistId = ConsoleUI.promptForInt(scanner, "Enter playlist ID to permanently delete: ");
        Playlist playlist = requireOwnedPlaylist(playlistId, userId);
        if (playlist == null) {
            return;
        }

        boolean deleted = playlistService.deletePlaylist(playlistId);
        System.out.println(deleted ? "Playlist permanently deleted." : "Playlist was not deleted.");
    }

    private Playlist requireOwnedPlaylist(int playlistId, int userId) {
        Playlist playlist = playlistService.getPlaylistByIdAndUser(playlistId, userId);
        if (playlist == null) {
            System.out.println("Playlist not found in your account. Please choose one of your own playlists.");
        }
        return playlist;
    }

    private Playlist requireEditableOwnedPlaylist(int playlistId, int userId) {
        Playlist playlist = requireOwnedPlaylist(playlistId, userId);
        if (playlist == null) {
            return null;
        }
        if (playlist.isArchived()) {
            System.out.println("That playlist is archived. Restore it first before changing it.");
            return null;
        }
        return playlist;
    }

    private void printPlaylistTable(String header, List<Playlist> playlists, String emptyMessage) {
        String border = "+------+---------------------------+--------------------+";

        System.out.println("\n" + header);
        System.out.println(border);
        System.out.printf("| %-4s | %-25s | %-18s |%n", "ID", "Playlist Name", "Owner Username");
        System.out.println(border);

        if (playlists == null || playlists.isEmpty()) {
            System.out.printf("| %-53s |%n", ConsoleUI.truncate(emptyMessage, 53));
            System.out.println(border);
            return;
        }

        for (Playlist playlist : playlists) {
            System.out.printf("| %-4d | %-25s | %-18s |%n",
                    playlist.getId(),
                    ConsoleUI.truncate(playlist.getName(), 25),
                    ConsoleUI.truncate(playlist.getUsername(), 18));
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
}
