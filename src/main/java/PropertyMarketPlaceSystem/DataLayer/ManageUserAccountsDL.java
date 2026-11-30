package PropertyMarketPlaceSystem.DataLayer;

import PropertyMarketPlaceSystem.DataLayer.Models.User;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Data layer for UC-1: Manage User Accounts.
 * Responsible for direct read/write operations on the in-memory Datastore.
 * No validation or business logic should exist here — only raw data access.
 */
public class ManageUserAccountsDL {

    /**
     * Adds a new user to the datastore.
     */
    public void addUser(User user) {
        Datastore.users.add(user);
    }

    /**
     * Removes a user by email from the datastore.
     * Returns the removed user, or null if no match was found.
     */
    public User deleteUser(String email) {
        Iterator<User> iterator = Datastore.users.iterator();

        while (iterator.hasNext()) {
            User user = iterator.next();
            if (user != null && String.valueOf(user.getEmail()).equals(email)) {
                iterator.remove();
                return user;
            }
        }

        return null;
    }

    /**
     * Returns the currently logged-in user, or null if no session exists.
     */
    public User getCurrentUser() {
        return Datastore.currentUser;
    }

    /**
     * Sets the current session user.
     */
    public void setCurrentUser(User user) {
        Datastore.currentUser = user;
    }

    /**
     * Clears the current session user, effectively logging them out.
     */
    public void unsetCurrentUser() {
        Datastore.currentUser = null;
    }

    /**
     * Searches for a user by email, case-insensitively.
     * Returns the matching user, or null if not found.
     */
    public User findUserByEmail(String email) {
        if (email == null) {
            return null;
        }

        for (User user : Datastore.users) {
            if (user != null && user.getEmail() != null && user.getEmail().equalsIgnoreCase(email)) {
                return user;
            }
        }
        return null;
    }

    /**
     * Returns all registered users in the datastore.
     */
    public List<User> getAllUsers() {
        return Datastore.users;
    }

    /**
     * Returns all users with admin privileges.
     */
    public List<User> getAllAdmins() {
        List<User> admins = new ArrayList<>();
        for (User user : Datastore.users) {
            if (user != null && user.getIsAdmin()) {
                admins.add(user);
            }
        }
        return admins;
    }
}