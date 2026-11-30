package tests.ManageViewingRequests;

import PropertyMarketPlaceSystem.DataLayer.Datastore;
import PropertyMarketPlaceSystem.DataLayer.ManagePropertiesDL;
import PropertyMarketPlaceSystem.DataLayer.ManageUserAccountsDL;
import PropertyMarketPlaceSystem.DataLayer.ManageViewingRequestsDL;
import PropertyMarketPlaceSystem.DataLayer.SearchForPropertiesDL;
import PropertyMarketPlaceSystem.DataLayer.Models.Property;
import PropertyMarketPlaceSystem.DataLayer.Models.Property.ViewingWindow;
import PropertyMarketPlaceSystem.DataLayer.Models.User;
import PropertyMarketPlaceSystem.DataLayer.Models.ViewingRequest;
import PropertyMarketPlaceSystem.DataLayer.Models.ViewingRequest.Status;
import PropertyMarketPlaceSystem.ManageUserAccounts.ManageUserAccounts;
import PropertyMarketPlaceSystem.ManageViewingRequests.ManageViewingRequests;
import PropertyMarketPlaceSystem.SearchForProperties.SearchForProperties;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

class TestViewingRequests {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2027-01-01T10:00:00Z"), ZoneOffset.UTC);
    private static final LocalDateTime VIEWING_TIME = LocalDateTime.now(CLOCK).plusHours(2);

    private final User owner = new User("Owner", "owner@example.com", "hash", "38820989", false);
    private final User requester = new User("Requester", "requester@example.com", "hash", "38820988", false);
    private final User otherUser = new User("Other", "other@example.com", "hash", "38820987", true);
    private final ManagePropertiesDL propertiesDL = new ManagePropertiesDL();
    private final ManageUserAccounts userAccounts = new ManageUserAccounts(new ManageUserAccountsDL());
    private final ManageViewingRequestsDL requestsDL = new ManageViewingRequestsDL();
    private final ManageViewingRequests viewingRequests = new ManageViewingRequests(requestsDL, propertiesDL, userAccounts, CLOCK);

    private List<Property> originalProperties;
    private User originalUser;

    @BeforeEach
    void setUp() {
        originalProperties = Datastore.properties;
        originalUser = Datastore.currentUser;
        Datastore.properties = new ArrayList<>(List.of(property(1, owner), property(2, otherUser)));
        Datastore.currentUser = requester;
    }

    @AfterEach
    void restoreDatastore() {
        Datastore.properties = originalProperties;
        Datastore.currentUser = originalUser;
    }

    @Test
    void requestViewing_createsPendingRequestsWithDistinctIds() {
        ViewingRequest saleRequest = viewingRequests.requestViewing(1, VIEWING_TIME);
        ViewingRequest rentalRequest = viewingRequests.requestViewing(2, VIEWING_TIME);

        assertNotNull(saleRequest);
        assertNotNull(rentalRequest);
        assertNotEquals(saleRequest.getId(), rentalRequest.getId());
        assertEquals(1, saleRequest.getPropertyId());
        assertEquals("Listing 1", saleRequest.getPropertyAddress());
        assertEquals(requester.getId(), saleRequest.getRequesterId());
        assertEquals(VIEWING_TIME, saleRequest.getRequestedTime());
        assertEquals(Status.PENDING, saleRequest.getStatus());
    }

    @Test
    void requestViewing_rejectsMissingPropertyOwnListingAndNonFutureTimes() {
        assertNull(viewingRequests.requestViewing(99, VIEWING_TIME));
        assertNull(viewingRequests.requestViewing(1, null));
        assertNull(viewingRequests.requestViewing(1, LocalDateTime.now(CLOCK)));
        assertNull(viewingRequests.requestViewing(1, LocalDateTime.now(CLOCK).minusMinutes(1)));

        Datastore.currentUser = owner;
        assertNull(viewingRequests.requestViewing(1, VIEWING_TIME));
        assertTrue(requestsDL.getAllRequests().isEmpty());
    }

    @Test
    void viewingWindowAppliesToOnePropertyAndIncludesBothEndpoints() {
        LocalDateTime start = VIEWING_TIME;
        LocalDateTime end = start.plusHours(2);
        Datastore.currentUser = owner;
        viewingRequests.setViewingWindow(1, start, end);

        Datastore.currentUser = requester;
        assertNull(viewingRequests.requestViewing(1, start.minusMinutes(1)));
        assertNull(viewingRequests.requestViewing(1, end.plusMinutes(1)));
        assertNotNull(viewingRequests.requestViewing(1, start));
        assertNotNull(viewingRequests.requestViewing(1, end));
        assertNotNull(viewingRequests.requestViewing(2, end.plusMinutes(1)));

        Datastore.currentUser = owner;
        viewingRequests.clearViewingWindow(1);
        Datastore.currentUser = requester;
        assertNotNull(viewingRequests.requestViewing(1, end.plusMinutes(1)));
    }

