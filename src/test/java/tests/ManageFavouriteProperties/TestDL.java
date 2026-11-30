package tests.ManageFavouriteProperties;

import PropertyMarketPlaceSystem.DataLayer.Datastore;
import PropertyMarketPlaceSystem.DataLayer.ManageFavouritePropertiesDL;
import PropertyMarketPlaceSystem.DataLayer.Models.Property;
import PropertyMarketPlaceSystem.DataLayer.Models.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit test class for ManageFavouritePropertiesDL.
 * Tests all data layer operations: add, remove, find, and query favorites.
 * Resets the static Datastore before each test to ensure test isolation.
 */
public class TestDL {

    private ManageFavouritePropertiesDL dl;
    private User user1;
    private User user2;
    private Property property1;
    private Property property2;
    private Property property3;

    /**
     * Resets the shared Datastore and creates fresh DL instance before each test.
     */
    @BeforeEach
    void setUp() {
        // Clear static state to isolate each test
        Datastore.favorites.clear();
        Datastore.properties.clear();
        Datastore.users.clear();

        dl = new ManageFavouritePropertiesDL();

        // Create test users
        user1 = new User("Ahmed", "ahmed@gmail.com", "hashedpw", "33445566", false);
        user2 = new User("Fatima", "fatima@gmail.com", "hashedpw", "33224455", false);
        Datastore.users.add(user1);
        Datastore.users.add(user2);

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
    // addFavorite
    // ─────────────────────────────────────────────

    /**
     * Adding a favorite should store it in the datastore.
     */
    @Test
    void addFavorite_validUserAndProperty_storesInDatastore() {
        dl.addFavorite(user1, property1);

        List<Property> favorites = dl.getFavorites(user1);

        assertEquals(1, favorites.size());
        assertTrue(favorites.contains(property1));
    }

    /**
     * Adding multiple favorites for a user should store all of them.
     */
    @Test
    void addFavorite_multipleProperties_storesAll() {
        dl.addFavorite(user1, property1);
        dl.addFavorite(user1, property2);
        dl.addFavorite(user1, property3);

        List<Property> favorites = dl.getFavorites(user1);

        assertEquals(3, favorites.size());
        assertTrue(favorites.contains(property1));
        assertTrue(favorites.contains(property2));
        assertTrue(favorites.contains(property3));
    }

    /**
     * Different users should have independent favorite lists.
     */
    @Test
    void addFavorite_differentUsers_independentFavorites() {
        dl.addFavorite(user1, property1);
        dl.addFavorite(user2, property2);

        List<Property> user1Favorites = dl.getFavorites(user1);
        List<Property> user2Favorites = dl.getFavorites(user2);

        assertEquals(1, user1Favorites.size());
        assertEquals(1, user2Favorites.size());
        assertTrue(user1Favorites.contains(property1));
        assertTrue(user2Favorites.contains(property2));
    }

    // ─────────────────────────────────────────────
    // removeFavorite
    // ─────────────────────────────────────────────

    /**
     * Removing an existing favorite should delete it from the datastore.
     */
    @Test
    void removeFavorite_existingFavorite_removesFromDatastore() {
        dl.addFavorite(user1, property1);
        dl.addFavorite(user1, property2);

        dl.removeFavorite(user1, property1);

        List<Property> favorites = dl.getFavorites(user1);

        assertEquals(1, favorites.size());
        assertFalse(favorites.contains(property1));
        assertTrue(favorites.contains(property2));
    }

    // ─────────────────────────────────────────────
    // isFavorite
    // ─────────────────────────────────────────────

    /**
     * Checking if a property is a favorite should return true if added, false otherwise.
     */
    @Test
    void isFavorite_addedProperty_returnsTrue() {
        dl.addFavorite(user1, property1);

        assertTrue(dl.isFavorite(user1, property1));
        assertFalse(dl.isFavorite(user1, property2));
    }

    // ─────────────────────────────────────────────
    // getFavorites
    // ─────────────────────────────────────────────

    /**
     * Getting favorites for a user with no favorites should return an empty list.
     */
    @Test
    void getFavorites_noFavoritesAdded_returnsEmptyList() {
        List<Property> favorites = dl.getFavorites(user1);

        assertNotNull(favorites);
        assertTrue(favorites.isEmpty());
    }

    /**
     * Getting favorites should return all added properties.
     */
    @Test
    void getFavorites_withFavoritesAdded_returnsAll() {
        dl.addFavorite(user1, property1);
        dl.addFavorite(user1, property2);
        dl.addFavorite(user1, property3);

        List<Property> favorites = dl.getFavorites(user1);

        assertEquals(3, favorites.size());
        assertTrue(favorites.contains(property1));
        assertTrue(favorites.contains(property2));
        assertTrue(favorites.contains(property3));
    }

    /**
     * Each user's favorites should be independent.
     */
    @Test
    void getFavorites_differentUsers_independentLists() {
        dl.addFavorite(user1, property1);
        dl.addFavorite(user1, property2);
        dl.addFavorite(user2, property3);

        List<Property> user1Favorites = dl.getFavorites(user1);
        List<Property> user2Favorites = dl.getFavorites(user2);

        assertEquals(2, user1Favorites.size());
        assertEquals(1, user2Favorites.size());
        assertTrue(user1Favorites.contains(property1));
        assertTrue(user2Favorites.contains(property3));
    }

    // ─────────────────────────────────────────────
    // findPropertyById
    // ─────────────────────────────────────────────

    /**
     * Finding a property by valid ID should return the correct property.
     */
    @Test
    void findPropertyById_validId_returnsProperty() {
        Property found = dl.findPropertyById("1");

        assertNotNull(found);
        assertEquals(1, found.getId());
        assertEquals("Manama Street", found.getAddress());
    }

    /**
     * Finding a property with invalid ID should return null.
     */
    @Test
    void findPropertyById_invalidId_returnsNull() {
        Property found = dl.findPropertyById("999");

        assertNull(found);
    }

    // ─────────────────────────────────────────────
    // getAllProperties
    // ─────────────────────────────────────────────

    /**
     * Getting all properties should return all added properties.
     */
    @Test
    void getAllProperties_withPropertiesAdded_returnsAll() {
        List<Property> allProperties = dl.getAllProperties();

        assertEquals(3, allProperties.size());
        assertTrue(allProperties.contains(property1));
        assertTrue(allProperties.contains(property2));
        assertTrue(allProperties.contains(property3));
    }

    /**
     * Getting all properties on empty datastore should return empty list.
     */
    @Test
    void getAllProperties_emptyDatastore_returnsEmptyList() {
        Datastore.properties.clear();

        List<Property> allProperties = dl.getAllProperties();

        assertNotNull(allProperties);
        assertTrue(allProperties.isEmpty());
    }

}
