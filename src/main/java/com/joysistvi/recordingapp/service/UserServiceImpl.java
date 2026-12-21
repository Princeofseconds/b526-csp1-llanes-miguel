package com.joysistvi.recordingapp.service;

import com.joysistvi.recordingapp.model.User;
import com.joysistvi.recordingapp.repository.UserRepository;
import java.util.ArrayList;
import java.util.List;
import org.mindrot.jbcrypt.BCrypt;

public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public List<User> getAllActiveUsers() {
        return userRepository.findAllActive();
    }

    @Override
    public List<User> getAllArchivedUsers() {
        return userRepository.findAllArchived();
    }

    @Override
    public User findById(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: User ID must be greater than 0.");
            return null;
        }
        return userRepository.findById(id);
    }

    @Override
    public boolean createUser(String username, String rawPassword, String email) {
        if (!isValidUserInput(username, rawPassword, email)) {
            return false;
        }
        if (userRepository.findByUsernameIncludingArchived(username.trim()) != null) {
            System.out.println("Validation Error: Username is already taken.");
            return false;
        }
        if (userRepository.findByEmailIncludingArchived(email.trim()) != null) {
            System.out.println("Validation Error: Email is already taken.");
            return false;
        }

        String hashedPassword = BCrypt.hashpw(rawPassword.trim(), BCrypt.gensalt());
        return userRepository.save(new User(username.trim(), hashedPassword, email.trim()));
    }

    @Override
    public boolean updateUser(int id, String username, String rawPassword, String email, String role) {
        if (id <= 0) {
            System.out.println("Validation Error: User ID must be greater than 0.");
            return false;
        }

        User existingUser = userRepository.findById(id);
        if (existingUser == null) {
            System.out.println("Validation Error: User ID " + id + " was not found.");
            return false;
        }

        if (!isValidUserProfileInput(username, email, role)) {
            return false;
        }

        User usernameOwner = userRepository.findByUsernameIncludingArchived(username.trim());
        if (usernameOwner != null && usernameOwner.getId() != id) {
            System.out.println("Validation Error: Username is already taken.");
            return false;
        }
        User emailOwner = userRepository.findByEmailIncludingArchived(email.trim());
        if (emailOwner != null && emailOwner.getId() != id) {
            System.out.println("Validation Error: Email is already taken.");
            return false;
        }

        String passwordHash = existingUser.getPassword();
        if (rawPassword != null && !rawPassword.trim().isEmpty()) {
            if (rawPassword.trim().length() < 6) {
                System.out.println("Validation Error: Password must be at least 6 characters.");
                return false;
            }
            passwordHash = BCrypt.hashpw(rawPassword.trim(), BCrypt.gensalt());
        }

        User updatedUser = new User(
                id,
                username.trim(),
                passwordHash,
                email.trim(),
                role.trim().toUpperCase(),
                existingUser.isArchived()
        );
        return userRepository.update(updatedUser);
    }

    @Override
    public boolean deleteUser(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: User ID must be greater than 0.");
            return false;
        }
        return userRepository.deleteById(id);
    }

    @Override
    public boolean archiveUser(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: User ID must be greater than 0.");
            return false;
        }
        return userRepository.archiveById(id);
    }

    @Override
    public boolean restoreUser(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: User ID must be greater than 0.");
            return false;
        }
        return userRepository.restoreById(id);
    }

    @Override
    public List<User> searchUsers(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return new ArrayList<>();
        }
        return userRepository.searchByUsername(keyword.trim());
    }

    @Override
    public User loginUser(String username, String candidatePassword) {
        if (username == null || username.trim().isEmpty()) {
            System.out.println("Validation Error: Username is required to log in.");
            return null;
        }
        if (candidatePassword == null || candidatePassword.isEmpty()) {
            System.out.println("Validation Error: Password is required to log in.");
            return null;
        }

        User user = userRepository.findByUsername(username.trim());
        if (user == null) {
            return null;
        }

        try {
            return BCrypt.checkpw(candidatePassword, user.getPassword()) ? user : null;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private boolean isValidUserInput(String username, String rawPassword, String email) {
        if (username == null || username.trim().isEmpty()) {
            System.out.println("Validation Error: Username is required.");
            return false;
        }
        if (email == null || email.trim().isEmpty() || !email.contains("@")) {
            System.out.println("Validation Error: Valid email is required.");
            return false;
        }
        if (rawPassword == null || rawPassword.trim().length() < 6) {
            System.out.println("Validation Error: Password must be at least 6 characters.");
            return false;
        }
        return true;
    }

    private boolean isValidUserProfileInput(String username, String email, String role) {
        if (username == null || username.trim().isEmpty()) {
            System.out.println("Validation Error: Username is required.");
            return false;
        }
        if (email == null || email.trim().isEmpty() || !email.contains("@")) {
            System.out.println("Validation Error: Valid email is required.");
            return false;
        }
        if (role == null || role.trim().isEmpty()) {
            System.out.println("Validation Error: Role is required.");
            return false;
        }
        String normalizedRole = role.trim().toUpperCase();
        if (!normalizedRole.equals("ADMIN") && !normalizedRole.equals("USER")) {
            System.out.println("Validation Error: Role must be ADMIN or USER.");
            return false;
        }
        return true;
    }
}
