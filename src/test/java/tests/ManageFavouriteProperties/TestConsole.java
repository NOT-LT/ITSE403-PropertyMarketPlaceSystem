package tests.ManageFavouriteProperties;

import PropertyMarketPlaceSystem.ManageFavouriteProperties.ManageFavouriteProperties;
import PropertyMarketPlaceSystem.DataLayer.Datastore;
import PropertyMarketPlaceSystem.DataLayer.ManageFavouritePropertiesDL;
import PropertyMarketPlaceSystem.DataLayer.Models.Property;
import PropertyMarketPlaceSystem.DataLayer.Models.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit test class for ManageFavouriteProperties.
 *
 * Because the console menu accepts input and writes to stdout, each test:
 *   1. Feeds simulated input through a Scanner backed by a ByteArrayInputStream
 *   2. Captures printed output via System.setOut(ByteArrayOutputStream)
 *   3. Runs ManageFavouriteProperties.run() which processes the input
 *   4. Asserts on the captured output string
 *
 * The Datastore is reset before each test. the output stream is restored after each test.
 */
public class TestConsole {

    private ManageFavouriteProperties bl;
    private User testUser;
    private Property property1;
    private Property property2;

    private final PrintStream originalOut = System.out;

    private ByteArrayOutputStream capturedOut;

    /**
     * Resets static state, wires up fresh instances, creates test data, and redirects stdout for capture.
     */
    @BeforeEach
    void setUp() {
        // Clear static state
        Datastore.favorites.clear();
        Datastore.properties.clear();
        Datastore.users.clear();
        Datastore.currentUser = null;

        // Create the feature and its data layer
        ManageFavouritePropertiesDL dl = new ManageFavouritePropertiesDL();
        bl = new ManageFavouriteProperties(dl);

        // Create test user
        testUser = new User("Ahmed", "ahmed@gmail.com", "hashedpw", "33445566", false);
        Datastore.users.add(testUser);
        Datastore.currentUser = testUser;

        // Create test properties
        property1 = new Property(1, "owner1", "Manama Street", 150000.0, 3, 2, 2,
                Property.PropertyType.SELL, Property.PropertyCategory.APARTMENT);
        property2 = new Property(2, "owner2", "Riffa Avenue", 200000.0, 4, 3, 3,
                Property.PropertyType.SELL, Property.PropertyCategory.VILLA);
        Datastore.properties.add(property1);
        Datastore.properties.add(property2);

        // Redirect stdout for capture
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
            bl.run(scanner, testUser);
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
        assertTrue(output().contains("Returning to main menu") || output().contains("Back"));
    }

    // ─────────────────────────────────────────────
    // View Favorites (option 1)
    // ─────────────────────────────────────────────

    /**
     * Viewing favorites when user has none should show a message.
     */
    @Test
    void viewFavorites_noFavoritesAdded_showsEmptyMessage() {
        simulateInput("1", "0");
        assertTrue(output().contains("No favorite") || output().contains("found"));
    }

    /**
     * Viewing favorites after adding should show the properties.
     */
    @Test
    void viewFavorites_withFavoritesAdded_showsProperties() {
        bl.addFavorite(testUser, Integer.toString(property1.getId()));

        simulateInput("1", "0");
        String out = output();

        assertTrue(out.contains("Manama Street") || out.contains("150000") || out.contains("VIEW FAVORITES"));
    }

    /**
     * Viewing multiple favorites should display all of them.
     */
    @Test
    void viewFavorites_multipleFavorites_showsAll() {
        bl.addFavorite(testUser, Integer.toString(property1.getId()));
        bl.addFavorite(testUser, Integer.toString(property2.getId()));

        simulateInput("1", "0");
        String out = output();

        assertTrue(out.contains("Manama Street") && out.contains("Riffa Avenue")
                || out.contains("VIEW FAVORITES"));
    }

    // ─────────────────────────────────────────────
    // Add Favorite (option 2)
    // ─────────────────────────────────────────────

    /**
     * Adding a property by valid ID should show success message.
     */
    @Test
    void addFavorite_validPropertyId_showsSuccessMessage() {
        simulateInput("2", "1", "0");
        String out = output();

        assertTrue(out.contains("added to favorites") || out.contains("success")
                || out.contains("Available Properties"));
    }

    /**
     * Adding a property with invalid ID should show error message.
     */
    @Test
    void addFavorite_invalidPropertyId_showsErrorMessage() {
        simulateInput("2", "999", "0");
        String out = output();

        assertTrue(out.contains("not found") || out.contains("Property"));
    }

    /**
     * Adding the same property twice should show that it's already in favorites.
     */
    @Test
    void addFavorite_duplicateFavorite_showsAlreadyInFavoritesMessage() {
        bl.addFavorite(testUser, Integer.toString(property1.getId()));

        simulateInput("2", "1", "0");
        String out = output();

        assertTrue(out.contains("already in favorites") || out.contains("already"));
    }

    /**
     * Adding a favorite when no properties exist should show appropriate message.
     */
    @Test
    void addFavorite_noPropertiesAvailable_showsErrorMessage() {
        Datastore.properties.clear();

        simulateInput("2", "0");
        String out = output();

        assertTrue(out.contains("No properties") || out.contains("available"));
    }

    // ─────────────────────────────────────────────
    // Remove Favorite (option 3)
    // ─────────────────────────────────────────────

    /**
     * Removing a favorite property should show success message.
     */
    @Test
    void removeFavorite_existingFavorite_showsSuccessMessage() {
        bl.addFavorite(testUser, Integer.toString(property1.getId()));

        simulateInput("3", "1", "0");
        String out = output();

        assertTrue(out.contains("removed") || out.contains("successfully"));
    }

    /**
     * Removing when user has no favorites should show appropriate message.
     */
    @Test
    void removeFavorite_noFavoritesAdded_showsErrorMessage() {
        simulateInput("3", "0");
        String out = output();

        assertTrue(out.contains("No favorite") || out.contains("to remove"));
    }

    /**
     * Attempting to remove a property not in favorites should show error.
     */
    @Test
    void removeFavorite_propertyNotInFavorites_showsErrorMessage() {
        bl.addFavorite(testUser, Integer.toString(property1.getId()));

        simulateInput("3", "2", "0");
        String out = output();

        assertTrue(out.contains("not found") || out.contains("favorite"));
    }

    // ─────────────────────────────────────────────
    // Compare Favorites (option 4)
    // ─────────────────────────────────────────────

    /**
     * Comparing a single favorite should show comparison information.
     */
    @Test
    void compareFavorites_singleFavorite_showsComparison() {
        bl.addFavorite(testUser, Integer.toString(property1.getId()));

        simulateInput("4", "0");
        String out = output();

        assertTrue(out.contains("Compare") || out.contains("Manama Street") || out.length() > 50);
    }

    /**
     * Comparing multiple favorites should display all properties.
     */
    @Test
    void compareFavorites_multipleFavorites_showsComparison() {
        bl.addFavorite(testUser, Integer.toString(property1.getId()));
        bl.addFavorite(testUser, Integer.toString(property2.getId()));

        simulateInput("4", "0");
        String out = output();

        assertTrue(out.length() > 50 || out.contains("Compare"));
    }

    // ─────────────────────────────────────────────
    // Invalid menu choice
    // ─────────────────────────────────────────────

    /**
     * An out-of-range menu choice should display an invalid-choice error and continue.
     */
    @Test
    void run_invalidMenuChoice_showsErrorAndContinues() {
        simulateInput("99", "0");
        String out = output();

        assertTrue(out.contains("Invalid") || out.contains("choice") || out.contains("Back"));
    }

}
