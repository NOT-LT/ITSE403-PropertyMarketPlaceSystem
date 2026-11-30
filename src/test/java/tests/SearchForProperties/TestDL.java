package tests.SearchForProperties;

import PropertyMarketPlaceSystem.DataLayer.Datastore;
import PropertyMarketPlaceSystem.DataLayer.SearchForPropertiesDL;
import PropertyMarketPlaceSystem.DataLayer.Models.Property;
import PropertyMarketPlaceSystem.DataLayer.Models.Property.PropertyCategory;
import PropertyMarketPlaceSystem.DataLayer.Models.Property.PropertyType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TestDL {

    private SearchForPropertiesDL dl;

    @BeforeEach
    void setUp() {
        Datastore.properties.clear();
        Datastore.properties.add(new Property(10, "u1", "Seef District", 700, 1, 1, 1, PropertyType.RENT, PropertyCategory.APARTMENT));
        Datastore.properties.add(new Property(11, "u2", "Riffa Views", 185000, 4, 3, 2, PropertyType.SELL, PropertyCategory.VILLA));
        Datastore.properties.add(new Property(12, "u3", "Hamad Town", 80000, 3, 2, 1, PropertyType.SELL, PropertyCategory.HOUSE));
        dl = new SearchForPropertiesDL();
    }

    @Test
    void getAllProperties_returnsCopyOfDatastore() {
        List<Property> properties = dl.getAllProperties();
        assertEquals(3, properties.size());

        properties.clear();
        assertEquals(3, Datastore.properties.size());
    }

    @Test
    void getAvailableProperties_returnsAllCurrentProperties() {
        List<Property> properties = dl.getAvailableProperties();
        assertEquals(3, properties.size());
    }

    @Test
    void findPropertyById_validExistingId_returnsProperty() {
        Property property = dl.findPropertyById("11");
        assertNotNull(property);
        assertEquals("Riffa Views", property.getAddress());
    }

    @Test
    void findPropertyById_nonNumericId_returnsNull() {
        assertNull(dl.findPropertyById("abc"));
    }

    @Test
    void findPropertiesByLocation_caseInsensitivePartialMatch_returnsMatches() {
        List<Property> results = dl.findPropertiesByLocation("riFFa");
        assertEquals(1, results.size());
        assertEquals(11, results.get(0).getId());
    }

    @Test
    void findPropertiesByType_sell_returnsOnlySellProperties() {
        List<Property> results = dl.findPropertiesByType(PropertyType.SELL);
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(p -> p.getType() == PropertyType.SELL));
    }

    @Test
    void findPropertiesByPriceRange_inclusiveBounds_returnsMatches() {
        List<Property> results = dl.findPropertiesByPriceRange(700, 80000);
        assertEquals(2, results.size());
        assertTrue(results.stream().anyMatch(p -> p.getId() == 10));
        assertTrue(results.stream().anyMatch(p -> p.getId() == 12));
    }

    @Test
    void findPropertiesByMinBedrooms_returnsPropertiesAtOrAboveThreshold() {
        List<Property> results = dl.findPropertiesByMinBedrooms(3);
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(p -> p.getBedrooms() >= 3));
    }

    @Test
    void searchByKeyword_matchesAddressTypeAndCategory() {
        assertEquals(1, dl.searchByKeyword("seef").size());
        assertEquals(2, dl.searchByKeyword("sell").size());
        assertEquals(1, dl.searchByKeyword("villa").size());
    }
}
