package com.joysistvi.recordingapp.cliview;

import java.util.Scanner;

// Read-only catalog menu for normal USER accounts.
public class CatalogView {
    private final ArtistView artistView;
    private final AlbumView albumView;
    private final SongView songView;
    private final Scanner scanner;

    public CatalogView(ArtistView artistView, AlbumView albumView, SongView songView, Scanner scanner) {
        this.artistView = artistView;
        this.albumView = albumView;
        this.songView = songView;
        this.scanner = scanner;
    }

    public void handleMenu() {
        while (true) {
            ConsoleUI.clearScreen();
            System.out.println("=== BROWSE CATALOG ===");
            System.out.println("1. View Artists");
            System.out.println("2. View Albums");
            System.out.println("3. View Songs");
            System.out.println("4. Search Artists");
            System.out.println("5. Search Albums");
            System.out.println("6. Search Songs");
            System.out.println("0. Back");

            int choice = ConsoleUI.promptForInt(scanner, "Choose an option: ");
            switch (choice) {
                case 1 -> {
                    artistView.displayAllArtists();
                    ConsoleUI.pressEnterToContinue(scanner);
                }
                case 2 -> {
                    albumView.displayAllAlbums();
                    ConsoleUI.pressEnterToContinue(scanner);
                }
                case 3 -> {
                    songView.displayAllSongs();
                    ConsoleUI.pressEnterToContinue(scanner);
                }
                case 4 -> {
                    artistView.promptSearchArtists();
                    ConsoleUI.pressEnterToContinue(scanner);
                }
                case 5 -> {
                    albumView.promptSearchAlbums();
                    ConsoleUI.pressEnterToContinue(scanner);
                }
                case 6 -> {
                    songView.promptSearchSongs();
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
}
