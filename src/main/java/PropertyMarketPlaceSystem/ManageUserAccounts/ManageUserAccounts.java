package PropertyMarketPlaceSystem.ManageUserAccounts;

import PropertyMarketPlaceSystem.DataLayer.ManageUserAccountsDL;
import PropertyMarketPlaceSystem.DataLayer.Models.User;
import PropertyMarketPlaceSystem.DataLayer.Models.User.UserStatus;
import PropertyMarketPlaceSystem.Helpers.ConsolePrinter;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.regex.Pattern;

/**
 * Manages user account creation, authentication, password management, and admin controls.
 * Enforces validation rules and business constraints using the data layer.
 */
public class ManageUserAccounts {

    private final ManageUserAccountsDL userDataLayer;
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9](?:[a-zA-Z0-9._%+\\-]*[a-zA-Z0-9])?@"
                    + "(?:[a-zA-Z0-9](?:[a-zA-Z0-9\\-]{0,61}[a-zA-Z0-9])?\\.)+[a-zA-Z]{2,63}$",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern BAHRAINI_PHONE_PATTERN = Pattern.compile(
            "^(3\\d{7}|66\\d{6}|1[367]\\d{6}|80\\d{6}|18\\d{6}|62\\d{6})$"
    );

    public ManageUserAccounts(ManageUserAccountsDL manageUserAccountsDL) {
        userDataLayer = manageUserAccountsDL;
    }

    /**
     * Validates all fields and creates a new user account.
     * Prints all validation errors and returns false if a field is invalid.
     */
    public boolean createAccount(String name, String email, String password, String phoneNumber, String adminChoice) {
        List<String> errors = new ArrayList<>();

        if (name == null || name.trim().isEmpty())
            errors.add("Name cannot be empty.");

        if (!isValidEmail(email))
            errors.add("Invalid email.");

        if (password == null || password.length() < 6)
            errors.add("Password must be at least 6 characters.");

        if (!isValidBahrainiPhone(phoneNumber))
            errors.add("Invalid Bahraini phone number.");

        if (userDataLayer.findUserByEmail(email) != null)
            errors.add("This email already exists.");

        if (!errors.isEmpty()) {
            ConsolePrinter.error(String.join("\n", errors));
            return false;
        }

        boolean isAdmin = "y".equalsIgnoreCase(adminChoice == null ? "" : adminChoice.trim());
        String hashedPassword = hashPassword(password);
        User user = new User(name, email, hashedPassword, phoneNumber, isAdmin);
        userDataLayer.addUser(user);
        ConsolePrinter.success("Account created successfully.");
        return true;
    }

    /**
     * Authenticates a user by email and password.
     * Sets the current session user only if the account is ACTIVE.
     * Returns the User on success, or null if credentials are wrong.
     */
    public User login(String email, String password) {
        User user = userDataLayer.findUserByEmail(email);

        if (user == null || !user.getPassword().equals(hashPassword(password))) {
            ConsolePrinter.error("Invalid email or password.");
            return null;
        }

        if (user.getStatus() == UserStatus.ACTIVE) {
            userDataLayer.setCurrentUser(user);
            ConsolePrinter.success("Login successful.");
            ConsolePrinter.info(user.toString());
        } else if (user.getStatus() == UserStatus.SUSPENDED) {
            ConsolePrinter.error("Your account is SUSPENDED. Please contact the admin.");
        }
        return user;
    }


    /**
     * Verifies email and password credentials without starting a session.
     * Used for identity confirmation (e.g. before a password reset).
     */
    public boolean testCredentials(String email, String password) {
        User user = userDataLayer.findUserByEmail(email);

        if (user == null) {
            return false;
        }

        String hashedPassword = hashPassword(password);
        if (user.getPassword().equals(hashedPassword)) {
            if (user.getStatus() == User.UserStatus.ACTIVE){
                return true;
            }
            return true;
        }

        return false;
    }

    /**
     * Resets the password for the given email after basic validation.
     * The new password must be at least 6 characters.
     */
    public boolean resetPassword(String email, String newPassword) {
        if (newPassword == null || newPassword.length() < 6 || !isValidEmail(email)) {
            return false;
        }

        User user = userDataLayer.findUserByEmail(email);

        if (user == null) {
            return false;
        }

        user.setPassword(hashPassword(newPassword));
        return true;
    }

    /**
     * Returns true if an account with the given email exists.
     */
    public boolean isEmailRegistered(String email) {
        if (!isValidEmail(email))
            return false;

        User user = userDataLayer.findUserByEmail(email);

        return user != null;
    }

    /**
     * Updates the name and/or phone number of a user account.
     * Empty fields are ignored and the existing values are kept.
     * Prints an error and returns false if the new phone number is invalid.
     */
    public boolean updateAccountInfo(String email, String newName, String newPhoneNumber) {
        User user = userDataLayer.findUserByEmail(email);
        if (user == null) {
            // Fall back to the current session user
            user = userDataLayer.getCurrentUser();
            if (user == null) {
                ConsolePrinter.error("Failed to update account information.");
                return false;
            }
        }

        boolean changePhone = newPhoneNumber != null && !newPhoneNumber.trim().isEmpty();
        if (changePhone && !isValidBahrainiPhone(newPhoneNumber)) {
            ConsolePrinter.error("Invalid Bahraini phone number.");
            return false;
        }
        if (newName != null && !newName.trim().isEmpty()) {
            user.setName(newName);
        }
        if (changePhone) {
            user.setPhoneNumber(newPhoneNumber);
        }

        ConsolePrinter.success("Account updated successfully.");
        return true;
    }

    /**
     * Returns true if a user is currently logged in.
     */
    public boolean isLoggedIn() {
        return userDataLayer.getCurrentUser() != null;
    }

    /**
     * Returns the user currently logged in, or null if no session exists.
     */
    public User getCurrentUser() {
        return userDataLayer.getCurrentUser();
    }

    /**
     * Ends the current user session.
     */
    public void Logout() {
        userDataLayer.unsetCurrentUser();
    }

    /**
     * Validates an email address against RFC 5321/5322 constraints:
     * max 254 total chars, max 64 local part, no consecutive dots, and a regex format check.
     */
    public static boolean isValidEmail(String email) {
        if (email == null || email.isBlank() || email.length() > 254 || email.contains("..")) {
            return false;
        }

        int atIndex = email.lastIndexOf('@');
        if (atIndex < 1 || atIndex > 64) {
            return false;
        }

        return EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * Validates a Bahraini phone number.
     * Accepts numbers with or without the +973 / 973 country code prefix.
     * Supports mobile (3x, 66x), landline (13, 16, 17), government (80, 18), and pager (62) prefixes.
     */
    public static boolean isValidBahrainiPhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return false;
        }

        String normalized = phone.trim();

        if (normalized.startsWith("+973")) {
            normalized = normalized.substring(4);
        } else if (normalized.startsWith("973")) {
            normalized = normalized.substring(3);
        }

        normalized = normalized.trim();

        if (normalized.length() != 8) {
            return false;
        }

        return BAHRAINI_PHONE_PATTERN.matcher(normalized).matches();
    }

    /**
     * Updates the status of a user account.
     * Prevents suspending the last remaining admin.
     */
    public boolean updateUserStatus(User user, String statusChoice) {
        if (user == null) return false;

        UserStatus status = statusChoice == null ? null : switch (statusChoice.trim()) {
            case "1", "ACTIVE" -> UserStatus.ACTIVE;
            case "2", "SUSPENDED" -> UserStatus.SUSPENDED;
            default -> null;
        };
        if (statusChoice != null && status == null) {
            ConsolePrinter.error("Invalid choice. Please enter 1 or 2.");
            return false;
        }

        if (status == User.UserStatus.SUSPENDED && user.getIsAdmin() && userDataLayer.getAllAdmins().size() <= 1) {
            ConsolePrinter.error("Failed to update status.");
            return false; // can't suspend the last admin
        }

        user.setStatus(status);
        ConsolePrinter.success("Status updated to " + user.getStatus() + ".");
        return true;
    }

    /**
     * Grants or revokes admin privileges for a user.
     * Prevents revoking the last remaining admin's privileges.
     */
    public boolean updateUserAdmin(User user, String userResponse) {
        if (user == null) return false;

        String response = userResponse == null ? "" : userResponse.trim();
        boolean setToAdmin = response.equalsIgnoreCase("y") || response.equalsIgnoreCase("yes");
        if (!setToAdmin && user.getIsAdmin() && userDataLayer.getAllAdmins().size() <= 1) {
            ConsolePrinter.error("Failed to update admin status.");
            return false; // can't revoke the last admin's privileges
        }

        user.setAdmin(setToAdmin);
        ConsolePrinter.success("Admin status updated.");
        return true;
    }

    /**
     * Deletes a user account by email.
     * Prevents deletion of the last remaining admin.
     * Clears the session if the deleted user is currently logged in.
     */
    public boolean deleteUser(String email) {
        if (!isValidEmail(email)) return false;

        User user = userDataLayer.findUserByEmail(email);
        if (user == null) return false;

        if (user.getIsAdmin() && userDataLayer.getAllAdmins().size() <= 1) {
            return false; // do not allow deletion if the user to be deleted is the only admin
        }

        if (email.equals(getCurrentUser().getEmail()))
            userDataLayer.unsetCurrentUser();
        return userDataLayer.deleteUser(email) != null;
    }

    /**
     * Returns a list of all registered users.
     */
    public List<User> getAllUsers() {
        return userDataLayer.getAllUsers();
    }

    /**
     * Hashes a plain-text password using SHA-256.
     * Returns the result as a lowercase hex string.
     */
    private String hashPassword(String password) {
        try {
            // Create a MessageDigest object using the SHA-256 hashing algorithm
            MessageDigest md = MessageDigest.getInstance("SHA-256");

            // Convert the password string into bytes and hash it
            // The result is a byte array representing the hashed value
            byte[] hashedBytes = md.digest(password.getBytes());

            StringBuilder hexString = new StringBuilder();
            // Loop through each byte of the hashed result
            for (byte b : hashedBytes) {
                // Convert the byte to an unsigned integer and then to a hexadecimal string
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }

            // Return the final hashed password as a hexadecimal string
            return hexString.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }

    /**
     * Displays the user accounts menu and routes to the appropriate flow.
     * Menu options adapt dynamically based on login state and admin privileges.
     */
    public void run(Scanner scanner) {
        if (scanner == null) throw new IllegalArgumentException("Scanner cannot be null.");
        Map<String, Integer> resetAttempts = new HashMap<>();
        int choice;

        do {
            User currentUser = getCurrentUser();
            boolean isLoggedIn = currentUser != null;
            boolean isCurrentUserAdmin = isLoggedIn && currentUser.getIsAdmin();

            ConsolePrinter.title("MANAGE USER ACCOUNTS");

            ConsolePrinter.print("1. Create Account");
            if (!isLoggedIn) {
                ConsolePrinter.print("2. Login");
            } else {
                ConsolePrinter.print("2. Logout");
            }
            ConsolePrinter.print("3. Reset Password");
            if (!isCurrentUserAdmin) {
                ConsolePrinter.print("4. Manage Account & Info");
            } else {
                ConsolePrinter.print("4. Manage User Accounts");
            }
            if (isLoggedIn) {
                ConsolePrinter.print("5. View Profile");
            }
            ConsolePrinter.print("0. Back");

            try {
                choice = Integer.parseInt(ConsolePrinter.prompt(scanner, "\nEnter your choice: ").trim());
            } catch (NumberFormatException ex) {
                ConsolePrinter.error("Invalid choice. Please enter a number.");
                choice = -1;
                continue;
            }

            switch (choice) {
                case 1 -> createAccountPrompt(scanner, isCurrentUserAdmin);
                case 2 -> {
                    if (isLoggedIn) logout(true);
                    else loginPrompt(scanner);
                }
                case 3 -> resetPasswordPrompt(scanner, currentUser, resetAttempts);
                case 4 -> {
                    if (isCurrentUserAdmin) admin_manageAccountInfo(scanner);
                    else manageAccountInfo(scanner, currentUser);
                }
                case 5 -> viewProfile();
                case 0 -> ConsolePrinter.info("Returning to main menu...");
                default -> ConsolePrinter.error("Invalid choice. Please try again.");
            }
        } while (choice != 0);
    }

    /**
     * Collects user details and creates a new non-admin account.
     * Admins can also set admin privileges.
     */
    private void createAccountPrompt(Scanner scanner, boolean isCurrentUserAdmin) {
        ConsolePrinter.title(isCurrentUserAdmin ? "ADMIN: CREATE ACCOUNT" : "CREATE ACCOUNT");
        String name = ConsolePrinter.prompt(scanner, "Enter name: ");
        String email = ConsolePrinter.prompt(scanner, "Enter email: ");
        String password = ConsolePrinter.prompt(scanner, "Enter password: ");
        String phoneNumber = ConsolePrinter.prompt(scanner, "Enter phone number: ");
        String adminChoice = isCurrentUserAdmin ? ConsolePrinter.prompt(scanner, "Is admin? (y/n): ") : "";
        createAccount(name, email, password, phoneNumber, adminChoice);
    }

    /** Prompts for credentials and logs the user in. */
    private void loginPrompt(Scanner scanner) {
        ConsolePrinter.title("LOGIN");
        String email = ConsolePrinter.prompt(scanner, "Enter email: ");
        String password = ConsolePrinter.prompt(scanner, "Enter password: ");
        login(email, password);
    }

    private void viewProfile() {
        User currentUser = getCurrentUser();
        if (currentUser == null) {
            ConsolePrinter.error("Please choose a correct option. Login first to display all options.");
            return;
        }
        ConsolePrinter.title("==== MY PROFILE ====");
        ConsolePrinter.success("ID: " + currentUser.getId());
        ConsolePrinter.success("Email: " + currentUser.getEmail());
        ConsolePrinter.success("Phone Number: " + currentUser.getPhoneNumber());
        ConsolePrinter.success("Name: " + currentUser.getName());
        ConsolePrinter.success("Creation Date: " + currentUser.getCreatedAt());
        ConsolePrinter.print("");
    }

    /**
     * Logs out the current user and clears the session state.
     * The verbose flag controls whether a confirmation message is shown.
     */
    private void logout(boolean verbose) {
        Logout();
        if (verbose) ConsolePrinter.success("You have successfully logged out.");
    }

    /** Collects the account email and both passwords before attempting a reset. */
    private void resetPasswordPrompt(Scanner scanner, User currentUser, Map<String, Integer> resetAttempts) {
        ConsolePrinter.title("RESET PASSWORD");
        String emailPrompt = currentUser == null ? "Enter account email: "
                : "Enter account email (leave empty to use your own): ";
        String email = ConsolePrinter.prompt(scanner, emailPrompt);
        String oldPassword = ConsolePrinter.prompt(scanner, "Enter your old password: ");
        String newPassword = ConsolePrinter.prompt(scanner, "Enter your new password: ");
        performPasswordReset(email, oldPassword, newPassword, currentUser, resetAttempts);
    }

    /** Verifies the old password and counts failed reset submissions for each account. */
    private void performPasswordReset(String email, String oldPassword, String newPassword,
                                      User currentUser, Map<String, Integer> resetAttempts) {
        if (email.isBlank() && currentUser != null) email = currentUser.getEmail();
        if (!isEmailRegistered(email)) {
            ConsolePrinter.error("No user with this email exists");
            return;
        }

        String accountEmail = email.toLowerCase(Locale.ROOT);
        if (!testCredentials(email, oldPassword)) {
            int attempts = resetAttempts.merge(accountEmail, 1, Integer::sum);
            ConsolePrinter.error("Incorrect password (attempt " + attempts + "/3)");
            if (attempts == 3) {
                resetAttempts.remove(accountEmail);
                ConsolePrinter.error("\nYou have 3 wrong attempts, please try again later");
            }
            return;
        }

        resetAttempts.remove(accountEmail);
        if (resetPassword(email, newPassword)) {
            ConsolePrinter.success("Password reset successfully.");
        } else {
            ConsolePrinter.error("Password didn't meet the minimum requirements of 6 chars");
        }
    }

    /** Displays account management options for the currently logged-in user. */
    private void manageAccountInfo(Scanner scanner, User currentUser) {
        if (currentUser == null) {
            ConsolePrinter.error("Please login first to manage your account!");
            return;
        }

        ConsolePrinter.title("MANAGE ACCOUNT");
        ConsolePrinter.print("1. Update account information");
        ConsolePrinter.print("2. Delete account");
        ConsolePrinter.print("0. Back");

        switch (ConsolePrinter.prompt(scanner, "Enter choice: ").trim()) {
            case "1" -> updateAccountInfoPrompt(scanner, currentUser);
            case "2" -> deleteAccountPrompt(scanner, currentUser);
            case "0" -> { }
            default -> ConsolePrinter.error("Invalid choice. Please enter a number.");
        }
    }

    /**
     * Prompts for a new name and phone number and updates the user's account.
     * Empty input is ignored and the existing value is kept.
     */
    private void updateAccountInfoPrompt(Scanner scanner, User currentUser) {
        ConsolePrinter.info("Current Name: " + currentUser.getName());
        ConsolePrinter.info("Current Phone Number: " + currentUser.getPhoneNumber());
        String newName = ConsolePrinter.prompt(scanner, "Enter new name (leave empty to keep current): ");
        String newPhoneNumber = ConsolePrinter.prompt(scanner, "Enter new phone number (leave empty to keep current): ");
        updateAccountInfo(currentUser.getEmail(), newName, newPhoneNumber);
    }

    /** Asks for confirmation then deletes the user's own account and logs them out. */
    private void deleteAccountPrompt(Scanner scanner, User currentUser) {
        String confirmation = ConsolePrinter.prompt(scanner, "Are you sure you want to delete your account? (y/n): ");
        deleteAccount(currentUser, confirmation);
    }

    private void deleteAccount(User currentUser, String confirmation) {
        if (!confirmation.trim().equalsIgnoreCase("y")) {
            ConsolePrinter.info("Account deletion cancelled.");
            return;
        }

        boolean deleted = deleteUser(currentUser.getEmail());
        logout(false);
        if (deleted) {
            ConsolePrinter.success("Account deleted successfully. Bye.");
        } else {
            ConsolePrinter.error("Failed to delete account.");
        }
    }

    /**
     * Admin flow for managing any user account.
     * Displays a table of all users and allows the admin to update, suspend, delete, or promote them.
     */
    private void admin_manageAccountInfo(Scanner scanner) {
        ConsolePrinter.title("ADMIN: MANAGE USER ACCOUNTS");
        List<User> users = getAllUsers();
        printUsersTable(users);

        ConsolePrinter.print("1. Update name / phone");
        ConsolePrinter.print("2. Change status");
        ConsolePrinter.print("3. Delete account");
        ConsolePrinter.print("4. Set user to admin");
        ConsolePrinter.print("0. Cancel");

        switch (ConsolePrinter.prompt(scanner, "\nEnter your choice: ").trim()) {
            case "1" -> admin_updateAccountInfoPrompt(scanner, users);
            case "2" -> admin_updateUserStatusPrompt(scanner, users);
            case "3" -> admin_deleteAccountPrompt(scanner, users);
            case "4" -> admin_updateUserAdminPrompt(scanner, users);
            case "0" -> ConsolePrinter.info("Cancelled.");
            default -> ConsolePrinter.error("Invalid choice. Please enter a number.");
        }
    }

    private void admin_updateAccountInfoPrompt(Scanner scanner, List<User> users) {
        String index = ConsolePrinter.prompt(scanner, "Enter user number: ");
        String newName = ConsolePrinter.prompt(scanner, "Enter new name (leave empty to keep current): ");
        String newPhoneNumber = ConsolePrinter.prompt(scanner, "Enter new phone number (leave empty to keep current): ");
        User target = selectUser(users, index);
        if (target != null) updateAccountInfo(target.getEmail(), newName, newPhoneNumber);
    }

    private void admin_updateUserStatusPrompt(Scanner scanner, List<User> users) {
        String index = ConsolePrinter.prompt(scanner, "Enter user number: ");
        String statusChoice = ConsolePrinter.prompt(scanner, "Set status to (1) Active or (2) Suspended: ");
        User target = selectUser(users, index);
        if (target != null) updateUserStatus(target, statusChoice);
    }

    private void admin_deleteAccountPrompt(Scanner scanner, List<User> users) {
        String index = ConsolePrinter.prompt(scanner, "Enter user number: ");
        String confirmation = ConsolePrinter.prompt(scanner, "Are you sure you want to delete this account? (y/n): ");
        admin_deleteAccount(users, index, confirmation);
    }

    private void admin_deleteAccount(List<User> users, String index, String confirmation) {
        User target = selectUser(users, index);
        if (target == null) return;
        if (!confirmation.trim().equalsIgnoreCase("y")) {
            ConsolePrinter.info("Deletion cancelled.");
        } else if (deleteUser(target.getEmail())) {
            ConsolePrinter.success("Account deleted successfully.");
        } else {
            ConsolePrinter.error("Failed to delete account.");
        }
    }

    private void admin_updateUserAdminPrompt(Scanner scanner, List<User> users) {
        String index = ConsolePrinter.prompt(scanner, "Enter user number: ");
        String userResponse = ConsolePrinter.prompt(scanner, "Set as admin? (y/n): ");
        User target = selectUser(users, index);
        if (target != null) updateUserAdmin(target, userResponse);
    }

    /** Resolves the chosen row from the displayed user table. */
    private User selectUser(List<User> users, String input) {
        int index;
        try {
            index = Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            ConsolePrinter.error("Invalid input, please enter a number.");
            return null;
        }
        if (index < 1 || index > users.size()) {
            ConsolePrinter.error("Invalid user number.");
            return null;
        }
        return users.get(index - 1);
    }

    /**
     * Prints a formatted table of all registered users with their details.
     */
    private void printUsersTable(List<User> users) {
        // Print the table header with aligned column titles
        System.out.println("\n" + String.format("%-4s %-20s %-25s %-12s %-10s %-8s", "#", "Name", "Email", "Phone", "Status", "Admin"));
        // Print a separator line for better readability
        System.out.println("-".repeat(82));
        for (int i = 0; i < users.size(); i++) {
            User u = users.get(i);
            // Print user information in a formatted table row
            System.out.printf("%-4d %-20s %-25s %-12s %-10s %-8s%n",
                    i + 1,  // Row number
                    u.getName(),
                    u.getEmail(),
                    u.getPhoneNumber(),
                    u.getStatus(),
                    u.getIsAdmin() ? "Yes" : "No" // Show "Yes" if admin, otherwise "No"
            );
        }
        // Print a closing separator line at the bottom of the table
        System.out.println("-".repeat(82));
    }
}
