package tests.ManageFavouriteProperties;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class GetFavoriteCountTest extends ManageFavouritePropertiesFixture {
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
}
