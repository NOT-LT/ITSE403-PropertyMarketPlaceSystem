package tests.ManagerUserAccounts;

import PropertyMarketPlaceSystem.ManageUserAccounts.ManageUserAccounts;
import PropertyMarketPlaceSystem.DataLayer.Datastore;
import PropertyMarketPlaceSystem.DataLayer.ManageUserAccountsDL;
import PropertyMarketPlaceSystem.DataLayer.Models.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestOperations {

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream output;
    private ManageUserAccounts bl;

    /**
     * Resets the shared Datastore and wires up fresh BL + DL instances before each test.
     */
    @BeforeEach
    void setUp() {
        output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
        Datastore.users.clear();
        Datastore.currentUser = null;
        bl = new ManageUserAccounts(new ManageUserAccountsDL());
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
    }

    // ─────────────────────────────────────────────
    // createAccount
    // ─────────────────────────────────────────────

    /**
     * Creating an account with all valid fields should return true and persist the user.
     */
    @Test
    void createAccount_validFields_returnsTrue() {
        boolean created = bl.createAccount("Taha", "taha@gmail.com", "pass123", "38820989", "n");

        assertTrue(created);
        assertEquals(1, Datastore.users.size());
    }

    /**
     * Creating a second account with the same email should print a duplicate-email error.
     */
    @Test
    void createAccount_duplicateEmail_printsError() {
        bl.createAccount("Taha", "taha@gmail.com", "pass123", "38820989", "n");

        assertFalse(bl.createAccount("Other", "taha@gmail.com", "pass123", "38820989", "n"));

        assertTrue(output.toString(StandardCharsets.UTF_8).contains("email already exists"));
    }

    /**
     * Invalid fields (empty name, short password, invalid phone) should each print
     * a descriptive error message.
     */
    @Test
    void createAccount_invalidFields_printsError() {
        // Empty name
        assertFalse(bl.createAccount("", "taha@gmail.com", "pass123", "38820989", "n"));
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Name cannot be empty"));

        // Password too short
        assertFalse(bl.createAccount("Taha", "taha@gmail.com", "abc", "38820989", "n"));
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Password must be at least 6 characters"));

        // Invalid phone
        assertFalse(bl.createAccount("Taha", "taha@gmail.com", "pass123", "12345678", "n"));
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Invalid Bahraini phone number"));
    }

    /**
     * An invalid email format should print an error.
     */
    @Test
    void createAccount_invalidEmail_printsError() {
        assertFalse(bl.createAccount("Taha", "not-an-email", "pass123", "38820989", "n"));

        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Invalid email"));
    }

    /**
     * Creating an admin account with isAdmin=true should set the admin flag on the stored user.
     */
    @Test
    void createAccount_asAdmin_setsAdminFlag() {
        bl.createAccount("Admin", "admin@gmail.com", "pass123", "38820989", "y");

        User stored = Datastore.users.getFirst();
        assertTrue(stored.getIsAdmin());
    }

    // ─────────────────────────────────────────────
    // login / logout / isLoggedIn / getCurrentUser
    // ─────────────────────────────────────────────

    /**
     * Logging in with correct credentials should return the user and start a session.
     */
    @Test
    void login_validCredentials_returnsUserAndSetsSession() {
        bl.createAccount("Taha", "taha@gmail.com", "pass123", "38820989", "n");

        User user = bl.login("taha@gmail.com", "pass123");

        assertNotNull(user);
        assertTrue(bl.isLoggedIn());
        assertEquals("taha@gmail.com", bl.getCurrentUser().getEmail());
    }

    /**
     * Logging in with a wrong password or a non-existent email should return null
     * and leave no active session.
     */
    @Test
    void login_invalidCredentials_returnsNull() {
        bl.createAccount("Taha", "taha@gmail.com", "pass123", "38820989", "n");

        // Wrong password
        assertNull(bl.login("taha@gmail.com", "wrongpassword"));
        assertFalse(bl.isLoggedIn());

        // Unknown email
        assertNull(bl.login("ghost@gmail.com", "anypassword"));
        assertFalse(bl.isLoggedIn());
    }

    /**
     * A suspended user can still be returned by login so the PL can show the right message,
     * but no session should be started.
     */
    @Test
    void login_suspendedAccount_returnsUserButNoSession() {
        bl.createAccount("Taha", "taha@gmail.com", "pass123", "38820989", "n");
        Datastore.users.getFirst().setStatus(User.UserStatus.SUSPENDED);

        User result = bl.login("taha@gmail.com", "pass123");

        assertNotNull(result);
        assertFalse(bl.isLoggedIn());
    }

    /**
     * After logout, isLoggedIn should return false and getCurrentUser should return null.
     */
    @Test
    void logout_clearsSession() {
        bl.createAccount("Taha", "taha@gmail.com", "pass123", "38820989", "n");
        bl.login("taha@gmail.com", "pass123");

        bl.Logout();

        assertFalse(bl.isLoggedIn());
        assertNull(bl.getCurrentUser());
    }

    // ─────────────────────────────────────────────
    // testCredentials
    // ─────────────────────────────────────────────

    /**
     * testCredentials should return true for correct credentials and false for wrong ones,
     * without starting a session in either case.
     */
    @Test
    void testCredentials_correctAndWrong_returnsExpected() {
        bl.createAccount("Taha", "taha@gmail.com", "pass123", "38820989", "n");

        assertTrue(bl.testCredentials("taha@gmail.com", "pass123"));
        assertFalse(bl.testCredentials("taha@gmail.com", "wrongpassword"));
        assertFalse(bl.isLoggedIn()); // no session should have been started
    }

    // ─────────────────────────────────────────────
    // resetPassword
    // ─────────────────────────────────────────────

    /**
     * A valid new password should update successfully and allow login with the new password.
     */
    @Test
    void resetPassword_validNewPassword_updatesPassword() {
        bl.createAccount("Taha", "taha@gmail.com", "oldpass", "38820989", "n");

        boolean updated = bl.resetPassword("taha@gmail.com", "newpass123");

        assertTrue(updated);
        assertNotNull(bl.login("taha@gmail.com", "newpass123"));
    }

    /**
     * A new password shorter than 6 characters should be rejected.
     */
    @Test
    void resetPassword_shortNewPassword_returnsFalse() {
        bl.createAccount("Taha", "taha@gmail.com", "oldpass", "38820989", "n");

        assertFalse(bl.resetPassword("taha@gmail.com", "abc"));
    }

    // ─────────────────────────────────────────────
    // isEmailRegistered
    // ─────────────────────────────────────────────

    /**
     * isEmailRegistered should return true for a registered email and false for an unknown one.
     */
    @Test
    void isEmailRegistered_registeredAndUnknown_returnsExpected() {
        bl.createAccount("Taha", "taha@gmail.com", "pass123", "38820989", "n");

        assertTrue(bl.isEmailRegistered("taha@gmail.com"));
        assertFalse(bl.isEmailRegistered("ghost@gmail.com"));
    }

    // ─────────────────────────────────────────────
    // updateAccountInfo
    // ─────────────────────────────────────────────

    /**
     * Providing a new name and phone should update both fields.
     */
    @Test
    void updateAccountInfo_validFields_updatesNameAndPhone() {
        bl.createAccount("Taha", "taha@gmail.com", "pass123", "38820989", "n");

        boolean updated = bl.updateAccountInfo("taha@gmail.com", "New Name", "39009999");

        assertTrue(updated);
        User user = Datastore.users.getFirst();
        assertEquals("New Name", user.getName());
        assertEquals("39009999", user.getPhoneNumber());
    }

    /**
     * Leaving name and phone empty should keep the existing values unchanged.
     */
    @Test
    void updateAccountInfo_emptyFields_keepsExistingValues() {
        bl.createAccount("Taha", "taha@gmail.com", "pass123", "38820989", "n");

        bl.updateAccountInfo("taha@gmail.com", "", "");

        User user = Datastore.users.getFirst();
        assertEquals("Taha", user.getName());
        assertEquals("38820989", user.getPhoneNumber());
    }

    /**
     * An invalid phone number should print an error without changing the account.
     */
    @Test
    void updateAccountInfo_invalidPhone_printsError() {
        bl.createAccount("Taha", "taha@gmail.com", "pass123", "38820989", "n");

        assertFalse(bl.updateAccountInfo("taha@gmail.com", "Updated Name", "99999999"));
        assertTrue(output.toString(StandardCharsets.UTF_8).contains("Invalid Bahraini phone number."));
        assertEquals("Taha", Datastore.users.getFirst().getName());
        assertEquals("38820989", Datastore.users.getFirst().getPhoneNumber());
    }

    // ─────────────────────────────────────────────
    // deleteUser
    // ─────────────────────────────────────────────

    /**
     * Deleting an existing non-admin user should return true and remove them from the datastore.
     */
    @Test
    void deleteUser_existingUser_deletesAndReturnsTrue() {
        bl.createAccount("Taha", "taha@gmail.com", "pass123", "38820989", "n");
        bl.createAccount("Admin", "admin@gmail.com", "pass123", "36001111", "y");
        bl.login("admin@gmail.com", "pass123");

        boolean deleted = bl.deleteUser("taha@gmail.com");

        assertTrue(deleted);
        assertNull(Datastore.users.stream()
                .filter(u -> u.getEmail().equals("taha@gmail.com"))
                .findFirst().orElse(null));
    }

    // ─────────────────────────────────────────────
    // Admin lockout guard
    // ─────────────────────────────────────────────

    /**
     * All three operations that could lock out the last admin should be prevented:
     * deleting, suspending, and revoking admin privileges from the only admin.
     */
    @Test
    void adminGuard_lastAdmin_cannotBeDeletedSuspendedOrRevoked() {
        bl.createAccount("Admin", "admin@gmail.com", "pass123", "36001111", "y");
        bl.login("admin@gmail.com", "pass123");

        User admin = Datastore.users.getFirst();

        // Cannot delete the last admin
        assertFalse(bl.deleteUser("admin@gmail.com"));

        // Cannot suspend the last admin
        assertFalse(bl.updateUserStatus(admin, "2"));

        // Cannot revoke admin privileges from the last admin
        assertFalse(bl.updateUserAdmin(admin, "n"));

        // Admin should still be intact after all three attempts
        assertTrue(admin.getIsAdmin());
        assertEquals(User.UserStatus.ACTIVE, admin.getStatus());
        assertEquals(1, Datastore.users.size());
    }

    // ─────────────────────────────────────────────
    // isValidEmail (static helper)
    // ─────────────────────────────────────────────

    /**
     * Valid email addresses should pass the format check.
     */
    @Test
    void isValidEmail_validCases_returnTrue() {
        assertTrue(ManageUserAccounts.isValidEmail("user@gmail.com"));
        assertTrue(ManageUserAccounts.isValidEmail("user.name+tag@sub.domain.org"));
    }

    /**
     * Null, blank, consecutive dots, missing @ sign, and over-length local parts
     * should all fail the format check.
     */
    @Test
    void isValidEmail_invalidCases_returnFalse() {
        assertFalse(ManageUserAccounts.isValidEmail(null));
        assertFalse(ManageUserAccounts.isValidEmail("   "));
        assertFalse(ManageUserAccounts.isValidEmail("usergmail.com"));
        assertFalse(ManageUserAccounts.isValidEmail("user..name@gmail.com"));
        assertFalse(ManageUserAccounts.isValidEmail("a".repeat(65) + "@gmail.com"));
    }

    // ─────────────────────────────────────────────
    // isValidBahrainiPhone (static helper)
    // ─────────────────────────────────────────────

    /**
     * Valid Bahraini mobile, landline, and country-prefixed numbers should pass.
     */
    @Test
    void isValidBahrainiPhone_validCases_returnTrue() {
        assertTrue(ManageUserAccounts.isValidBahrainiPhone("38820989"));     // mobile 3x
        assertTrue(ManageUserAccounts.isValidBahrainiPhone("66001234"));     // mobile 66x
        assertTrue(ManageUserAccounts.isValidBahrainiPhone("+97338820989")); // with +973
        assertTrue(ManageUserAccounts.isValidBahrainiPhone("17001234"));     // landline 17
    }

    /**
     * Invalid prefix, too short, and null inputs should all fail.
     */
    @Test
    void isValidBahrainiPhone_invalidCases_returnFalse() {
        assertFalse(ManageUserAccounts.isValidBahrainiPhone("99001234")); // invalid prefix
        assertFalse(ManageUserAccounts.isValidBahrainiPhone("3600"));     // too short
        assertFalse(ManageUserAccounts.isValidBahrainiPhone(null));
    }
}