package PropertyMarketPlaceSystem.ManageVisitRequests;

import PropertyMarketPlaceSystem.DataLayer.ManagePropertiesDL;
import PropertyMarketPlaceSystem.DataLayer.ManageVisitRequestsDL;
import PropertyMarketPlaceSystem.DataLayer.Models.Property;
import PropertyMarketPlaceSystem.DataLayer.Models.Property.VisitWindow;
import PropertyMarketPlaceSystem.DataLayer.Models.User;
import PropertyMarketPlaceSystem.DataLayer.Models.VisitRequest;
import PropertyMarketPlaceSystem.DataLayer.Models.VisitRequest.Status;
import PropertyMarketPlaceSystem.Helpers.ConsolePrinter;
import PropertyMarketPlaceSystem.ManageUserAccounts.ManageUserAccounts;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.function.IntConsumer;

public class ManageVisitRequests {
    private static final DateTimeFormatter VISIT_TIME_FORMAT = visitTimeFormat("d/M/uuuu HH:mm");
    private static final List<DateTimeFormatter> VISIT_TIME_INPUT_FORMATS = List.of(
            VISIT_TIME_FORMAT,
            visitTimeFormat("d MMM uuuu HH:mm"),
            visitTimeFormat("uuuu-MM-dd HH:mm"));
    private static final String VISIT_TIME_EXAMPLE = "1/12/2026 16:30";

    private final ManageVisitRequestsDL requestsDL;
    private final ManagePropertiesDL propertiesDL;
    private final ManageUserAccounts userAccounts;
    private final Clock clock;

    public ManageVisitRequests(ManageVisitRequestsDL requestsDL, ManagePropertiesDL propertiesDL,
                               ManageUserAccounts userAccounts, Clock clock) {
        this.requestsDL = requestsDL;
        this.propertiesDL = propertiesDL;
        this.userAccounts = userAccounts;
        this.clock = clock;
    }

    /** Creates a pending request for someone else's property. */
    public VisitRequest requestVisit(int propertyId, LocalDateTime requestedTime) {
        User currentUser = requireCurrentUser();
        if (currentUser == null) return null;

        Property property = findProperty(propertyId);
        if (property == null) return null;
        if (requestedTime == null || !requestedTime.isAfter(LocalDateTime.now(clock))) {
            ConsolePrinter.error("The visit time must be in the future.");
            return null;
        }
        if (currentUser.getId().equals(property.getOwnerId())) {
            ConsolePrinter.error("You cannot request a visit for your own property.");
            return null;
        }
        VisitWindow window = property.getVisitWindow();
        if (window != null && !window.contains(requestedTime)) {
            ConsolePrinter.error("Choose a time within the visit window: " + formatVisitWindow(window) + ".");
            return null;
        }

        VisitRequest request = requestsDL.addRequest(property, currentUser.getId(), requestedTime);
        ConsolePrinter.success("Visit request #" + request.getId() + " submitted. Status: " + request.getStatus());
        return request;
    }

    /** Sets the time range for new visit requests on a property the current user owns. */
    public void setVisitWindow(int propertyId, LocalDateTime start, LocalDateTime end) {
        Property property = findOwnedProperty(propertyId);
        if (property == null) return;

        VisitWindow window;
        try {
            window = new VisitWindow(start, end);
        } catch (IllegalArgumentException ex) {
            ConsolePrinter.error(ex.getMessage());
            return;
        }
        if (!end.isAfter(LocalDateTime.now(clock))) {
            ConsolePrinter.error("The visit window must end in the future.");
            return;
        }
        property.setVisitWindow(window);
        ConsolePrinter.success("Visit window saved for property #" + propertyId + ": " + formatVisitWindow(window) + ".");
    }

    /** Allows a visit to be requested for any future time for a property the current user owns. */
    public void clearVisitWindow(int propertyId) {
        Property property = findOwnedProperty(propertyId);
        if (property == null) return;

        property.setVisitWindow(null);
        ConsolePrinter.success("Visitors can now request any future time for property #" + propertyId + ".");
    }

