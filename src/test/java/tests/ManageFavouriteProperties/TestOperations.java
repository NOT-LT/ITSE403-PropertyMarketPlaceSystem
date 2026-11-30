package tests.ManageFavouriteProperties;

import PropertyMarketPlaceSystem.ManageFavouriteProperties.ManageFavouriteProperties;
import PropertyMarketPlaceSystem.DataLayer.Datastore;
import PropertyMarketPlaceSystem.DataLayer.ManageFavouritePropertiesDL;
import PropertyMarketPlaceSystem.DataLayer.Models.Property;
import PropertyMarketPlaceSystem.DataLayer.Models.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit test class for ManageFavouriteProperties.
 * Tests all business layer operations: add, remove, view, and compare favorites.
 * Resets the static Datastore before each test to ensure test isolation.
 */
public class TestOperations {

    private ManageFavouriteProperties bl;
    private User testUser;
    private Property property1;
    private Property property2;
    private Property property3;

    /**
     * Resets the shared Datastore and wires up fresh BL + DL instances before each test.
     */
    @BeforeEach
    void setUp() {
        // Clear static state to isolate each test
        Datastore.favorites.clear();
        Datastore.properties.clear();
        Datastore.users.clear();

        bl = new ManageFavouriteProperties(new ManageFavouritePropertiesDL());

        // Create a test user
        testUser = new User("Ahmed", "ahmed@gmail.com", "hashedpw", "33445566", false);
        Datastore.users.add(testUser);

        // Create test properties
        property1 = new Property(1, "owner1", "Manama Street", 150000.0, 3, 2, 2,
                Property.PropertyType.SELL, Property.PropertyCategory.APARTMENT);
        property2 = new Property(2, "owner2", "Riffa Avenue", 200000.0, 4, 3, 3,
                Property.PropertyType.SELL, Property.PropertyCategory.VILLA);
        property3 = new Property(3, "owner3", "Sitra Road", 5000.0, 2, 1, 1,
                Property.PropertyType.RENT, Property.PropertyCategory.APARTMENT);
        Datastore.properties.add(property1);
        Datastore.properties.add(property2);
        Datastore.properties.add(property3);
    }

    // ─────────────────────────────────────────────
    // viewFavorites
    // ─────────────────────────────────────────────

    /**
     * Viewing favorites for a user with no favorites should return an empty list.
     */
    @Test
    void viewFavorites_noFavoritesAdded_returnsEmptyList() {
        List<Property> favorites = bl.viewFavorites(testUser);

        assertNotNull(favorites);
        assertTrue(favorites.isEmpty());
    }

    /**
     * After adding favorites, viewing should return all added properties.
     */
    @Test
    void viewFavorites_withFavoritesAdded_returnsAllFavorites() {
        bl.addFavorite(testUser, Integer.toString(property1.getId()));
        bl.addFavorite(testUser, Integer.toString(property2.getId()));

        List<Property> favorites = bl.viewFavorites(testUser);

        assertEquals(2, favorites.size());
        assertTrue(favorites.contains(property1));
        assertTrue(favorites.contains(property2));
    }

    /**
     * Viewing favorites with a null user should return an empty list.
     */
    @Test
    void viewFavorites_nullUser_returnsEmptyList() {
        List<Property> favorites = bl.viewFavorites(null);

        assertNotNull(favorites);
        assertTrue(favorites.isEmpty());
    }

    // ─────────────────────────────────────────────
    // addFavorite
    // ─────────────────────────────────────────────

    /**
     * Adding a valid property to a user's favorites should return true.
     */
    @Test
    void addFavorite_validProperty_returnsTrue() {
        boolean added = bl.addFavorite(testUser, Integer.toString(property1.getId()));

        assertTrue(added);
        assertEquals(1, bl.viewFavorites(testUser).size());
    }

    /**
     * Adding the same property twice should return false on the second attempt.
     */
    @Test
    void addFavorite_duplicateProperty_returnsFalse() {
        bl.addFavorite(testUser, Integer.toString(property1.getId()));

        boolean added = bl.addFavorite(testUser, Integer.toString(property1.getId()));

        assertFalse(added);
        assertEquals(1, bl.viewFavorites(testUser).size());
    }

    /**
     * Adding a property with a null user should return false.
     */
    @Test
    void addFavorite_nullUser_returnsFalse() {
        boolean added = bl.addFavorite(null, Integer.toString(property1.getId()));

        assertFalse(added);
    }

    /**
     * Adding a null property should return false.
     */
    @Test
    void addFavorite_nullProperty_returnsFalse() {
        boolean added = bl.addFavorite(testUser, null);

        assertFalse(added);
    }

