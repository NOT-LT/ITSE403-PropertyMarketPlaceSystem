package tests.SearchForProperties;

import PropertyMarketPlaceSystem.SearchForProperties.SearchForProperties;
import PropertyMarketPlaceSystem.DataLayer.Datastore;
import PropertyMarketPlaceSystem.DataLayer.SearchForPropertiesDL;
import PropertyMarketPlaceSystem.DataLayer.Models.Property;
import PropertyMarketPlaceSystem.DataLayer.Models.Property.PropertyCategory;
import PropertyMarketPlaceSystem.DataLayer.Models.Property.PropertyType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestConsole {

    private final PrintStream originalOut = System.out;
    private ByteArrayOutputStream output;

    @BeforeEach
    void setUp() {
        Datastore.properties.clear();
        Datastore.properties.add(new Property(1, "u1", "Saar Gardens", 220000, 5, 4, 2, PropertyType.SELL, PropertyCategory.VILLA));
        Datastore.properties.add(new Property(2, "u2", "Juffair Heights", 550, 2, 1, 1, PropertyType.RENT, PropertyCategory.APARTMENT));

        output = new ByteArrayOutputStream();
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void tearDown() {

        System.setOut(originalOut);
    }

    @Test
    void run_choiceZero_exitsToMainMenu() {
        String input = "0\n";
        Scanner scanner = new Scanner(input);

        SearchForProperties pl = new SearchForProperties(new SearchForPropertiesDL());
        pl.run(scanner);

        String printed = output.toString(StandardCharsets.UTF_8);
        assertTrue(printed.contains("SEARCH FOR PROPERTIES"));
        assertTrue(printed.contains("Returning to main menu"));
    }

    @Test
    void run_invalidMenuChoice_showsInvalidChoiceMessage() {
        String input = "99\n0\n";
        Scanner scanner = new Scanner(input);

        SearchForProperties pl = new SearchForProperties(new SearchForPropertiesDL());
        pl.run(scanner);

        String printed = output.toString(StandardCharsets.UTF_8);
        assertTrue(printed.contains("Invalid choice. Please try again."));
    }

    @Test
    void run_searchByKeyword_withResults_printsFoundProperties() {
        String input = "2\nSaar\n0\n";
        Scanner scanner = new Scanner(input);

        SearchForProperties pl = new SearchForProperties(new SearchForPropertiesDL());
        pl.run(scanner);

        String printed = output.toString(StandardCharsets.UTF_8);
        assertTrue(printed.contains("SEARCH BY KEYWORD"));
        assertTrue(printed.contains("Found 1 property(ies):"));
        assertTrue(printed.contains("Saar Gardens"));
    }

    @Test
    void run_filterByLocation_noResults_printsNoPropertiesMessage() {
        String input = "3\nAmwaj\n0\n";
        Scanner scanner = new Scanner(input);

        SearchForProperties pl = new SearchForProperties(new SearchForPropertiesDL());
        pl.run(scanner);

        String printed = output.toString(StandardCharsets.UTF_8);
        assertTrue(printed.contains("FILTER BY LOCATION"));
        assertTrue(printed.contains("No properties found in 'Amwaj'."));
    }

    @Test
    void run_invalidMinimumPrice_readsMaximumPriceBeforeReportingError() {
        SearchForProperties searchForProperties = new SearchForProperties(new SearchForPropertiesDL());
        try (Scanner scanner = new Scanner("5\ninvalid\n2\n8\n2\n0\n")) {
            searchForProperties.run(scanner);
        }

        String printed = output.toString(StandardCharsets.UTF_8);
        assertTrue(printed.contains("Enter maximum price (BHD): "));
        assertTrue(printed.indexOf("Enter maximum price (BHD): ") < printed.indexOf("Invalid price."));
        assertTrue(printed.contains("PROPERTY DETAILS"));
        assertTrue(printed.contains("Address: Juffair Heights"));
    }

}
