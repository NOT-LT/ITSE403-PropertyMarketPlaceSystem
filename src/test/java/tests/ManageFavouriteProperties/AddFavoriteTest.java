package tests.ManageFavouriteProperties;

import PropertyMarketPlaceSystem.DataLayer.Datastore;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AddFavoriteTest extends ManageFavouritePropertiesFixture {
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
}
