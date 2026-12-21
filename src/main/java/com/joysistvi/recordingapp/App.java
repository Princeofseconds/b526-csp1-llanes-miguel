package com.joysistvi.recordingapp;

import com.joysistvi.recordingapp.cliview.AlbumView;
import com.joysistvi.recordingapp.cliview.ArtistView;
import com.joysistvi.recordingapp.cliview.AuthView;
import com.joysistvi.recordingapp.cliview.CatalogView;
import com.joysistvi.recordingapp.cliview.ConsoleUI;
import com.joysistvi.recordingapp.cliview.PlaylistView;
import com.joysistvi.recordingapp.cliview.SongView;
import com.joysistvi.recordingapp.cliview.UserPlaylistView;
import com.joysistvi.recordingapp.cliview.UserView;
import com.joysistvi.recordingapp.config.DbConnection;
import com.joysistvi.recordingapp.model.User;
import com.joysistvi.recordingapp.repository.AlbumRepository;
import com.joysistvi.recordingapp.repository.AlbumRepositoryImpl;
import com.joysistvi.recordingapp.repository.ArtistRepository;
import com.joysistvi.recordingapp.repository.ArtistRepositoryImpl;
import com.joysistvi.recordingapp.repository.PlaylistRepository;
import com.joysistvi.recordingapp.repository.PlaylistRepositoryImpl;
import com.joysistvi.recordingapp.repository.SongRepository;
import com.joysistvi.recordingapp.repository.SongRepositoryImpl;
import com.joysistvi.recordingapp.repository.UserRepository;
import com.joysistvi.recordingapp.repository.UserRepositoryImpl;
import com.joysistvi.recordingapp.service.AlbumService;
import com.joysistvi.recordingapp.service.AlbumServiceImpl;
import com.joysistvi.recordingapp.service.ArtistService;
import com.joysistvi.recordingapp.service.ArtistServiceImpl;
import com.joysistvi.recordingapp.service.PlaylistService;
import com.joysistvi.recordingapp.service.PlaylistServiceImpl;
import com.joysistvi.recordingapp.service.SongService;
import com.joysistvi.recordingapp.service.SongServiceImpl;
import com.joysistvi.recordingapp.service.UserService;
import com.joysistvi.recordingapp.service.UserServiceImpl;
import java.util.Scanner;

// Starting point and role-based menu router.
public class App {

    private final SongView songView;
    private final ArtistView artistView;
    private final AlbumView albumView;
    private final PlaylistView playlistView;
    private final UserView userView;
    private final AuthView authView;
    private final CatalogView catalogView;
    private final UserPlaylistView userPlaylistView;
    private final Scanner scanner;

    public App(SongView songView, ArtistView artistView, AlbumView albumView,
               PlaylistView playlistView, UserView userView, AuthView authView,
               CatalogView catalogView, UserPlaylistView userPlaylistView, Scanner scanner) {
        this.songView = songView;
        this.artistView = artistView;
        this.albumView = albumView;
        this.playlistView = playlistView;
        this.userView = userView;
        this.authView = authView;
        this.catalogView = catalogView;
        this.userPlaylistView = userPlaylistView;
        this.scanner = scanner;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        DbConnection db = new DbConnection();

        ArtistRepository artistRepository = new ArtistRepositoryImpl(db);
        AlbumRepository albumRepository = new AlbumRepositoryImpl(db);
        SongRepository songRepository = new SongRepositoryImpl(db);
        UserRepository userRepository = new UserRepositoryImpl(db);
        PlaylistRepository playlistRepository = new PlaylistRepositoryImpl(db);

        ArtistService artistService = new ArtistServiceImpl(artistRepository);
        AlbumService albumService = new AlbumServiceImpl(albumRepository, artistRepository);
        SongService songService = new SongServiceImpl(songRepository, albumRepository);
        UserService userService = new UserServiceImpl(userRepository);
        PlaylistService playlistService = new PlaylistServiceImpl(playlistRepository, userRepository, songRepository);

        ArtistView artistView = new ArtistView(artistService, scanner);
        AlbumView albumView = new AlbumView(albumService, scanner);
        SongView songView = new SongView(songService, scanner);
        PlaylistView playlistView = new PlaylistView(playlistService, songService, scanner);
        UserView userView = new UserView(userService, scanner);
        AuthView authView = new AuthView(userService, scanner);
        CatalogView catalogView = new CatalogView(artistView, albumView, songView, scanner);
        UserPlaylistView userPlaylistView = new UserPlaylistView(playlistService, songService, scanner);

        App app = new App(songView, artistView, albumView, playlistView, userView,
                authView, catalogView, userPlaylistView, scanner);
        app.run();
    }

    public void run() {
        boolean running = true;
        while (running) {
            ConsoleUI.clearScreen();
            System.out.println("=== RECORDING STUDIO ===");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("0. Exit");

            int choice = ConsoleUI.promptForInt(scanner, "Choose an option: ");
            switch (choice) {
                case 1 -> {
                    User loggedInUser = authView.promptLogin();
                    if (loggedInUser != null) {
                        ConsoleUI.pressEnterToContinue(scanner);
                        if (isAdmin(loggedInUser)) {
                            adminDashboard(loggedInUser);
                        } else {
                            userDashboard(loggedInUser);
                        }
                        System.out.println("You have been logged out safely.");
                        ConsoleUI.pressEnterToContinue(scanner);
                    } else {
                        ConsoleUI.pressEnterToContinue(scanner);
                    }
                }
                case 2 -> {
                    authView.promptRegister();
                    ConsoleUI.pressEnterToContinue(scanner);
                }
                case 0 -> {
                    System.out.println("Thank you for using Recording Studio. Goodbye!");
                    running = false;
                }
                default -> {
                    System.out.println("Invalid choice. Please try again.");
                    ConsoleUI.pressEnterToContinue(scanner);
                }
            }
        }
    }

    private void adminDashboard(User adminUser) {
        while (true) {
            ConsoleUI.clearScreen();
            System.out.println("=== ADMIN DASHBOARD ===");
            System.out.println("Logged in as: " + adminUser.getUsername() + " (ADMIN)");
            System.out.println("1. Song Management");
            System.out.println("2. Artist Management");
            System.out.println("3. Album Management");
            System.out.println("4. Playlist Management");
            System.out.println("5. Users Management");
            System.out.println("0. Logout");

            int choice = ConsoleUI.promptForInt(scanner, "Choose an option: ");
            switch (choice) {
                case 1 -> songView.handleMenu();
                case 2 -> artistView.handleMenu();
                case 3 -> albumView.handleMenu();
                case 4 -> playlistView.handleMenu();
                case 5 -> userView.handleMenu();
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

    private void userDashboard(User normalUser) {
        while (true) {
            ConsoleUI.clearScreen();
            System.out.println("=== USER DASHBOARD ===");
            System.out.println("Logged in as: " + normalUser.getUsername() + " (USER)");
            System.out.println("1. Browse Catalog");
            System.out.println("2. My Playlists");
            System.out.println("0. Logout");

            int choice = ConsoleUI.promptForInt(scanner, "Choose an option: ");
            switch (choice) {
                case 1 -> catalogView.handleMenu();
                case 2 -> userPlaylistView.handleMenu(normalUser);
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

    private boolean isAdmin(User user) {
        return user != null && "ADMIN".equalsIgnoreCase(user.getRole());
    }
}