    @Test
    void onlyTheOwnerCanSetOrClearAValidViewingWindow() {
        Property listing = propertiesDL.findPropertyById(1);
        LocalDateTime start = VIEWING_TIME;
        LocalDateTime end = start.plusHours(2);
        viewingRequests.setViewingWindow(1, start, end);
        assertNull(listing.getViewingWindow());

        Datastore.currentUser = owner;
        viewingRequests.setViewingWindow(1, start, end);
        viewingRequests.setViewingWindow(1, end, start);
        viewingRequests.setViewingWindow(1, start, start);
        viewingRequests.setViewingWindow(1, start, null);
        LocalDateTime now = LocalDateTime.now(CLOCK);
        viewingRequests.setViewingWindow(1, now.minusHours(1), now);
        assertEquals(new ViewingWindow(start, end), listing.getViewingWindow());

        Datastore.currentUser = requester;
        viewingRequests.clearViewingWindow(1);
        Datastore.currentUser = null;
        viewingRequests.clearViewingWindow(1);
        assertEquals(new ViewingWindow(start, end), listing.getViewingWindow());
    }

    @Test
    void settingAViewingWindowDoesNotPreventAcceptingAnExistingProposal() {
        ViewingRequest proposal = viewingRequests.requestViewing(1, VIEWING_TIME);
        Datastore.currentUser = owner;
        viewingRequests.setViewingWindow(1, VIEWING_TIME.plusHours(1), VIEWING_TIME.plusHours(2));
        viewingRequests.acceptViewingRequest(proposal.getId());
        assertEquals(Status.ACCEPTED, statusOf(proposal));
    }

    @Test
    void signedOutUsersCannotCreateViewOrChangeRequests() {
        ViewingRequest request = viewingRequests.requestViewing(1, VIEWING_TIME);
        Datastore.currentUser = null;

        assertNull(viewingRequests.requestViewing(1, VIEWING_TIME));
        assertTrue(viewingRequests.getMyViewingRequests().isEmpty());
        assertTrue(viewingRequests.getReceivedViewingRequests().isEmpty());
        viewingRequests.acceptViewingRequest(request.getId());
        viewingRequests.declineViewingRequest(request.getId());
        viewingRequests.cancelViewingRequest(request.getId());
        assertEquals(Status.PENDING, statusOf(request));
    }

    @Test
    void listsFilterByRequesterAndPropertyOwner() {
        ViewingRequest first = viewingRequests.requestViewing(1, VIEWING_TIME);
        ViewingRequest second = viewingRequests.requestViewing(2, VIEWING_TIME);
        Datastore.currentUser = otherUser;
        ViewingRequest third = viewingRequests.requestViewing(1, VIEWING_TIME);

        assertEquals(List.of(third), viewingRequests.getMyViewingRequests());
        assertEquals(List.of(second), viewingRequests.getReceivedViewingRequests());
        Datastore.currentUser = owner;
        assertEquals(List.of(first, third), viewingRequests.getReceivedViewingRequests());
        Datastore.currentUser = requester;
        assertEquals(List.of(first, second), viewingRequests.getMyViewingRequests());
    }

    @Test
    void accept_requiresPropertyOwnerAndPendingUpcomingRequest() {
        ViewingRequest request = viewingRequests.requestViewing(1, VIEWING_TIME);
        Datastore.currentUser = otherUser;
        viewingRequests.acceptViewingRequest(request.getId());
        assertEquals(Status.PENDING, statusOf(request));

        Datastore.currentUser = owner;
        viewingRequests.acceptViewingRequest(request.getId());
        assertEquals(Status.ACCEPTED, statusOf(request));
        viewingRequests.declineViewingRequest(request.getId());
        assertEquals(Status.ACCEPTED, statusOf(request));
    }

    @Test
    void decline_requiresPropertyOwnerAndPendingStatus() {
        ViewingRequest request = viewingRequests.requestViewing(1, VIEWING_TIME);
        viewingRequests.declineViewingRequest(request.getId());
        assertEquals(Status.PENDING, statusOf(request));

        Datastore.currentUser = owner;
        viewingRequests.declineViewingRequest(request.getId());
        viewingRequests.acceptViewingRequest(request.getId());
        assertEquals(Status.DECLINED, statusOf(request));

        Datastore.currentUser = requester;
        viewingRequests.cancelViewingRequest(request.getId());
        assertEquals(Status.DECLINED, statusOf(request));
    }

