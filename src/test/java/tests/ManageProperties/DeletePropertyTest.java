package tests.ManageProperties;

import PropertyMarketPlaceSystem.DataLayer.Datastore;

import org.junit.Test;

import java.util.List;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.Assert.*;

public class DeletePropertyTest extends ManagePropertiesFixture {
    @Test
    public void MP025_signedOut() {
        Datastore.currentUser = null;
        assertNull(Datastore.currentUser);
        boolean result = service.deleteProperty(
                "101", "y");
        assertFalse(result);
        assertTrue(out.toString(UTF_8).contains("You must be logged in to delete a property."));
        assertEquals(List.of(first, second), dl.getAllProperties());
    }

    @Test
    public void MP026_adminCancel() {
        Datastore.currentUser = admin;
        assertSame(admin, Datastore.currentUser);
        boolean result = service.deleteProperty(
                "0", "y");
        assertFalse(result);
        assertTrue(out.toString(UTF_8).contains("Cancelled."));
        assertEquals(List.of(first, second), dl.getAllProperties());
    }

    @Test
    public void MP027_declined() {
        assertSame(owner, Datastore.currentUser);
        boolean result = service.deleteProperty(
                "101", "n");
        assertFalse(result);
        assertTrue(out.toString(UTF_8).contains("Deletion cancelled."));
        assertEquals(List.of(first, second), dl.getAllProperties());
    }

    @Test
    public void MP028_missing() {
        assertSame(owner, Datastore.currentUser);
        boolean result = service.deleteProperty(
                "999", "y");
        assertFalse(result);
        assertTrue(out.toString(UTF_8).contains("Property #999 not found."));
        assertEquals(List.of(first, second), dl.getAllProperties());
    }

    @Test
    public void MP029_notOwner() {
        Datastore.currentUser = other;
        assertSame(other, Datastore.currentUser);
        boolean result = service.deleteProperty(
                "101", "y");
        assertFalse(result);
        assertTrue(out.toString(UTF_8).contains("Access denied. You can only delete your own properties."));
        assertEquals(List.of(first, second), dl.getAllProperties());
    }

    @Test
    public void MP030_confirmed() {
        assertSame(owner, Datastore.currentUser);
        boolean result = service.deleteProperty(
                "101", " Y ");
        assertTrue(result);
        assertTrue(out.toString(UTF_8).contains("Property deleted successfully."));
        assertNull(dl.findPropertyById(101));
        assertEquals(List.of(second), dl.getAllProperties());
    }
}
