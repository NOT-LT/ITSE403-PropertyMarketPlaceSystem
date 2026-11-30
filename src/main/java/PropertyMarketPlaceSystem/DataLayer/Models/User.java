package PropertyMarketPlaceSystem.DataLayer.Models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Represents a registered user in the Property Marketplace System.
 * Stores identity, credentials, contact info, and account state.
 * Each user is assigned a unique ID and timestamps on creation and update.
 */
public class User {
    private final String id;
    private String name;
    private String email;
    private String hashedPassword;
    private String phoneNumber;
    private boolean isAdmin;
    public enum UserStatus { ACTIVE, SUSPENDED }
    private UserStatus status = UserStatus.ACTIVE; // default
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm:ss a");

    /**
     * Creates a new user with a randomly generated ID and current timestamps.
     * Password is expected to be pre-hashed before being passed in.
     */
    public User(String name, String email, String hashedPassword, String phoneNumber, boolean isAdmin) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.email = email;
        this.hashedPassword = hashedPassword;
        this.phoneNumber = phoneNumber;
        this.isAdmin = isAdmin;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Getters

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPassword() { return hashedPassword; }
    public String getPhoneNumber() { return phoneNumber; }
    public boolean getIsAdmin() { return isAdmin; }
    public UserStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    // Setters — each setter updates the updatedAt timestamp to track the last modification

    public void setName(String name) {
        this.name = name;
        this.updatedAt = LocalDateTime.now();
    }

    public void setEmail(String email) {
        this.email = email;
        this.updatedAt = LocalDateTime.now();
    }

    public void setPassword(String password) {
        this.hashedPassword = password;
        this.updatedAt = LocalDateTime.now();
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        this.updatedAt = LocalDateTime.now();
    }

    public void setAdmin(boolean isAdmin) {
        this.isAdmin = isAdmin;
        this.updatedAt = LocalDateTime.now();
    }

    public void setStatus(UserStatus status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }
    /**
     * Returns a formatted summary of the user's details.
     * The isAdmin line is only included if the user has admin privileges.
     */
    @Override
    public String toString() {
        return "User ID: " + id + "\n" +
                "Name: " + name + "\n" +
                "Email: " + email + "\n" +
                "Phone: " + phoneNumber + "\n" +
                (isAdmin ? "isAdmin: true\n" : "") +
                "Created At: " + createdAt.format(FORMATTER) + "\n" +
                "Updated At: " + updatedAt.format(FORMATTER);
    }
}