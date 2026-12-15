package tests.ManageFavouriteProperties;

import PropertyMarketPlaceSystem.DataLayer.Models.Property;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CompareFavoritesTest extends ManageFavouritePropertiesFixture {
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