    @Test
    void cancel_allowsOnlyOriginalRequesterForPendingAndAcceptedUpcomingRequests() {
        ViewingRequest pending = viewingRequests.requestViewing(1, VIEWING_TIME);
        ViewingRequest accepted = viewingRequests.requestViewing(1, VIEWING_TIME);
        Datastore.currentUser = owner;
        viewingRequests.acceptViewingRequest(accepted.getId());
        viewingRequests.cancelViewingRequest(pending.getId());
        viewingRequests.cancelViewingRequest(accepted.getId());
        assertEquals(Status.PENDING, statusOf(pending));
        assertEquals(Status.ACCEPTED, statusOf(accepted));

        Datastore.currentUser = requester;
        viewingRequests.cancelViewingRequest(pending.getId());
        viewingRequests.cancelViewingRequest(accepted.getId());
        assertEquals(Status.CANCELLED, statusOf(pending));
        assertEquals(Status.CANCELLED, statusOf(accepted));

        Datastore.currentUser = owner;
        viewingRequests.acceptViewingRequest(pending.getId());
        viewingRequests.declineViewingRequest(pending.getId());
        assertEquals(Status.CANCELLED, statusOf(pending));
    }

    @Test
    void elapsedViewing_cannotBeAcceptedOrCancelledAfterAcceptance() {
        ViewingRequest pendingToDecline = viewingRequests.requestViewing(1, VIEWING_TIME);
        ViewingRequest pendingToCancel = viewingRequests.requestViewing(1, VIEWING_TIME);
        ViewingRequest accepted = viewingRequests.requestViewing(1, VIEWING_TIME);
        Datastore.currentUser = owner;
        viewingRequests.acceptViewingRequest(accepted.getId());

        Clock later = Clock.offset(CLOCK, Duration.ofHours(2));
        ManageViewingRequests laterViewingRequests = new ManageViewingRequests(requestsDL, propertiesDL, userAccounts, later);
        laterViewingRequests.acceptViewingRequest(pendingToDecline.getId());
        assertEquals(Status.PENDING, statusOf(pendingToDecline));
        laterViewingRequests.declineViewingRequest(pendingToDecline.getId());
        assertEquals(Status.DECLINED, statusOf(pendingToDecline));

        Datastore.currentUser = requester;
        laterViewingRequests.cancelViewingRequest(accepted.getId());
        laterViewingRequests.cancelViewingRequest(pendingToCancel.getId());
        assertEquals(Status.ACCEPTED, statusOf(accepted));
        assertEquals(Status.CANCELLED, statusOf(pendingToCancel));
    }

    @Test
    void deletingAListingDoesNotAttachItsRequestsToAReusedPropertyId() {
        ViewingRequest request = viewingRequests.requestViewing(1, VIEWING_TIME);
        propertiesDL.deleteProperty(1);
        propertiesDL.addProperty(property(1, otherUser));

        Datastore.currentUser = otherUser;
        assertTrue(viewingRequests.getReceivedViewingRequests().isEmpty());
        viewingRequests.acceptViewingRequest(request.getId());
        assertEquals(Status.PENDING, statusOf(request));

        Datastore.currentUser = requester;
        assertEquals(List.of(request), viewingRequests.getMyViewingRequests());
        viewingRequests.cancelViewingRequest(request.getId());
        assertEquals(Status.CANCELLED, statusOf(request));
    }

    @Test
    void menuReadsBothFieldsBeforeRejectingInputAndDisplaysSubmittedRequest() {
        String input = """
                1
                bad-id
                1/1/2027 12:00
                1
                1
                30/2/2027 14:30
                1
                1
                1/12/2027 16:30
                1
                1
                1 jan 2027 14:30
                1
                2
                2027-01-02 09:15
                2
                0
                """;
        String printed = runMenu(input);
        assertTrue(printed.contains("Invalid property ID"));
        assertTrue(printed.contains("Enter the visit date and time (day/month/year, 24-hour time, e.g. 1/12/2026 16:30)"));
        assertTrue(printed.contains("Invalid visit time. Enter a date and time like 1/12/2026 16:30."));
        assertTrue(printed.contains("#1 | Property #1: Listing 1 | 1/12/2027 16:30 | PENDING"));
        assertTrue(printed.contains("#2 | Property #1: Listing 1 | 1/1/2027 14:30 | PENDING"));
        assertTrue(printed.contains("#3 | Property #2: Listing 2 | 2/1/2027 09:15 | PENDING"));
        assertEquals(LocalDateTime.of(2027, 12, 1, 16, 30), requestsDL.getAllRequests().getFirst().getRequestedTime());
        assertFalse(printed.contains("Invalid choice"));
        assertEquals(3, requestsDL.getAllRequests().size());
    }

