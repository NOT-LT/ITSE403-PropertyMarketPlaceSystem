package tests.ManageProperties;

import PropertyMarketPlaceSystem.DataLayer.Datastore;
import PropertyMarketPlaceSystem.DataLayer.Models.Property;

import org.junit.Test;

import java.util.List;

import static PropertyMarketPlaceSystem.DataLayer.Models.Property.PropertyCategory.APARTMENT;
import static PropertyMarketPlaceSystem.DataLayer.Models.Property.PropertyType.RENT;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.Assert.*;

public class AddPropertyTest extends ManagePropertiesFixture {
    @Test
    public void MP001_signedOut() {
        Datastore.currentUser = null;
        assertNull(Datastore.currentUser);
        boolean result = service.addProperty(
                "Seef", "650", "2", "1", "1", "1", "1");
        assertFalse(result);
        assertTrue(out.toString(UTF_8).contains("You must be logged in to add a property."));
        assertEquals(List.of(first, second), dl.getAllProperties());
    }

    @Test
    public void MP002_blankAddress() {
        assertSame(owner, Datastore.currentUser);
        boolean result = service.addProperty(
                "   ", "650", "2", "1", "1", "1", "1");
        assertFalse(result);
        assertTrue(out.toString(UTF_8).contains("Address cannot be empty."));
        assertEquals(List.of(first, second), dl.getAllProperties());
    }

    @Test
    public void MP003_invalidType() {
        assertSame(owner, Datastore.currentUser);
        boolean result = service.addProperty(
                "Seef", "650", "2", "1", "1", "9", "1");
        assertFalse(result);
        assertTrue(out.toString(UTF_8).contains("Invalid choice."));
        assertEquals(List.of(first, second), dl.getAllProperties());
    }

    @Test
    public void MP004_zeroPrice() {
        assertSame(owner, Datastore.currentUser);
        boolean result = service.addProperty(
                "Seef", "0", "2", "1", "1", "SELL", "1");
        assertFalse(result);
        assertTrue(out.toString(UTF_8).contains("Price must be greater than zero."));
        assertEquals(List.of(first, second), dl.getAllProperties());
    }

    @Test
    public void MP005_missingCategory() {
        assertSame(owner, Datastore.currentUser);
        boolean result = service.addProperty(
                "Seef", "650", "2", "1", "1", "RENT", "0");
        assertFalse(result);
        assertTrue(out.toString(UTF_8).contains("Property category must be specified."));
        assertEquals(List.of(first, second), dl.getAllProperties());
    }

    @Test
    public void MP006_addRental() {
        assertSame(owner, Datastore.currentUser);
        boolean result = service.addProperty(
                " Seef ", "650", "2", "1", "1", "2", "2");
        assertTrue(result);
        assertTrue(out.toString(UTF_8).contains("Property added successfully."));
        assertEquals(3, dl.getAllProperties().size());
        Property p = dl.findPropertyById(103);
        assertEquals(owner.getId(), p.getOwnerId());
        assertEquals("Seef", p.getAddress());
        assertEquals(650, p.getPrice(), 0.0);
        assertEquals(RENT, p.getType());
        assertEquals(APARTMENT, p.getCategory());
    }
}
