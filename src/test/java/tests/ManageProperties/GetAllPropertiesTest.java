package tests.ManageProperties;

import PropertyMarketPlaceSystem.DataLayer.Datastore;
import PropertyMarketPlaceSystem.DataLayer.Models.Property;

import org.junit.Test;

import java.util.List;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.Assert.*;

public class GetAllPropertiesTest extends ManagePropertiesFixture {
    @Test
    public void MP013_signedOut() {
        Datastore.currentUser = null;
        assertNull(Datastore.currentUser);
        List<Property> result = service.getAllProperties();
        assertEquals(List.of(), result);
        assertTrue(out.toString(UTF_8).contains("You must be logged in."));
        assertEquals(List.of(first, second), dl.getAllProperties());
    }

    @Test
    public void MP014_denyOwner() {
        assertSame(owner, Datastore.currentUser);
        List<Property> result = service.getAllProperties();
        assertEquals(List.of(), result);
        assertTrue(out.toString(UTF_8).contains("Access denied. Admin only."));
        assertEquals(List.of(first, second), dl.getAllProperties());
    }

    @Test
    public void MP015_denyEmpty() {
        Datastore.currentUser = other;
        Datastore.properties.clear();
        assertSame(other, Datastore.currentUser);
        List<Property> result = service.getAllProperties();
        assertEquals(List.of(), result);
        assertTrue(out.toString(UTF_8).contains("Access denied. Admin only."));
        assertTrue(dl.getAllProperties().isEmpty());
    }

    @Test
    public void MP016_adminAll() {
        Datastore.currentUser = admin;
        assertSame(admin, Datastore.currentUser);
        List<Property> result = service.getAllProperties();
        assertEquals(List.of(first, second), result);
        assertEquals("", out.toString(UTF_8));
        assertEquals(List.of(first, second), dl.getAllProperties());
    }

    @Test
    public void MP017_adminEmpty() {
        Datastore.currentUser = admin;
        Datastore.properties.clear();
        assertSame(admin, Datastore.currentUser);
        List<Property> result = service.getAllProperties();
        assertEquals(List.of(), result);
        assertEquals("", out.toString(UTF_8));
        assertTrue(dl.getAllProperties().isEmpty());
    }

    @Test
    public void MP018_adminSingle() {
        Datastore.currentUser = admin;
        dl.deleteProperty(101);
        assertSame(admin, Datastore.currentUser);
        List<Property> result = service.getAllProperties();
        assertEquals(List.of(second), result);
        assertEquals("", out.toString(UTF_8));
        assertEquals(List.of(second), dl.getAllProperties());
    }
}