    @Test
    void menuSetsShowsAndRemovesAViewingWindow() {
        Datastore.currentUser = owner;
        String ownerMenu = runMenu("5\n1\n01/01/2027 14:30\n1/1/2027 16:30\n0\n");
        assertTrue(ownerMenu.contains("Available from (day/month/year, 24-hour time, e.g. 1/12/2026 16:30)"));
        assertTrue(ownerMenu.contains("Available until (e.g. 1/12/2026 18:30)"));
        assertTrue(ownerMenu.contains("Visit window saved for property #1"));

        Datastore.currentUser = requester;
        String requesterMenu = runMenu("1\n1\n1/1/2027 14:00\n1\n1\n1/1/2027 15:00\n0\n");
        int windowPosition = requesterMenu.indexOf("Visit window: 1/1/2027 14:30 to 1/1/2027 16:30");
        assertTrue(windowPosition >= 0 && windowPosition < requesterMenu.indexOf("Enter the visit date and time"));
        assertTrue(requesterMenu.contains("Choose a time within the visit window"));
        assertEquals(1, requestsDL.getAllRequests().size());

        Datastore.currentUser = owner;
        runMenu("6\n1\n0\n");
        assertNull(propertiesDL.findPropertyById(1).getViewingWindow());
    }

    @Test
    void ownerCanRespondAfterOpeningReceivedVisitRequests() {
        ViewingRequest first = viewingRequests.requestViewing(1, VIEWING_TIME);
        ViewingRequest second = viewingRequests.requestViewing(1, VIEWING_TIME.plusHours(1));
        ViewingRequest otherListingRequest = viewingRequests.requestViewing(2, VIEWING_TIME);
        Datastore.currentUser = owner;

        String scheduleMenu = runMenu("0\n");
        assertTrue(scheduleMenu.contains("4. View received visit requests"));
        assertFalse(scheduleMenu.contains("Accept a visit request"));
        assertFalse(scheduleMenu.contains("Decline a visit request"));

        String received = runMenu("4\n1\n" + first.getId() + "\n2\n" + second.getId() + "\n0\n0\n");
        int firstRequestPosition = received.indexOf("#" + first.getId() + " | Property #1: Listing 1");
        assertTrue(firstRequestPosition >= 0 && firstRequestPosition < received.indexOf("1. Accept a visit request"));
        assertFalse(received.contains("#" + otherListingRequest.getId() + " | Property #2: Listing 2"));
        assertEquals(Status.ACCEPTED, statusOf(first));
        assertEquals(Status.DECLINED, statusOf(second));
        assertEquals(Status.PENDING, statusOf(otherListingRequest));
    }

    @Test
    void propertySearchUsesTheSameVisitRequestFlow() {
        SearchForProperties search = new SearchForProperties(new SearchForPropertiesDL());
        Consumer<Scanner> searchMenu = scanner -> search.run(scanner, viewingRequests::requestVisitPrompt);

        Datastore.currentUser = null;
        String signedOut = runMenu("9\n0\n", searchMenu);
        assertTrue(signedOut.contains("9. Request a visit"));
        assertTrue(signedOut.contains("Please log in to schedule a visit."));
        assertTrue(requestsDL.getAllRequests().isEmpty());

        Datastore.currentUser = requester;
        String signedIn = runMenu("9\n1\n1/1/2027 16:30\n0\n", searchMenu);
        assertTrue(signedIn.contains("Visit request #1 submitted. Status: PENDING"));
        assertEquals(1, requestsDL.getAllRequests().getFirst().getPropertyId());
        assertTrue(runMenu("2\n0\n").contains("#1 | Property #1: Listing 1 | 1/1/2027 16:30 | PENDING"));
    }

    private String runMenu(String input) {
        return runMenu(input, viewingRequests::run);
    }

    private String runMenu(String input, Consumer<Scanner> openMenu) {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (Scanner scanner = new Scanner(input);
             PrintStream console = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(console);
            openMenu.accept(scanner);
        } finally {
            System.setOut(originalOut);
        }
        return output.toString(StandardCharsets.UTF_8);
    }

    private Status statusOf(ViewingRequest request) {
        return requestsDL.findRequestById(request.getId()).getStatus();
    }

    private Property property(int id, User owner) {
        Property.PropertyType type = id == 1 ? Property.PropertyType.SELL : Property.PropertyType.RENT;
        return new Property(id, owner.getId(), "Listing " + id, 500, 3, 2, 1, type, Property.PropertyCategory.HOUSE);
    }
}
