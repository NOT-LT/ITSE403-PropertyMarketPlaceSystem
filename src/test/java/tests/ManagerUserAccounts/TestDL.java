package tests.ManagerUserAccounts;

import PropertyMarketPlaceSystem.DataLayer.Models.User;
import PropertyMarketPlaceSystem.DataLayer.Datastore;
import PropertyMarketPlaceSystem.DataLayer.ManageUserAccountsDL;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit test class for ManageUserAccountsDL.
 * Tests all data layer operations: add, delete, find, and session management.
 * Resets the static Datastore before each test to ensure test isolation.
 */

public class TestDL {

    private ManageUserAccountsDL dl;

    /**
     * Resets the shared Datastore and creates a fresh DL instance before each test.
     */
    @BeforeEach
    void setUp() {
        // Clear static state to isolate each test
        Datastore.users.clear();
        Datastore.currentUser = null;
        dl = new ManageUserAccountsDL();
    }

    // ─────────────────────────────────────────────
    // addUser
    // ─────────────────────────────────────────────

    /**
     * Adding a user should make them appear in the datastore.
     */
    @Test
    void addUser_storesUserInDatastore() {
        User user = new User("Taha", "taha@gmail.com", "aa112233", "38820989", false);
        dl.addUser(user);
        User user2 = new User("Ali", "Ali@gmail.com", "aa112233", "38448988", false);
        dl.addUser(user2);
        assertEquals(2, Datastore.users.size());
        assertEquals("taha@gmail.com", Datastore.users.getFirst().getEmail());
    }

    // ─────────────────────────────────────────────
    // deleteUser
    // ─────────────────────────────────────────────

    /**
     * Deleting an existing user should return that user and remove them.
     */
    @Test
    void deleteUser_existingEmail_removesAndReturnsUser() {
        User user = new User("Taha", "taha@gmail.com", "hashedpw", "38820989", false);
        dl.addUser(user);

        User removed = dl.deleteUser("taha@gmail.com");

        assertNotNull(removed);
        assertEquals("taha@gmail.com", removed.getEmail());
        assertEquals(0, Datastore.users.size());
    }

    /**
     * Deleting a non-existent email should return null without changing the datastore.
     */
    @Test
    void deleteUser_nonExistentEmail_returnsNull() {
        dl.addUser(new User("Taha", "taha@gmail.com", "hashedpw", "38820989", false));

        User removed = dl.deleteUser("ghost@gmail.com");

        assertNull(removed);
        assertEquals(1, Datastore.users.size()); // original untouched
    }

    // ─────────────────────────────────────────────
    // findUserByEmail
    // ─────────────────────────────────────────────

    /**
     * Finding a user by exact email should return the correct user.
     */
    @Test
    void findUserByEmail_exactMatch_returnsUser() {
        User user = new User("Taha", "taha@gmail.com", "hashedpw", "38820989", false);
        dl.addUser(user);

        User found = dl.findUserByEmail("taha@gmail.com");

        assertNotNull(found);
        assertEquals("taha@gmail.com", found.getEmail());
    }

    /**
     * Search should be case-insensitive.
     */
    @Test
    void findUserByEmail_caseInsensitive_returnsUser() {
        dl.addUser(new User("Taha", "taha@gmail.com", "hashedpw", "38820989", false));

        User found = dl.findUserByEmail("TAHA@GMAIL.COM");

        assertNotNull(found);
    }

    /**
     * Searching for an email that doesn't exist should return null.
     */
    @Test
    void findUserByEmail_noMatch_returnsNull() {
        User found = dl.findUserByEmail("nobody@gmail.com");
        assertNull(found);
    }

    // ─────────────────────────────────────────────
    // getCurrentUser / setCurrentUser / unsetCurrentUser
    // ─────────────────────────────────────────────

    /**
     * Before any session is set, getCurrentUser should return null.
     */
    @Test
    void getCurrentUser_noSessionSet_returnsNull() {
        assertNull(dl.getCurrentUser());
    }

    /**
     * After setCurrentUser, getCurrentUser should return that user.
     */
    @Test
    void setCurrentUser_thenGetCurrentUser_returnsCorrectUser() {
        User user = new User("Taha", "taha@gmail.com", "hashedpw", "38820989", false);
        dl.setCurrentUser(user);

        assertEquals(user, dl.getCurrentUser());
    }

    /**
     * After unsetCurrentUser, getCurrentUser should return null.
     */
    @Test
    void unsetCurrentUser_clearsSession() {
        User user = new User("Taha", "taha@gmail.com", "hashedpw", "38820989", false);
        dl.setCurrentUser(user);
        dl.unsetCurrentUser();

        assertNull(dl.getCurrentUser());
    }

    // ─────────────────────────────────────────────
    // getAllUsers
    // ─────────────────────────────────────────────

    /**
     * getAllUsers on an empty datastore returns an empty list.
     */
    @Test
    void getAllUsers_emptyDatastore_returnsEmptyList() {
        List<User> users = dl.getAllUsers();
        assertNotNull(users);
        assertTrue(users.isEmpty());
    }

    /**
     * getAllUsers returns all added users.
     */
    @Test
    void getAllUsers_returnsAllAddedUsers() {
        dl.addUser(new User("mohammed", "mohammed@gmail.com", "hashedpw1", "36001111", false));
        dl.addUser(new User("jassim",   "jassim@gmail.com",   "hashedpw2", "36002222", true));
        dl.addUser(new User("jawad",   "jawad@gmail.com",   "hashedpw3", "33888221", false));

        assertEquals(3, dl.getAllUsers().size());
    }

    // ─────────────────────────────────────────────
    // getAllAdmins
    // ─────────────────────────────────────────────

    /**
     * getAllAdmins returns only users with admin flag set to true.
     */
    @Test
    void getAllAdmins_mixedUsers_returnsOnlyAdmins() {
        dl.addUser(new User("Admin",    "admin@gmail.com",    "hashedpw", "36001111", true));
        dl.addUser(new User("Regular",  "regular@gmail.com",  "hashedpw", "36002222", false));

        List<User> admins = dl.getAllAdmins();

        assertEquals(1, admins.size());
        assertTrue(admins.getFirst().getIsAdmin());
    }

    /**
     * getAllAdmins on a datastore with no admins returns an empty list.
     */
    @Test
    void getAllAdmins_noAdmins_returnsEmptyList() {
        dl.addUser(new User("Regular", "regular@gmail.com", "hashedpw", "36001111", false));

        List<User> admins = dl.getAllAdmins();

        assertTrue(admins.isEmpty());
    }
}
