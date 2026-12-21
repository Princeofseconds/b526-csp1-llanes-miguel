package com.joysistvi.recordingapp.cliview;

import com.joysistvi.recordingapp.model.User;
import com.joysistvi.recordingapp.service.UserService;
import java.util.Scanner;

// Handles only login and registration input. Menu routing stays in App.
public class AuthView {
    private final UserService userService;
    private final Scanner scanner;

    public AuthView(UserService userService, Scanner scanner) {
        this.userService = userService;
        this.scanner = scanner;
    }

    public User promptLogin() {
        System.out.println("=== LOGIN ===");
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();

        User loggedInUser = userService.loginUser(username, password);
        if (loggedInUser == null) {
            System.out.println("Login failed. Please check your username and password.");
            return null;
        }

        System.out.println("Login successful. Welcome, " + loggedInUser.getUsername() + "!");
        return loggedInUser;
    }

    public void promptRegister() {
        System.out.println("=== REGISTER NEW USER ===");
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Password (minimum 6 characters): ");
        String password = scanner.nextLine();

        boolean registered = userService.createUser(username, password, email);
        if (registered) {
            System.out.println("Registration successful. You can now log in.");
        } else {
            System.out.println("Registration failed. Please check your input and try again.");
        }
    }
}