    /** Shows the requests submitted by the current user. */
    public List<VisitRequest> getMyVisitRequests() {
        User currentUser = requireCurrentUser();
        if (currentUser == null) return List.of();

        List<VisitRequest> allRequests =
                new ArrayList<>(requestsDL.getAllRequests());

        List<VisitRequest> requests = new ArrayList<>();

        for (int i = 0; i < allRequests.size(); i++) {
            VisitRequest request = allRequests.get(i);

            if (currentUser.getId().equals(request.getRequesterId())) {
                requests.add(request);
            }
        }

        requests = Collections.unmodifiableList(requests);
        printRequests(requests, "You have not submitted any visit requests.");
        return requests;
    }

    /** Cancels the requester's pending request or accepted upcoming visit. */
    public void cancelVisitRequest(int requestId) {
        User currentUser = requireCurrentUser();
        if (currentUser == null) return;
        VisitRequest request = findRequest(requestId);
        if (request == null) return;

        if (!currentUser.getId().equals(request.getRequesterId())) {
            ConsolePrinter.error("Only the requester can cancel this visit.");
            return;
        }
        boolean acceptedUpcoming = request.getStatus() == Status.ACCEPTED
                && request.getRequestedTime().isAfter(LocalDateTime.now(clock));
        if (request.getStatus() != Status.PENDING && !acceptedUpcoming) {
            ConsolePrinter.error("You can only cancel a pending request or an accepted upcoming visit.");
            return;
        }

        updateStatus(request, Status.CANCELLED);
    }

    /** Shows requests for properties currently owned by the user. */
    public List<VisitRequest> getReceivedVisitRequests() {
        User currentUser = requireCurrentUser();
        if (currentUser == null) return List.of();

        List<VisitRequest> allRequests =
                new ArrayList<>(requestsDL.getAllRequests());

        List<VisitRequest> requests = new ArrayList<>();

        for (int i = 0; i < allRequests.size(); i++) {
            VisitRequest request = allRequests.get(i);

            if (ownsRequestedProperty(currentUser, request)) {
                requests.add(request);
            }
        }

        requests = Collections.unmodifiableList(requests);
        printRequests(requests, "You have not received any visit requests.");
        return requests;
    }

    /** Accepts a pending request for an upcoming visit. */
    public void acceptVisitRequest(int requestId) {
        VisitRequest request = findPendingRequestForOwner(requestId);
        if (request == null) return;
        if (!request.getRequestedTime().isAfter(LocalDateTime.now(clock))) {
            ConsolePrinter.error("You can only accept a visit scheduled in the future.");
            return;
        }
        updateStatus(request, Status.ACCEPTED);
    }

    /** Declines a pending request for a property the current user owns. */
    public void declineVisitRequest(int requestId) {
        VisitRequest request = findPendingRequestForOwner(requestId);
        if (request != null) updateStatus(request, Status.DECLINED);
    }

    /** Runs the visit scheduling menu. */
    public void run(Scanner scanner) {
        if (requireCurrentUser() == null) return;

        while (true) {
            ConsolePrinter.title("SCHEDULE A VISIT");
            ConsolePrinter.print("1. Request a visit");
            ConsolePrinter.print("2. View my visit requests");
            ConsolePrinter.print("3. Cancel my visit");
            ConsolePrinter.print("4. View received visit requests");
            ConsolePrinter.print("5. Set or change a visit window");
            ConsolePrinter.print("6. Remove a visit window");
            ConsolePrinter.print("0. Back");
            String input = ConsolePrinter.prompt(scanner, "\nEnter your choice: ").trim();
            switch (input) {
                case "1" -> requestVisitPrompt(scanner);
                case "2" -> getMyVisitRequests();
                case "3" -> requestIdPrompt(scanner, this::cancelVisitRequest);
                case "4" -> viewReceivedVisitRequests(scanner);
                case "5" -> setVisitWindowPrompt(scanner);
                case "6" -> clearVisitWindowPrompt(scanner);
                case "0" -> {
                    ConsolePrinter.info("Returning to main menu...");
                    return;
                }
                default -> ConsolePrinter.error("Invalid choice. Please try again.");
            }
        }
    }

