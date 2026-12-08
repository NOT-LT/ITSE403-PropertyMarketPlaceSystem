package tests.ManageProperties;

import PropertyMarketPlaceSystem.DataLayer.Datastore;

import org.junit.Test;

import java.util.List;

import static PropertyMarketPlaceSystem.DataLayer.Models.Property.PropertyCategory.HOUSE;
import static PropertyMarketPlaceSystem.DataLayer.Models.Property.PropertyCategory.VILLA;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.Assert.*;

public class UpdatePropertyTest extends ManagePropertiesFixture {
    @Test
    public void MP019_signedOut() {
        Datastore.currentUser = null;
        assertNull(Datastore.currentUser);
        boolean result = service.updateProperty(
                "101", "Seef", "850", "3", "2", "1", "3");
        assertFalse(result);
        assertTrue(out.toString(UTF_8).contains("You must be logged in to update a property."));
        assertEquals(List.of(first, second), dl.getAllProperties());
        assertEquals("Manama", first.getAddress());
        assertEquals(500, first.getPrice(), 0.0);
    }

    @Test
    public void MP020_invalidId() {
        assertSame(owner, Datastore.currentUser);
        boolean result = service.updateProperty(
                "abc", "Seef", "850", "3", "2", "1", "3");
        assertFalse(result);
        assertTrue(out.toString(UTF_8).contains("Invalid ID."));
        assertEquals(List.of(first, second), dl.getAllProperties());
        assertEquals("Manama", first.getAddress());
        assertEquals(500, first.getPrice(), 0.0);
    }

    @Test
    public void MP021_missingId() {
        assertSame(owner, Datastore.currentUser);
        boolean result = service.updateProperty(
                "999", "Seef", "850", "3", "2", "1", "3");
        assertFalse(result);
        assertTrue(out.toString(UTF_8).contains("Property #999 not found."));
        assertEquals(List.of(first, second), dl.getAllProperties());
        assertEquals("Manama", first.getAddress());
        assertEquals(500, first.getPrice(), 0.0);
    }

    @Test
    public void MP022_notOwner() {
        Datastore.currentUser = other;
        assertSame(other, Datastore.currentUser);
        boolean result = service.updateProperty(
                "101", "Seef", "850", "3", "2", "1", "3");
        assertFalse(result);
        assertTrue(out.toString(UTF_8).contains("Access denied. You can only update your own properties."));
        assertEquals(List.of(first, second), dl.getAllProperties());
        assertEquals("Manama", first.getAddress());
        assertEquals(500, first.getPrice(), 0.0);
    }

    @Test
    public void MP023_partialEdit() {
        assertSame(owner, Datastore.currentUser);
        boolean result = service.updateProperty(
                "101", "", "625", "0", "", "0", "0");
        assertTrue(result);
        assertTrue(out.toString(UTF_8).contains("Property updated successfully."));
        assertEquals(625, first.getPrice(), 0.0);
        assertEquals("Manama", first.getAddress());
        assertEquals(2, first.getBedrooms());
        assertEquals(1, first.getBathrooms());
        assertEquals(1, first.getNumberOfFloors());
        assertEquals(HOUSE, first.getCategory());
    }

    @Test
    public void MP024_adminEdit() {
        Datastore.currentUser = admin;
        assertSame(admin, Datastore.currentUser);
        boolean result = service.updateProperty(
                "101", " Seef ", "850", "3", "2", "2", "3");
        assertTrue(result);
        assertTrue(out.toString(UTF_8).contains("Property updated successfully."));
        assertEquals("Seef", first.getAddress());
        assertEquals(850, first.getPrice(), 0.0);
        assertEquals(VILLA, first.getCategory());
        assertEquals(owner.getId(), first.getOwnerId());
    }
}
