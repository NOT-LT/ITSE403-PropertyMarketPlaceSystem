package tests.ManageFavouriteProperties;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RemoveFavoriteTest extends ManageFavouritePropertiesFixture {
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
}
