package tests.SearchForProperties;

import PropertyMarketPlaceSystem.SearchForProperties.SearchForProperties;
import PropertyMarketPlaceSystem.DataLayer.Datastore;
import PropertyMarketPlaceSystem.DataLayer.SearchForPropertiesDL;
import PropertyMarketPlaceSystem.DataLayer.Models.Property;
import PropertyMarketPlaceSystem.DataLayer.Models.Property.PropertyCategory;
import PropertyMarketPlaceSystem.DataLayer.Models.Property.PropertyType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TestOperations {

    private SearchForProperties bl;

    @BeforeEach
    void setUp() {
        Datastore.properties.clear();
        Datastore.properties.add(new Property(1, "u1", "Saar Gardens", 220000, 5, 4, 2, PropertyType.SELL, PropertyCategory.VILLA));
        Datastore.properties.add(new Property(2, "u2", "Juffair Heights", 550, 2, 1, 1, PropertyType.RENT, PropertyCategory.APARTMENT));
        Datastore.properties.add(new Property(3, "u3", "Isa Town", 75000, 0, 0, 0, PropertyType.SELL, PropertyCategory.LAND));
        bl = new SearchForProperties(new SearchForPropertiesDL());
    }

    @Test
    void getAllAvailableProperties_returnsAllProperties() {
        List<Property> results = bl.getAllAvailableProperties();
        assertEquals(3, results.size());
    }

    @Test
    void searchByKeyword_blankKeyword_returnsEmptyList() {
        assertTrue(bl.searchByKeyword("   ").isEmpty());
    }

    @Test
    void searchByKeyword_validKeyword_returnsMatches() {
        List<Property> results = bl.searchByKeyword("saar");
        assertEquals(1, results.size());
        assertEquals("Saar Gardens", results.get(0).getAddress());
    }

    @Test
    void filterByLocation_nullLocation_returnsEmptyList() {
        assertTrue(bl.filterByLocation(null).isEmpty());
    }

    @Test
    void filterByType_nullType_returnsEmptyList() {
        assertTrue(bl.filterByType(null).isEmpty());
    }

    @Test
    void filterByType_sell_returnsOnlySellProperties() {
        List<Property> results = bl.filterByType("1");
        assertEquals(2, results.size());
        assertTrue(results.stream().allMatch(p -> p.getType() == PropertyType.SELL));
    }

    @Test
    void filterByPriceRange_invalidRange_returnsEmptyList() {
        assertTrue(bl.filterByPriceRange("1000", "100").isEmpty());
        assertTrue(bl.filterByPriceRange("-1", "100").isEmpty());
    }

    @Test
    void filterByPriceRange_validRange_returnsMatches() {
        List<Property> results = bl.filterByPriceRange("500", "1000");
        assertEquals(1, results.size());
        assertEquals("Juffair Heights", results.get(0).getAddress());
    }

    @Test
    void filterByMinBedrooms_negative_returnsEmptyList() {
        assertTrue(bl.filterByMinBedrooms("-1").isEmpty());
    }

    @Test
    void findPropertyById_blank_returnsNull() {
        assertNull(bl.findPropertyById(""));
        assertNull(bl.findPropertyById(null));
    }

    @Test
    void findPropertyById_existingId_returnsProperty() {
        Property property = bl.findPropertyById("2");
        assertNotNull(property);
        assertEquals("Juffair Heights", property.getAddress());
    }

    @Test
    void advancedSearch_combinedFilters_returnsExpectedProperty() {
        List<Property> results = bl.advancedSearch("Saar", "Saar", "1", "200000.0", "230000.0", "4");
        assertEquals(1, results.size());
        assertEquals(1, results.get(0).getId());
    }

    @Test
    void advancedSearch_onlyMaxPrice_filtersCorrectly() {
        List<Property> results = bl.advancedSearch(null, null, null, null, "1000.0", null);
        assertEquals(1, results.size());
        assertEquals(2, results.get(0).getId());
    }

    @Test
    void getPropertyTypes_returnsEnumValues() {
        PropertyType[] types = bl.getPropertyTypes();
        assertNotNull(types);
        assertTrue(types.length >= 2);
        assertTrue(List.of(types).contains(PropertyType.SELL));
        assertTrue(List.of(types).contains(PropertyType.RENT));
    }
}
