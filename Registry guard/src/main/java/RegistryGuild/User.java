package RegistryGuild;

public class User {
    private final String username;
    private final String passwordHash;
    private String lastLoginTime; // e.g. "2025-10-20 14:30:00"

    // Constructor for new users (no last login yet)
    public User(String username, String passwordHash) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.lastLoginTime = null; // No login yet
    }

    // Getters and setters
    public String getUsername() {
        return username;
    }
    public String getPasswordHash() {
        return passwordHash;
    }
    public String getLastLoginTime() {
        return lastLoginTime;
    }
    public void setLastLoginTime(String lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }

    // A simple toString for debugging (optional)
    @Override
    public String toString() {
        return "User{" +
                "username='" + username + '\'' +
                ", lastLoginTime='" + lastLoginTime + '\'' +
                '}';
    }
}
