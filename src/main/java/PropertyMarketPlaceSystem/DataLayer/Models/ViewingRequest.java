package PropertyMarketPlaceSystem.DataLayer.Models;

import java.time.LocalDateTime;

public final class ViewingRequest {
    public enum Status { PENDING, ACCEPTED, DECLINED, CANCELLED }

    private final int id;
    private final Property property;
    private final String requesterId;
    private final LocalDateTime requestedTime;
    private final Status status;

    public ViewingRequest(int id, Property property, String requesterId, LocalDateTime requestedTime) {
        this(id, property, requesterId, requestedTime, Status.PENDING);
    }

    private ViewingRequest(int id, Property property, String requesterId, LocalDateTime requestedTime, Status status) {
        this.id = id;
        this.property = property;
        this.requesterId = requesterId;
        this.requestedTime = requestedTime;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public int getPropertyId() {
        return property.getId();
    }

    public String getPropertyAddress() {
        return property.getAddress();
    }

    public String getRequesterId() {
        return requesterId;
    }

    public LocalDateTime getRequestedTime() {
        return requestedTime;
    }

    public Status getStatus() {
        return status;
    }

    /** Checks the listing itself because a deleted listing's numeric ID can be reused. */
    public boolean isForProperty(Property property) {
        return this.property == property;
    }

    public ViewingRequest withStatus(Status status) {
        return new ViewingRequest(id, property, requesterId, requestedTime, status);
    }
}
