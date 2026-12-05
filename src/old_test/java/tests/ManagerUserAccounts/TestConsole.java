package tests.ManagerUserAccounts;

import PropertyMarketPlaceSystem.ManageUserAccounts.ManageUserAccounts;
import PropertyMarketPlaceSystem.DataLayer.Datastore;
import PropertyMarketPlaceSystem.DataLayer.ManageUserAccountsDL;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit test class for ManageUserAccounts.
 *
 * Because the console menu accepts input and writes to stdout, each test:
 *   1. Feeds simulated input through a Scanner backed by a ByteArrayInputStream
 *   2. Captures printed output via System.setOut(ByteArrayOutputStream)
 *   3. Runs ManageUserAccounts.run() which processes the input and exits when "0" is entered
 *   4. Asserts on the captured output string
 *
 * The Datastore is reset before each test. the output stream is restored after each test.
 */
public class TestConsole {

    private ManageUserAccounts bl;

    private final PrintStream originalOut = System.out;

    private ByteArrayOutputStream capturedOut;

    /**
     * Resets static state, wires up fresh instances, and redirects stdout for capture.
     */
    @BeforeEach
    void setUp() {
        Datastore.users.clear();
        Datastore.currentUser = null;

        ManageUserAccountsDL dl = new ManageUserAccountsDL();
        bl = new ManageUserAccounts(dl);

        capturedOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOut));
    }

    /**
     * Restores stdout after every test.
     */
    @AfterEach
    void tearDown() {
        System.setOut(originalOut);

    }

    // ─────────────────────────────────────────────
    // Helpers
    // ─────────────────────────────────────────────

    /**
     * Feeds the given lines as simulated stdin and runs the feature menu.
     * Lines are joined with newlines, matching how Scanner.nextLine() reads input.
     */
    private void simulateInput(String... lines) {
        String input = String.join("\n", lines) + "\n";
        try (Scanner scanner = new Scanner(new ByteArrayInputStream(input.getBytes()))) {
            bl.run(scanner);
        }
    }

    /** Returns everything printed to stdout during the test as one string. */
    private String output() {
        return capturedOut.toString();
    }

    // ─────────────────────────────────────────────
    // Menu — exit immediately
    // ─────────────────────────────────────────────

    /**
     * Entering 0 immediately should print the back/return message and exit cleanly.
     */
    @Test
    void run_exitImmediately_printsReturnMessage() {
        simulateInput("0");
        assertTrue(output().contains("Returning to main menu"));
    }

    // ─────────────────────────────────────────────
    // Create Account (option 1)
    // ─────────────────────────────────────────────

    /**
     * Entering valid account details should display the success confirmation message.
     */
    @Test
    void createAccount_validInput_showsSuccessMessage() {
        simulateInput(
                "1",            // choose Create Account
                "Taha",         // name
                "taha@test.com",// email
                "pass123",    // password
                "38820989",     // phone
                "0"             // back to exit
        );
        assertTrue(output().contains("Account created successfully"));
    }

    /**
     * Submitting an invalid email should display the validation error.
     */
    @Test
    void createAccount_invalidEmail_showsErrorMessage() {
        simulateInput(
                "1",
                "Taha",
                "not-an-email",
                "pass123",
                "38820989",
                "0"
        );
        assertTrue(output().contains("Invalid email"));
    }

    /**
     * Submitting a duplicate email should display an appropriate error.
     */
    @Test
    void createAccount_duplicateEmail_showsErrorMessage() throws Exception {
        bl.createAccount("Existing", "taha@test.com", "pass123", "38820989", "n");

        simulateInput(
                "1",
                "Taha",
                "taha@test.com", // already taken
                "pass123",
                "38820989",
                "0"
        );
        assertTrue(output().contains("email already exists"));
    }

    // ─────────────────────────────────────────────
    // Login / Logout (option 2)
    // ─────────────────────────────────────────────

    /**
     * Logging in with correct credentials should show the success message.
     */
    @Test
    void login_validCredentials_showsSuccessMessage() throws Exception {
        bl.createAccount("Taha", "taha@test.com", "pass123", "38820989", "n");

        simulateInput(
                "2",            // Login
                "taha@test.com",
                "pass123",
                "0"
        );
        assertTrue(output().contains("Login successful"));
    }

    /**
     * Logging in with wrong credentials should show the invalid credentials error.
     */
    @Test
    void login_wrongCredentials_showsErrorMessage() throws Exception {
        bl.createAccount("Taha", "taha@test.com", "pass123", "38820989", "n");

        simulateInput(
                "2",
                "taha@test.com",
                "wrongpassword",
                "0"
        );
        assertTrue(output().contains("Invalid email or password"));
    }

    /**
     * Logging in as a suspended user should show the suspended-account message.
     */
    @Test
    void login_suspendedUser_showsSuspendedMessage() throws Exception {
        bl.createAccount("Taha", "taha@test.com", "pass123", "38820989", "n");
        Datastore.users.getFirst().setStatus(
                PropertyMarketPlaceSystem.DataLayer.Models.User.UserStatus.SUSPENDED);

        simulateInput(
                "2",
                "taha@test.com",
                "pass123",
                "0"
        );
        assertTrue(output().contains("SUSPENDED"));
    }

    /**
     * When already logged in, option 2 should log the user out and show a confirmation.
     */
    @Test
    void logout_whenLoggedIn_showsLogoutMessage() throws Exception {
        bl.createAccount("Taha", "taha@test.com", "pass123", "38820989", "n");
        bl.login("taha@test.com", "pass123");

        simulateInput(
                "2",  // logout (because user is already logged in)
                "0"
        );
        assertTrue(output().contains("successfully logged out"));
    }

    // ─────────────────────────────────────────────
    // Reset Password (option 3)
    // ─────────────────────────────────────────────

    /**
     * Supplying the correct old password and a valid new password should show success.
     */
    @Test
    void resetPassword_correctOldPassword_showsSuccessMessage() throws Exception {
        bl.createAccount("Taha", "taha@test.com", "pass123", "38820989", "n");

        simulateInput(
                "3",             // Reset Password
                "taha@test.com", // email
                "pass123",     // old password
                "newpass123",    // new password
                "0"
        );
        assertTrue(output().contains("Password reset successfully"));
    }

    /**
     * Three incorrect old password attempts should show the lock-out error.
     */
    @Test
    void resetPassword_threeWrongAttempts_showsLockoutMessage() throws Exception {
        bl.createAccount("Taha", "taha@test.com", "pass123", "38820989", "n");

        simulateInput(
                "3",
                "taha@test.com",
                "wrong1",
                "newpass123",
                "3",
                "taha@test.com",
                "wrong2",
                "newpass123",
                "3",
                "taha@test.com",
                "wrong3",
                "newpass123",
                "0"
        );
        assertTrue(output().contains("3 wrong attempts"));
    }

    /**
     * Attempting to reset a password for an unregistered email should show the not-found error.
     */
    @Test
    void resetPassword_unknownEmail_showsErrorMessage() {
        simulateInput(
                "3",
                "ghost@test.com",
                "oldpass123",
                "newpass123",
                "0"
        );
        assertTrue(output().contains("No user with this email exists"));
    }

    // ─────────────────────────────────────────────
    // Manage Account Info (option 4 — not logged in)
    // ─────────────────────────────────────────────

    /**
     * Accessing Manage Account without being logged in should show the login-required error.
     */
    @Test
    void manageAccountInfo_notLoggedIn_showsLoginError() {
        simulateInput(
                "4",  // Manage Account
                "0"
        );
        assertTrue(output().contains("Please login first"));
    }

    // ─────────────────────────────────────────────
    // Admin flows
    // ─────────────────────────────────────────────

    /**
     * When an admin is logged in, option 1 should use the admin account-creation flow
     * and allow creating another account (including choosing admin/non-admin).
     */
    @Test
    void admin_createAccount_validInput_showsSuccessMessage() throws Exception {
        // Seed an admin and log in
        bl.createAccount("Admin", "admin@test.com", "pass123", "38820989", "y");
        bl.login("admin@test.com", "pass123");

        simulateInput(
                "1",                 // admin Create Account
                "New User",          // name
                "newuser@test.com",  // email
                "pass123",         // password
                "36620911",          // phone
                "n",                 // is admin?
                "0"                  // exit
        );

        assertTrue(output().contains("Account created successfully"));
        assertNotNull(bl.getAllUsers().stream()
                .filter(u -> u.getEmail().equalsIgnoreCase("newuser@test.com"))
                .findFirst()
                .orElse(null));
    }

    /**
     * When an admin is logged in, option 4 should open the admin user-management flow
     * and allow changing another user's status to SUSPENDED.
     */
    @Test
    void admin_manageUserAccounts_suspendUser_showsSuccessMessage() throws Exception {
        // Seed admin first so it appears as user #1
        bl.createAccount("Admin", "admin@test.com", "pass123", "38820989", "y");
        bl.createAccount("Target User", "user@test.com", "pass123", "38820988", "n");
        bl.login("admin@test.com", "pass123");

        simulateInput(
                "4",   // admin Manage User Accounts
                "2",   // Change status
                "2",   // select user #2 (Target User)
                "2",   // Set to Suspended
                "0"    // exit
        );

        assertTrue(output().contains("Status updated to SUSPENDED"));

        var targetUser = bl.getAllUsers().stream()
                .filter(u -> u.getEmail().equalsIgnoreCase("user@test.com"))
                .findFirst()
                .orElse(null);

        assertNotNull(targetUser);
        assertEquals(
                PropertyMarketPlaceSystem.DataLayer.Models.User.UserStatus.SUSPENDED,
                targetUser.getStatus()
        );
    }

    /**
     * When a user is logged in, option 5 should display the user account details through
     * the view profile feature
     */
    @Test
    void viewprofile_loggedin_showDataSuccessfully() throws Exception{
        bl.createAccount("Taha", "taha@test.com", "pass123", "38820989", "n");

        simulateInput(
                "2",             // Login
                "taha@test.com", // enter email
                "pass123",     // enter password
                "5",    // view profile
                "0" // exit
        );
        assertTrue(output().contains("ID: " + bl.getCurrentUser().getId()));
    }

    /**
     * When a user is logged in, option 5 should display the user account details through
     * the view profile feature
     */
    @Test
    void viewprofile_notLoggedin_noViewProfile() throws Exception{
        bl.createAccount("Taha", "taha@test.com", "pass123", "38820989", "n");

        simulateInput(
                "5",    // view profile
                "0" // exit
        );
        assertTrue(output().contains("Please choose a correct option. Login first to display all options."));
    }
    // ─────────────────────────────────────────────
    // Invalid menu choice
    // ─────────────────────────────────────────────

    /**
     * An out-of-range menu choice should display an invalid-choice error without crashing.
     * A non-numeric menu input should display an invalid-choice error without crashing.
     */
    @Test
    void run_invalidMenuChoice_showsErrorAndContinues() {
        simulateInput(
                "99",   // invalid
                "0"
        );
        assertTrue(output().contains("Invalid choice"));

        simulateInput(
                "abc",  // not a number
                "0"
        );
        assertTrue(output().contains("Invalid choice"));
    }

    @Test
    void admin_manageUserAccounts_invalidTarget_readsStatusBeforeReportingError() throws Exception {
        bl.createAccount("Admin", "admin@test.com", "pass123", "38820989", "y");
        bl.login("admin@test.com", "pass123");

        simulateInput("4", "2", "99", "1", "0");

        String printed = output();
        assertTrue(printed.contains("Set status to"));
        assertTrue(printed.indexOf("Set status to") < printed.indexOf("Invalid user number."));
        assertTrue(printed.contains("Returning to main menu"));
        assertFalse(printed.contains("Status updated"));
    }

}