    private void viewReceivedVisitRequests(Scanner scanner) {
        ConsolePrinter.title("RECEIVED VISIT REQUESTS");
        while (!getReceivedVisitRequests().isEmpty()) {
            ConsolePrinter.print("1. Accept a visit request");
            ConsolePrinter.print("2. Decline a visit request");
            ConsolePrinter.print("0. Back");

            switch (ConsolePrinter.prompt(scanner, "\nEnter your choice: ").trim()) {
                case "1" -> requestIdPrompt(scanner, this::acceptVisitRequest);
                case "2" -> requestIdPrompt(scanner, this::declineVisitRequest);
                case "0" -> {
                    return;
                }
                default -> ConsolePrinter.error("Invalid choice. Please try again.");
            }
        }
    }

    /** Prompts for a visit request from the scheduling or property search menu. */
    public void requestVisitPrompt(Scanner scanner) {
        if (requireCurrentUser() == null) return;

        Integer propertyId = readPropertyId(scanner);
        showVisitWindow(propertyId);
        String requestedTimeInput = ConsolePrinter.prompt(scanner,
                "Enter the visit date and time (day/month/year, 24-hour time, e.g. " + VISIT_TIME_EXAMPLE + "): ");
        if (propertyId == null) {
            printInvalidPropertyId();
            return;
        }

        LocalDateTime requestedTime;
        try {
            requestedTime = parseVisitTime(requestedTimeInput.trim());
        } catch (DateTimeParseException ex) {
            printInvalidVisitTime();
            return;
        }
        requestVisit(propertyId, requestedTime);
    }

    private void setVisitWindowPrompt(Scanner scanner) {
        Integer propertyId = readPropertyId(scanner);
        showVisitWindow(propertyId);
        String startInput = ConsolePrinter.prompt(scanner, "Available from (day/month/year, 24-hour time, e.g. "
                + VISIT_TIME_EXAMPLE + "): ");
        String endInput = ConsolePrinter.prompt(scanner, "Available until (e.g. 1/12/2026 18:30): ");
        if (propertyId == null) {
            printInvalidPropertyId();
            return;
        }

        LocalDateTime start;
        LocalDateTime end;
        try {
            start = parseVisitTime(startInput.trim());
            end = parseVisitTime(endInput.trim());
        } catch (DateTimeParseException ex) {
            printInvalidVisitTime();
            return;
        }
        setVisitWindow(propertyId, start, end);
    }

    private void clearVisitWindowPrompt(Scanner scanner) {
        Integer propertyId = readPropertyId(scanner);
        if (propertyId == null) {
            printInvalidPropertyId();
            return;
        }
        clearVisitWindow(propertyId);
    }

    private void requestIdPrompt(Scanner scanner, IntConsumer action) {
        String input = ConsolePrinter.prompt(scanner, "Enter request ID: ");
        Integer requestId = parseId(input);
        if (requestId == null) {
            ConsolePrinter.error("Invalid request ID. Please enter a number.");
            return;
        }
        action.accept(requestId);
    }

    private void showVisitWindow(Integer propertyId) {
        if (propertyId == null) return;

        Property property = propertiesDL.findPropertyById(propertyId);
        if (property == null) return;

        VisitWindow window = property.getVisitWindow();
        if (window != null) ConsolePrinter.info("Visit window: " + formatVisitWindow(window));
    }

    private static String formatVisitWindow(VisitWindow window) {
        return window.start().format(VISIT_TIME_FORMAT) + " to " + window.end().format(VISIT_TIME_FORMAT);
    }

