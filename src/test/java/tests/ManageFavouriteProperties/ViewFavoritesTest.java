package tests.ManageFavouriteProperties;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ViewFavoritesTest extends ManageFavouritePropertiesFixture {
    @Test
    void FAV001_viewFavorites() {
        assertTrue(bl.viewFavorites(null).isEmpty());
    }

    @Test
    void FAV002_viewFavorites() {
        dl.addFavorite(user, p1);
        assertEquals(List.of(p1), bl.viewFavorites(user));
    }
}
