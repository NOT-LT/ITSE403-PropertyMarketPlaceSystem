package tests.ManageVisitRequests;

import PropertyMarketPlaceSystem.DataLayer.Datastore;
import PropertyMarketPlaceSystem.DataLayer.ManagePropertiesDL;
import PropertyMarketPlaceSystem.DataLayer.ManageUserAccountsDL;
import PropertyMarketPlaceSystem.DataLayer.ManageVisitRequestsDL;
import PropertyMarketPlaceSystem.DataLayer.Models.Property;
import PropertyMarketPlaceSystem.DataLayer.Models.User;
import PropertyMarketPlaceSystem.DataLayer.Models.VisitRequest;
import PropertyMarketPlaceSystem.ManageUserAccounts.ManageUserAccounts;
import PropertyMarketPlaceSystem.ManageVisitRequests.ManageVisitRequests;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class RequestVisitTest {
    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-12-04T12:30:00Z"), ZoneOffset.UTC);
    private static final LocalDate VISIT_DAY = LocalDate.of(2026, 12, 7);
    private static final LocalDateTime INSIDE_WINDOW = VISIT_DAY.atTime(15, 0);

    private final ManageVisitRequestsDL requests = new ManageVisitRequestsDL();
    private final ManagePropertiesDL properties = new ManagePropertiesDL();
    private final ManageUserAccountsDL accounts = new ManageUserAccountsDL();
    private final ManageVisitRequests service = new ManageVisitRequests(
            requests, properties, new ManageUserAccounts(accounts), CLOCK);
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();

    private PrintStream previousOut;
    private PrintStream capturedOut;
    private List<Property> previousProperties;
    private User previousUser;
    private User requester;
    private Property property;

    @Before
    public void setUp() {
        previousOut = System.out;
        previousProperties = Datastore.properties;
        previousUser = Datastore.currentUser;
        capturedOut = new PrintStream(output, true, StandardCharsets.UTF_8);
        System.setOut(capturedOut);
        Datastore.properties = new ArrayList<>();

        // U01 and U02 are workbook labels. The model assigns each user a UUID.
        requester = new User("U01", "u01@gmail.com", "test-hash", "38820989", false);
        User owner = new User("U02", "u02@gmail.com", "test-hash", "38820989", false);
        accounts.setCurrentUser(requester);
        property = new Property(101, owner.getId(), "Test Road", 500, 2, 1, 1,
                Property.PropertyType.RENT, Property.PropertyCategory.APARTMENT);
        property.setVisitWindow(new Property.VisitWindow(
                VISIT_DAY.atTime(14, 0), VISIT_DAY.atTime(16, 0)));
        properties.addProperty(property);
    }

    @After
    public void clear() {
        System.setOut(previousOut);
        capturedOut.close();
        Datastore.currentUser = previousUser;
        Datastore.properties = previousProperties;
    }

    @Test
    public void MVR001_rejectsLoggedOutUser() {
        accounts.unsetCurrentUser();
        VisitRequest result = service.requestVisit(101, INSIDE_WINDOW);

        assertNull(result);
        assertTrue(requests.getAllRequests().isEmpty());
        assertTrue(output.toString(StandardCharsets.UTF_8).contains(
                "Please log in to schedule a visit."));
    }

    @Test
    public void MVR002_rejectsMissingProperty() {
        VisitRequest result = service.requestVisit(999, VISIT_DAY.atTime(11, 30));

        assertNull(result);
        assertTrue(requests.getAllRequests().isEmpty());
        assertTrue(output.toString(StandardCharsets.UTF_8).contains(
                "Property #999 not found."));
    }

    @Test
    public void MVR003_rejectsTimeEqualToNow() {
        VisitRequest result = service.requestVisit(101, LocalDateTime.now(CLOCK));

        assertNull(result);
        assertTrue(requests.getAllRequests().isEmpty());
        assertTrue(output.toString(StandardCharsets.UTF_8).contains(
                "The visit time must be in the future."));
    }

    @Test
    public void MVR004_rejectsOwnersOwnProperty() {
        property.setOwnerId(requester.getId());
        VisitRequest result = service.requestVisit(101, INSIDE_WINDOW);

        assertNull(result);
        assertTrue(requests.getAllRequests().isEmpty());
        assertTrue(output.toString(StandardCharsets.UTF_8).contains(
                "You cannot request a visit for your own property."));
    }

    @Test
    public void MVR005_rejectsTimeOutsideVisitWindow() {
        VisitRequest result = service.requestVisit(101, VISIT_DAY.atTime(16, 30));

        assertNull(result);
        assertTrue(requests.getAllRequests().isEmpty());
        assertTrue(output.toString(StandardCharsets.UTF_8).contains(
                "Choose a time within the visit window: 7/12/2026 14:00 to 7/12/2026 16:00."));
    }

    @Test
    public void MVR006_storesPendingRequestInsideVisitWindow() {
        VisitRequest result = service.requestVisit(101, INSIDE_WINDOW);

        assertNotNull(result);
        assertEquals(VisitRequest.Status.PENDING, result.getStatus());
        List<VisitRequest> saved = requests.getAllRequests();
        assertEquals(1, saved.size());
        VisitRequest stored = saved.getFirst();
        assertEquals(result.getId(), stored.getId());
        assertEquals(101, stored.getPropertyId());
        assertEquals(requester.getId(), stored.getRequesterId());
        assertEquals(INSIDE_WINDOW, stored.getRequestedTime());
        assertEquals(VisitRequest.Status.PENDING, stored.getStatus());
        assertTrue(output.toString(StandardCharsets.UTF_8).contains(
                "Visit request #" + result.getId() + " submitted. Status: PENDING"));
    }
}
