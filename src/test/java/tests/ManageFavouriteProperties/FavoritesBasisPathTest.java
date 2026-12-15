package tests.ManageFavouriteProperties;
import PropertyMarketPlaceSystem.ManageFavouriteProperties.ManageFavouriteProperties;
import PropertyMarketPlaceSystem.DataLayer.*;
import PropertyMarketPlaceSystem.DataLayer.Models.*;
import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

public class FavoritesBasisPathTest {
    private ManageFavouriteProperties bl;
    private ManageFavouritePropertiesDL dl;
    private User user;
    private Property p1, p2;
    @BeforeEach
    void setUp() {
        Datastore.favorites.clear();
        Datastore.properties.clear();
        Datastore.users.clear();
        dl = new ManageFavouritePropertiesDL();
        bl = new ManageFavouriteProperties(dl);
        user = new User("Ahmed", "ahmed@example.com", "hashedpw", "33445566", false);
        Datastore.users.add(user);
        p1 = new Property(1, user.getId(), "Manama Street", 150000.0, 3, 2, 2, Property.PropertyType.SELL, Property.PropertyCategory.APARTMENT);
        p2 = new Property(2, user.getId(), "Riffa Avenue", 200000.0, 4, 3, 3, Property.PropertyType.SELL, Property.PropertyCategory.VILLA);
        Datastore.properties.addAll(List.of(p1, p2));
    }

    @Test
    void FAV001_viewFavorites() {
        assertTrue(bl.viewFavorites(null).isEmpty());
    }

    @Test
    void FAV002_viewFavorites() {
        dl.addFavorite(user, p1);
        assertEquals(List.of(p1), bl.viewFavorites(user));
    }

    @Test
    void FAV003_addFavorite() {
        assertFalse(bl.addFavorite(null, "1"));
        assertTrue(Datastore.favorites.isEmpty());
    }

    @Test
    void FAV004_addFavorite() {
        assertFalse(bl.addFavorite(user, "999"));
        assertTrue(dl.getFavorites(user).isEmpty());
    }

    @Test
    void FAV005_addFavorite() {
        dl.addFavorite(user, p1);
        assertFalse(bl.addFavorite(user, "1"));
        assertEquals(List.of(p1), dl.getFavorites(user));
    }

    @Test
    void FAV006_addFavorite() {
        assertTrue(bl.addFavorite(user, "1"));
        assertEquals(List.of(p1), dl.getFavorites(user));
    }

    @Test
    void FAV007_removeFavorite() {
        dl.addFavorite(user, p1);
        assertFalse(bl.removeFavorite(null, "1"));
        assertEquals(List.of(p1), dl.getFavorites(user));
    }

    @Test
    void FAV008_removeFavorite() {
        dl.addFavorite(user, p1);
        assertFalse(bl.removeFavorite(user, "999"));
        assertEquals(List.of(p1), dl.getFavorites(user));
    }

    @Test
    void FAV009_removeFavorite() {
        dl.addFavorite(user, p1);
        assertFalse(bl.removeFavorite(user, "2"));
        assertEquals(List.of(p1), dl.getFavorites(user));
    }

    @Test
    void FAV010_removeFavorite() {
        dl.addFavorite(user, p1);
        assertTrue(bl.removeFavorite(user, "1"));
        assertTrue(dl.getFavorites(user).isEmpty());
    }

    @Test
    void FAV011_compareFavorites() {
        assertTrue(bl.compareFavorites(null).isEmpty());
    }

    @Test
    void FAV012_compareFavorites() {
        assertTrue(bl.compareFavorites(List.of()).isEmpty());
    }

    @Test
    void FAV013_compareFavorites() {
        checkComparison(List.of(p1));
    }

    @Test
    void FAV014_compareFavorites() {
        checkComparison(List.of(p1, p2));
    }

    @Test
    void FAV015_getFavoriteCount() {
        assertEquals(0, bl.getFavoriteCount(null));
    }

    @Test
    void FAV016_getFavoriteCount() {
        dl.addFavorite(user, p1);
        dl.addFavorite(user, p2);
        assertEquals(2, bl.getFavoriteCount(user));
    }
    private void checkComparison(List<Property> properties) {
        var result = bl.compareFavorites(properties);
        assertEquals(List.of("Price", "Size", "Bedrooms", "Bathrooms", "Location", "Type", "Status"), new ArrayList<>(result.keySet()));
        for (var values : result.values()) assertEquals(new HashSet<>(properties), values.keySet());
        for (Property p : properties) {
            assertEquals(p.getPrice(), result.get("Price").get(p));
            assertEquals(p.getAddress(), result.get("Size").get(p));
            assertEquals(p.getBedrooms(), result.get("Bedrooms").get(p));
            assertEquals(p.getBathrooms(), result.get("Bathrooms").get(p));
            assertEquals(p.getCategory(), result.get("Location").get(p));
            assertEquals(p.getType(), result.get("Type").get(p));
            assertEquals(p.getNumberOfFloors(), result.get("Status").get(p));
        }
    }
}