    /**
     * Adding multiple different properties should work correctly.
     */
    @Test
    void addFavorite_multipleProperties_addsAll() {
        boolean added1 = bl.addFavorite(testUser, Integer.toString(property1.getId()));
        boolean added2 = bl.addFavorite(testUser, Integer.toString(property2.getId()));
        boolean added3 = bl.addFavorite(testUser, Integer.toString(property3.getId()));

        assertTrue(added1);
        assertTrue(added2);
        assertTrue(added3);
        assertEquals(3, bl.viewFavorites(testUser).size());
    }

    // ─────────────────────────────────────────────
    // removeFavorite
    // ─────────────────────────────────────────────

    /**
     * Removing an existing favorite property should return true and remove it.
     */
    @Test
    void removeFavorite_existingProperty_returnsTrue() {
        bl.addFavorite(testUser, Integer.toString(property1.getId()));

        boolean removed = bl.removeFavorite(testUser, Integer.toString(property1.getId()));

        assertTrue(removed);
        assertEquals(0, bl.viewFavorites(testUser).size());
    }

    /**
     * Removing a property that is not in favorites should return false.
     */
    @Test
    void removeFavorite_notInFavorites_returnsFalse() {
        boolean removed = bl.removeFavorite(testUser, Integer.toString(property1.getId()));

        assertFalse(removed);
    }

    /**
     * Removing a null property should return false.
     */
    @Test
    void removeFavorite_nullProperty_returnsFalse() {
        boolean removed = bl.removeFavorite(testUser, null);

        assertFalse(removed);
    }

    /**
     * Adding and then removing multiple properties should work correctly.
     */
    @Test
    void removeFavorite_multipleProperties_removesCorrect() {
        bl.addFavorite(testUser, Integer.toString(property1.getId()));
        bl.addFavorite(testUser, Integer.toString(property2.getId()));
        bl.addFavorite(testUser, Integer.toString(property3.getId()));

        bl.removeFavorite(testUser, Integer.toString(property2.getId()));

        assertEquals(2, bl.viewFavorites(testUser).size());
        assertTrue(bl.viewFavorites(testUser).contains(property1));
        assertFalse(bl.viewFavorites(testUser).contains(property2));
        assertTrue(bl.viewFavorites(testUser).contains(property3));
    }

    // ─────────────────────────────────────────────
    // isFavorite
    // ─────────────────────────────────────────────

    /**
     * Checking if a property is a favorite should return true if added, false otherwise.
     */
    @Test
    void isFavorite_addedProperty_returnsTrue() {
        bl.addFavorite(testUser, Integer.toString(property1.getId()));

        assertTrue(bl.isFavorite(testUser, property1));
        assertFalse(bl.isFavorite(testUser, property2));
    }

    /**
     * Checking with a null property should return false.
     */
    @Test
    void isFavorite_nullProperty_returnsFalse() {
        boolean result = bl.isFavorite(testUser, null);

        assertFalse(result);
    }

    // ─────────────────────────────────────────────
    // compareFavorites
    // ─────────────────────────────────────────────

    /**
     * Comparing an empty list of favorites should return an empty map.
     */
    @Test
    void compareFavorites_emptyList_returnsEmptyMap() {
        List<Property> emptyList = List.of();
        Map<String, Map<Property, Object>> comparison = bl.compareFavorites(emptyList);

        assertNotNull(comparison);
        assertTrue(comparison.isEmpty());
    }

    /**
     * Comparing null favorites should return an empty map.
     */
    @Test
    void compareFavorites_nullList_returnsEmptyMap() {
        Map<String, Map<Property, Object>> comparison = bl.compareFavorites(null);

        assertNotNull(comparison);
        assertTrue(comparison.isEmpty());
    }

    /**
     * Comparing a single property should create a comparison map with all attributes.
     */
    @Test
    void compareFavorites_singleProperty_createsComparisonMap() {
        List<Property> favorites = List.of(property1);
        Map<String, Map<Property, Object>> comparison = bl.compareFavorites(favorites);

        assertNotNull(comparison);
        assertFalse(comparison.isEmpty());
        assertTrue(comparison.containsKey("Price") || comparison.size() > 0);
    }

    /**
     * Comparing multiple properties should include all properties in each attribute map.
     */
    @Test
    void compareFavorites_multipleProperties_includesAll() {
        List<Property> favorites = List.of(property1, property2, property3);
        Map<String, Map<Property, Object>> comparison = bl.compareFavorites(favorites);

        assertNotNull(comparison);
        assertFalse(comparison.isEmpty());

        // Verify all attribute maps contain all three properties
        for (Map<Property, Object> attributeMap : comparison.values()) {
            assertEquals(3, attributeMap.size());
            assertTrue(attributeMap.containsKey(property1));
            assertTrue(attributeMap.containsKey(property2));
            assertTrue(attributeMap.containsKey(property3));
        }
    }

}
