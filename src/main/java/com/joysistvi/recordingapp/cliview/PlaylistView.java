package com.joysistvi.recordingapp.cliview;

import com.joysistvi.recordingapp.model.Playlist;
import com.joysistvi.recordingapp.service.PlaylistService;
import java.util.List;
import java.util.Scanner;

public class PlaylistView {
    private final PlaylistService playlistService;
    private final Scanner scanner;

    public PlaylistView(PlaylistService playlistService, Scanner scanner) {
        this.playlistService = playlistService;
        this.scanner = scanner;
    }

    public void handleMenu() {
        while (true) {
            System.out.println("\n=== PLAYLIST MANAGEMENT ===");
            System.out.println("1. View All Active Playlists");
            System.out.println("2. Create Playlist");
            System.out.println("3. Update Playlist");
            System.out.println("4. Search Playlists");
            System.out.println("5. Archive Playlist");
            System.out.println("6. Restore Playlist");
            System.out.println("7. Delete Playlist");
            System.out.println("0. Back");

            int choice = promptForInt("Choose an option: ");
            switch (choice) {
                case 1:
                    displayAllPlaylists();
                    pressEnterToContinue();
                    break;
                case 2:
                    promptCreatePlaylist();
                    pressEnterToContinue();
                    break;
                case 3:
                    promptUpdatePlaylist();
                    pressEnterToContinue();
                    break;
                case 4:
                    promptSearchPlaylists();
                    pressEnterToContinue();
                    break;
                case 5:
                    promptArchivePlaylist();
                    pressEnterToContinue();
                    break;
                case 6:
                    promptRestorePlaylist();
                    pressEnterToContinue();
                    break;
                case 7:
                    promptDeletePlaylist();
                    pressEnterToContinue();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
                    pressEnterToContinue();
                    break;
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
        int userId = promptForInt("Enter user ID: ");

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
                "Enter new user ID (press Enter to keep current [" + current.getUserId() + "]): ",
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
        int id = promptForInt("Enter playlist ID to delete: ");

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
        List<Playlist> archivedPlaylists = playlistService.getAllArchivedPlaylists();
        printPlaylistTable("\n----- Archived Playlists -----", archivedPlaylists, "No archived playlists found.");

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
            System.out.printf("| %-52s |%n", truncate(message, 52));
            System.out.println(border);
            return;
        }

        for (Playlist playlist : playlists) {
            String name = playlist.getName() != null ? playlist.getName() : "";
            String username = playlist.getUsername() != null ? playlist.getUsername() : "";
            System.out.printf("| %-4d | %-25s | %-18s |%n",
                    playlist.getId(), truncate(name, 25), truncate(username, 18));
        }

        System.out.println(border);
    }

    private String truncate(String text, int maxLength) {
        if (text == null) {
            return "";
        }
        if (text.length() <= maxLength) {
            return text;
        }
        if (maxLength <= 3) {
            return text.substring(0, maxLength);
        }
        return text.substring(0, maxLength - 3) + "...";
    }

    private void pressEnterToContinue() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }

    private int promptForOptionalInt(String promptMessage, int currentValue) {
        while (true) {
            System.out.print(promptMessage);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return currentValue;
            }
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }
    }

    private int promptForInt(String promptMessage) {
        while (true) {
            System.out.print(promptMessage);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a valid number.");
            }
        }
    }
}
