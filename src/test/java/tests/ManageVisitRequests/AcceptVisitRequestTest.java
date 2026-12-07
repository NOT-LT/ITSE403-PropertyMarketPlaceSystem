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

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class AcceptVisitRequestTest {
    private static final Clock CLOCK = Clock.fixed(
            Instant.parse("2026-12-07T12:30:00Z"), ZoneOffset.UTC);
    private static final LocalDateTime NOW = LocalDateTime.now(CLOCK);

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
        accounts.setCurrentUser(owner);
        property = new Property(101, owner.getId(), "Test Road", 500, 2, 1, 1,
                Property.PropertyType.RENT, Property.PropertyCategory.APARTMENT);
        properties.addProperty(property);
    }

    @After
    public void tearDown() {
        System.setOut(previousOut);
        capturedOut.close();
        Datastore.currentUser = previousUser;
        Datastore.properties = previousProperties;
    }

    private VisitRequest seedRequest(LocalDateTime time) {
        return requests.addRequest(property, requester.getId(), time);
    }

    private String console() {
        return output.toString(StandardCharsets.UTF_8);
    }

    @Test
    public void MVR014_rejectsMissingRequest() {
        service.acceptVisitRequest(999);
        assertTrue(requests.getAllRequests().isEmpty());
        assertTrue(console().contains("Visit request #999 not found."));
    }

    @Test
    public void MVR015_rejectsVisitStartingNow() {
        VisitRequest request = seedRequest(NOW);
        service.acceptVisitRequest(request.getId());
        assertEquals(VisitRequest.Status.PENDING, requests.findRequestById(request.getId()).getStatus());
        assertTrue(console().contains("You can only accept a visit scheduled in the future."));
    }

    @Test
    public void MVR016_acceptsFuturePendingRequest() {
        VisitRequest request = seedRequest(NOW.plusDays(1));
        service.acceptVisitRequest(request.getId());
        assertEquals(VisitRequest.Status.ACCEPTED, requests.findRequestById(request.getId()).getStatus());
        assertTrue(console().contains("Visit request #1 is now ACCEPTED."));
    }
}
