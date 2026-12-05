package PropertyMarketPlaceSystem.DataLayer;

import PropertyMarketPlaceSystem.DataLayer.Models.Property;
import PropertyMarketPlaceSystem.DataLayer.Models.VisitRequest;
import PropertyMarketPlaceSystem.DataLayer.Models.VisitRequest.Status;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Stores viewing requests in memory for the current run. */
public class ManageVisitRequestsDL {
    private final Map<Integer, VisitRequest> requests = new LinkedHashMap<>();
    private int nextId = 1;

    public synchronized VisitRequest addRequest(Property property, String requesterId, LocalDateTime requestedTime) {
        VisitRequest request = new VisitRequest(nextId++, property, requesterId, requestedTime);
        requests.put(request.getId(), request);
        return request;
    }

    public synchronized VisitRequest findRequestById(int requestId) {
        return requests.get(requestId);
    }

    public synchronized List<VisitRequest> getAllRequests() {
        return List.copyOf(requests.values());
    }

    /** Replaces the request only if its status has not changed since it was read. */
    public synchronized boolean updateStatus(VisitRequest request, Status status) {
        return requests.replace(request.getId(), request, request.withStatus(status));
    }
}
