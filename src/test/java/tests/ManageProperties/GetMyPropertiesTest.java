package tests.ManageProperties;

import PropertyMarketPlaceSystem.DataLayer.Datastore;
import PropertyMarketPlaceSystem.DataLayer.Models.Property;

import org.junit.Test;

import java.util.List;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.Assert.*;

public class GetMyPropertiesTest extends ManagePropertiesFixture {
    @Test
    public void MP007_signedOut() {
        Datastore.currentUser = null;
        assertNull(Datastore.currentUser);
        List<Property> result = service.getMyProperties();
        assertEquals(List.of(), result);
        assertTrue(out.toString(UTF_8).contains("You must be logged in to view your properties."));
        assertEquals(List.of(first, second), dl.getAllProperties());
    }

    @Test
    public void MP008_ownerOnly() {
        assertSame(owner, Datastore.currentUser);
        List<Property> result = service.getMyProperties();
        assertEquals(List.of(first), result);
        assertEquals("", out.toString(UTF_8));
        assertEquals(List.of(first, second), dl.getAllProperties());
    }

    @Test
    public void MP009_switchOwner() {
        Datastore.currentUser = other;
        assertSame(other, Datastore.currentUser);
        List<Property> result = service.getMyProperties();
        assertEquals(List.of(second), result);
        assertEquals("", out.toString(UTF_8));
        assertEquals(List.of(first, second), dl.getAllProperties());
    }

    @Test
    public void MP010_adminOwn() {
        Datastore.currentUser = admin;
        assertSame(admin, Datastore.currentUser);
        List<Property> result = service.getMyProperties();
        assertEquals(List.of(), result);
        assertEquals("", out.toString(UTF_8));
        assertEquals(List.of(first, second), dl.getAllProperties());
    }

    @Test
    public void MP011_emptyStore() {
        Datastore.properties.clear();
        assertSame(owner, Datastore.currentUser);
        List<Property> result = service.getMyProperties();
        assertEquals(List.of(), result);
        assertEquals("", out.toString(UTF_8));
        assertTrue(dl.getAllProperties().isEmpty());
    }

    @Test
    public void MP012_twoOwned() {
        second.setOwnerId(owner.getId());
        assertSame(owner, Datastore.currentUser);
        List<Property> result = service.getMyProperties();
        assertEquals(List.of(first, second), result);
        assertEquals("", out.toString(UTF_8));
        assertEquals(List.of(first, second), dl.getPropertiesByOwnerId(owner.getId()));
    }
}
