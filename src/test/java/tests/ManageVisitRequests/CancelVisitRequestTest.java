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

public class CancelVisitRequestTest {
    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-12-04T12:30:00Z"), ZoneOffset.UTC);
    private static final LocalDate VISIT_DAY = LocalDate.of(2026, 12, 7);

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
    private User owner;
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
        owner = new User("U02", "u02@gmail.com", "test-hash", "38820989", false);
        accounts.setCurrentUser(requester);
        property = new Property(101, owner.getId(), "Test Road", 500, 2, 1, 1,
                Property.PropertyType.RENT, Property.PropertyCategory.APARTMENT);
        property.setVisitWindow(new Property.VisitWindow(
                VISIT_DAY.atTime(14, 0), VISIT_DAY.atTime(16, 0)));
        properties.addProperty(property);
    }

    @After
    public void tearDown() {
        System.setOut(previousOut);
        capturedOut.close();
        Datastore.currentUser = previousUser;
        Datastore.properties = previousProperties;
    }

    @Test
    public void MVR007_rejectsLoggedOutUser() {
        VisitRequest request = requests.addRequest(property, requester.getId(), VISIT_DAY.atTime(15, 0));
        accounts.unsetCurrentUser();

        service.cancelVisitRequest(request.getId());

        assertTrue(output.toString(StandardCharsets.UTF_8).contains(
                "Please log in to schedule a visit."));
        assertEquals(1, requests.getAllRequests().size());
        assertEquals(VisitRequest.Status.PENDING, requests.findRequestById(request.getId()).getStatus());
    }

    @Test
    public void MVR008_rejectsMissingRequest() {
        VisitRequest request = requests.addRequest(property, requester.getId(), VISIT_DAY.atTime(15, 0));

        service.cancelVisitRequest(999);

        assertTrue(output.toString(StandardCharsets.UTF_8).contains(
                "Visit request #999 not found."));
        assertEquals(1, requests.getAllRequests().size());
        assertEquals(VisitRequest.Status.PENDING, requests.findRequestById(request.getId()).getStatus());
    }

    @Test
    public void MVR009_rejectsOtherUser() {
        VisitRequest request = requests.addRequest(property, requester.getId(), VISIT_DAY.atTime(15, 0));
        accounts.setCurrentUser(owner);

        service.cancelVisitRequest(request.getId());

        assertTrue(output.toString(StandardCharsets.UTF_8).contains(
                "Only the requester can cancel this visit."));
        assertEquals(1, requests.getAllRequests().size());
        assertEquals(VisitRequest.Status.PENDING, requests.findRequestById(request.getId()).getStatus());
    }

    @Test
    public void MVR010_rejectsAcceptedVisitStartingNow() {
        VisitRequest request = requests.addRequest(property, requester.getId(), LocalDateTime.now(CLOCK));
        assertTrue(requests.updateStatus(request, VisitRequest.Status.ACCEPTED));

        service.cancelVisitRequest(request.getId());

        assertTrue(output.toString(StandardCharsets.UTF_8).contains(
                "You can only cancel a pending request or an accepted upcoming visit."));
        assertEquals(1, requests.getAllRequests().size());
        assertEquals(VisitRequest.Status.ACCEPTED, requests.findRequestById(request.getId()).getStatus());
    }

    @Test
    public void MVR011_cancelsAcceptedFutureVisit() {
        VisitRequest request = requests.addRequest(property, requester.getId(), VISIT_DAY.atTime(15, 0));
        assertTrue(requests.updateStatus(request, VisitRequest.Status.ACCEPTED));

        service.cancelVisitRequest(request.getId());

        assertTrue(output.toString(StandardCharsets.UTF_8).contains(
                "Visit request #1 is now CANCELLED."));
        assertEquals(1, requests.getAllRequests().size());
        assertEquals(VisitRequest.Status.CANCELLED, requests.findRequestById(request.getId()).getStatus());
    }
}
