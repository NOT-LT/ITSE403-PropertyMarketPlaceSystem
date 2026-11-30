package PropertyMarketPlaceSystem.DataLayer;

import PropertyMarketPlaceSystem.DataLayer.Models.Property;
import PropertyMarketPlaceSystem.DataLayer.Models.ViewingRequest;
import PropertyMarketPlaceSystem.DataLayer.Models.ViewingRequest.Status;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Stores viewing requests in memory for the current run. */
public class ManageViewingRequestsDL {
    private final Map<Integer, ViewingRequest> requests = new LinkedHashMap<>();
    private int nextId = 1;

    public synchronized ViewingRequest addRequest(Property property, String requesterId, LocalDateTime requestedTime) {
        ViewingRequest request = new ViewingRequest(nextId++, property, requesterId, requestedTime);
        requests.put(request.getId(), request);
        return request;
    }

    public synchronized ViewingRequest findRequestById(int requestId) {
        return requests.get(requestId);
    }

    public synchronized List<ViewingRequest> getAllRequests() {
        return List.copyOf(requests.values());
    }

    /** Replaces the request only if its status has not changed since it was read. */
    public synchronized boolean updateStatus(ViewingRequest request, Status status) {
        return requests.replace(request.getId(), request, request.withStatus(status));
    }
}