    private static void printInvalidVisitTime() {
        ConsolePrinter.error("Invalid visit time. Enter a date and time like " + VISIT_TIME_EXAMPLE + ".");
    }

    private static Integer readPropertyId(Scanner scanner) {
        return parseId(ConsolePrinter.prompt(scanner, "Enter property ID: "));
    }

    private static Integer parseId(String input) {
        try {
            return Integer.parseInt(input.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static void printInvalidPropertyId() {
        ConsolePrinter.error("Invalid property ID. Please enter a number.");
    }

    private static DateTimeFormatter visitTimeFormat(String pattern) {
        return new DateTimeFormatterBuilder()
                .parseCaseInsensitive()
                .appendPattern(pattern)
                .toFormatter(Locale.ENGLISH)
                .withResolverStyle(ResolverStyle.STRICT);
    }

    private static LocalDateTime parseVisitTime(String input) {
        for (DateTimeFormatter format : VISIT_TIME_INPUT_FORMATS) {
            try {
                return LocalDateTime.parse(input, format);
            } catch (DateTimeParseException ignored) {
                // Try the next supported input format.
            }
        }
        throw new DateTimeParseException("Invalid visit date and time", input, 0);
    }

    private User requireCurrentUser() {
        User currentUser = userAccounts.getCurrentUser();
        if (currentUser == null) ConsolePrinter.error("Please log in to schedule a visit.");
        return currentUser;
    }

    private Property findProperty(int propertyId) {
        Property property = propertiesDL.findPropertyById(propertyId);
        if (property == null) ConsolePrinter.error("Property #" + propertyId + " not found.");
        return property;
    }

    private Property findOwnedProperty(int propertyId) {
        User currentUser = requireCurrentUser();
        if (currentUser == null) return null;

        Property property = findProperty(propertyId);
        if (property == null) return null;

        if (!currentUser.getId().equals(property.getOwnerId())) {
            ConsolePrinter.error("Only the property owner can change the visit window.");
            return null;
        }
        return property;
    }

    private VisitRequest findRequest(int requestId) {
        VisitRequest request = requestsDL.findRequestById(requestId);
        if (request == null) ConsolePrinter.error("Visit request #" + requestId + " not found.");
        return request;
    }

    private boolean ownsRequestedProperty(User user, VisitRequest request) {
        Property property = propertiesDL.findPropertyById(request.getPropertyId());
        return property != null && request.isForProperty(property) && user.getId().equals(property.getOwnerId());
    }

    private VisitRequest findPendingRequestForOwner(int requestId) {
        User currentUser = requireCurrentUser();
        if (currentUser == null) return null;
        VisitRequest request = findRequest(requestId);
        if (request == null) return null;

        if (!ownsRequestedProperty(currentUser, request)) {
            ConsolePrinter.error("Only the property owner can respond to this visit request.");
            return null;
        }
        if (request.getStatus() != Status.PENDING) {
            ConsolePrinter.error("Only pending visit requests can be accepted or declined.");
            return null;
        }
        return request;
    }

    private void updateStatus(VisitRequest request, Status status) {
        if (requestsDL.updateStatus(request, status)) {
            ConsolePrinter.success("Visit request #" + request.getId() + " is now " + status + ".");
        } else {
            ConsolePrinter.error("The visit request has changed. Please check its current status.");
        }
    }

    private void printRequests(List<VisitRequest> requests, String emptyMessage) {
        if (requests.isEmpty()) {
            ConsolePrinter.info(emptyMessage);
            return;
        }
        for (VisitRequest request : requests) {
            ConsolePrinter.print(String.format("#%d | Property #%d: %s | %s | %s",
                    request.getId(), request.getPropertyId(), request.getPropertyAddress(),
                    request.getRequestedTime().format(VISIT_TIME_FORMAT), request.getStatus()));
        }
    }
}
