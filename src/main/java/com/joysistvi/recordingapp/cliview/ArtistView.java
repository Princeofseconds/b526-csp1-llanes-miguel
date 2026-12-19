package com.joysistvi.recordingapp.cliview;

import com.joysistvi.recordingapp.model.Artist;
import com.joysistvi.recordingapp.service.ArtistService;
import java.util.List;
import java.util.Scanner;

public class ArtistView {
    private final ArtistService artistService;
    private final Scanner scanner;

    public ArtistView(ArtistService artistService, Scanner scanner) {
        this.artistService = artistService;
        this.scanner = scanner;
    }

    public void handleMenu() {
        while (true) {
            System.out.println("\n=== ARTIST MANAGEMENT ===");
            System.out.println("1. View All Active Artists");
            System.out.println("2. Create Artist");
            System.out.println("3. Update Artist");
            System.out.println("4. Search Artists");
            System.out.println("5. Archive Artist");
            System.out.println("6. Restore Artist");
            System.out.println("7. Delete Artist");
            System.out.println("0. Back");

            int choice = promptForInt("Choose an option: ");
            switch (choice) {
                case 1:
                    displayAllArtists();
                    pressEnterToContinue();
                    break;
                case 2:
                    promptCreateArtist();
                    pressEnterToContinue();
                    break;
                case 3:
                    promptUpdateArtist();
                    pressEnterToContinue();
                    break;
                case 4:
                    promptSearchArtists();
                    pressEnterToContinue();
                    break;
                case 5:
                    promptArchiveArtist();
                    pressEnterToContinue();
                    break;
                case 6:
                    promptRestoreArtist();
                    pressEnterToContinue();
                    break;
                case 7:
                    promptDeleteArtist();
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

    public void displayAllArtists() {
        printArtistTable("\n----- Active Artists -----", artistService.getAllActiveArtists(), "No active artists found.");
    }

    public void displayArchivedArtists() {
        printArtistTable("\n----- Archived Artists -----", artistService.getAllArchivedArtists(), "No archived artists found.");
    }

    public void promptCreateArtist() {
        System.out.println("\n=== CREATE Artist ===");
        System.out.print("Enter artist name: ");
        String name = scanner.nextLine();

        boolean created = artistService.createArtist(name);
        if (created) {
            System.out.println("Artist '" + name.trim() + "' created successfully!");
        } else {
            System.out.println("Failed to create artist.");
        }
    }

    public void promptUpdateArtist() {
        System.out.println("\n=== UPDATE Artist ===");
        displayAllArtists();
        int id = promptForInt("Enter artist ID to update: ");

        Artist current = artistService.getArtistById(id);

        if (current == null) {
            System.out.println("Artist not found or invalid ID.");
            return;
        }

        System.out.print("Enter new artist name (press Enter to keep current [" + current.getName() + "]):");
        String name = scanner.nextLine();

        if (name.trim().isEmpty()) {
            name = current.getName();
        } else {
            name = name.trim();
        }

        boolean updated = artistService.updateArtist(id, name);
        if (updated) {
            System.out.println("Artist updated successfully!");
        } else {
            System.out.println("No artist updated (check ID or input).");
        }

        if (updated) {
            System.out.println();
            displayAllArtists();
        }
    }

    public void promptDeleteArtist() {
        System.out.println("\n=== DELETE Artist ===");
        displayAllArtists();
        int id = promptForInt("Enter artist ID to delete: ");

        boolean deleted = artistService.deleteArtist(id);
        if (deleted) {
            System.out.println("Artist deleted permanently.");
        } else {
            System.out.println("No artist deleted (check ID).");
        }
    }

    public void promptArchiveArtist() {
        System.out.println("\n=== ARCHIVE Artist ===");
        displayAllArtists();
        int id = promptForInt("Enter artist ID to archive: ");

        boolean archived = artistService.archiveArtist(id);
        if (archived) {
            System.out.println("Artist archived successfully.");
        } else {
            System.out.println("No artist archived (check ID).");
        }
    }

    public void promptRestoreArtist() {
        System.out.println("\n=== RESTORE Artist ===");
        displayArchivedArtists();
        int id = promptForInt("Enter artist ID to restore: ");

        boolean restored = artistService.restoreArtist(id);
        if (restored) {
            System.out.println("Artist restored successfully.");
        } else {
            System.out.println("No artist restored (check ID).");
        }
    }

    public void promptSearchArtists() {
        System.out.println("\n=== SEARCH Artists ===");
        System.out.print("Enter artist name keyword: ");
        String keyword = scanner.nextLine();

        List<Artist> artists = artistService.searchArtists(keyword);
        printArtistTable("\n----- Artist Search Result -----", artists, "No matching active artists found.");
    }

    private void printArtistTable(String title, List<Artist> artists, String emptyMessage) {
        System.out.println(title);
        System.out.printf("%-4s %-25s%n", "ID", "Name");

        if (artists == null || artists.isEmpty()) {
            System.out.println(emptyMessage);
            return;
        }

        for (Artist artist : artists) {
            System.out.printf("%-4d %-25s%n", artist.getId(), artist.getName());
        }
    }

    private int promptForInt(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine();

            try {
                return Integer.parseInt(input.trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private void pressEnterToContinue() {
        System.out.print("\nPress Enter to continue...");
        scanner.nextLine();
    }
}
