package RegistryGuild;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class UserStore {
    private ArrayList<User> users;
    private User currentUser;  // In-memory session: the logged-in user
    private static final String USER_FILE = "users.json";

    public User getCurrentUser() {
        return currentUser;
    }

    public UserStore() {
        users = new ArrayList<>();
        loadUsers();  // load existing users from JSON file (if any)
    }

    /** Load users from the JSON file. If file doesn't exist, create it. */
    private void loadUsers() {
        File file = new File(USER_FILE);
        if (!file.exists()) {
            // Create an empty JSON array file
            saveUsers();
            return;
        }
        try (Reader reader = new FileReader(file)) {
            Gson gson = new Gson();
            Type listType = new TypeToken<ArrayList<User>>(){}.getType();
            ArrayList<User> loaded = gson.fromJson(reader, listType);
            if (loaded != null) {
                users = loaded;
            }
        } catch (IOException e) {
            System.out.println("Could not read users file: " + e.getMessage());
        }
    }

    /** Save the current user list to the JSON file. */
    private void saveUsers() {
        try (Writer writer = new FileWriter(USER_FILE)) {
            Gson gson = new Gson();
            gson.toJson(users, writer);  // write list to JSON file:contentReference[oaicite:5]{index=5}
        } catch (IOException e) {
            System.out.println("Could not write users file: " + e.getMessage());
        }
    }

    /** Register a new user with username and password. */
    public boolean registerUser(String username, String password) {
        // Enforce unique username
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                System.out.println("Username already taken.");
                return false;
            }
        }
        // Enforce password != username
        if (password.equals(username)) {
            System.out.println("Password cannot be the same as the username.");
            return false;
        }
        // Hash the password
        String hash = hashPassword(password);
        if (hash == null) {
            System.out.println("Error hashing password.");
            return false;
        }
        // Enforce no password reuse: check if hash already used
        for (User u : users) {
            if (u.getPasswordHash().equals(hash)) {
                System.out.println("This password is already used by another user.");
                return false;
            }
        }
        // All checks passed: create and save new user
        User newUser = new User(username, hash);
        users.add(newUser);
        saveUsers();
        System.out.println("Registration successful for user: " + username);
        return true;
    }

    /** Attempt to log in with username and password. */
    public boolean loginUser(String username, String password) {
        // Find the user
        User found = null;
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                found = u;
                break;
            }
        }
        if (found == null) {
            System.out.println("No such user.");
            return false;
        }
        // Check password
        String hash = hashPassword(password);
        if (hash == null || !hash.equals(found.getPasswordHash())) {
            System.out.println("Incorrect password.");
            return false;
        }
        // Successful login: show last login time
        if (found.getLastLoginTime() == null) {
            System.out.println("This is your first login.");
        } else {
            System.out.println("Last login time: " + found.getLastLoginTime());
        }
        // Update last login to now
        String now = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        found.setLastLoginTime(now);
        saveUsers();  // persist the updated last login time

        // Set current user in session
        currentUser = found;
        System.out.println("Login successful. Welcome, " + currentUser.getUsername() + "!");
        return true;
    }

    /** Utility: compute SHA-256 hash of a string and return hex. */
    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");  // SHA-256 algorithm:contentReference[oaicite:6]{index=6}
            byte[] digest = md.digest(password.getBytes(StandardCharsets.UTF_8));
            // Convert byte array into signum representation
            StringBuilder hexString = new StringBuilder(new java.math.BigInteger(1, digest).toString(16));
            // Zero-pad to ensure 64 hex chars
            while (hexString.length() < 64) {
                hexString.insert(0, '0');
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 should always be present; handle exception just in case
            return null;
        }
    }
}
