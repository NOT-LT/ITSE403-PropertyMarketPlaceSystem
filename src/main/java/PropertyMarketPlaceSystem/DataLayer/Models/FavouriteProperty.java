package PropertyMarketPlaceSystem.DataLayer.Models;

import java.time.LocalDateTime;

/**
 * Represents a favorite property association.
 * Can be extended to track when a property was favorited, add notes, etc.
 */
public class FavouriteProperty {
    private User user;
    private Property property;
    private LocalDateTime addedDate;
    private String notes;

    public FavouriteProperty(User user, Property property) {
        this.user = user;
        this.property = property;
        this.addedDate = LocalDateTime.now();
        this.notes = "";
    }

    public FavouriteProperty(User user, Property property, String notes) {
        this.user = user;
        this.property = property;
        this.addedDate = LocalDateTime.now();
        this.notes = notes;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Property getProperty() {
        return property;
    }

    public void setProperty(Property property) {
        this.property = property;
    }

    public LocalDateTime getAddedDate() {
        return addedDate;
    }

    public void setAddedDate(LocalDateTime addedDate) {
        this.addedDate = addedDate;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    @Override
    public String toString() {
        return "FavouriteProperty{" +
                "user=" + user.getName() +
                ", property=" + property.getAddress() +
                ", addedDate=" + addedDate +
                '}';
    }
}