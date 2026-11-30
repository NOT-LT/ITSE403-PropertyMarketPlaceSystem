package PropertyMarketPlaceSystem.DataLayer.Models;

import java.time.LocalDateTime;

public class Property {
    private int id;
    private String ownerId; // To link property to its owner (user)
    public enum PropertyType { SELL, RENT }
    public enum PropertyCategory { HOUSE, APARTMENT, VILLA, LAND }
    private PropertyType type;
    private PropertyCategory category;
    private String address;
    private double price;
    private int bedrooms;
    private int bathrooms;
    private int NumberOfFloors;
    private ViewingWindow viewingWindow;

    public record ViewingWindow(LocalDateTime start, LocalDateTime end) {
        public ViewingWindow {
            if (start == null || end == null || !end.isAfter(start)) {
                throw new IllegalArgumentException("Enter a start and an end, with the end after the start.");
            }
        }

        public boolean contains(LocalDateTime time) {
            return !time.isBefore(start) && !time.isAfter(end);
        }
    }

    public Property(int id, String ownerId, String address, double price, int bedrooms, int bathrooms, int NumberOfFloors, PropertyType type, PropertyCategory category) {
        this.id = id;
        this.ownerId = ownerId;
        this.type = type;
        this.category = category;
        this.address = address;
        this.price = price;
        this.bedrooms = bedrooms;
        this.bathrooms = bathrooms;
        this.NumberOfFloors = NumberOfFloors;
    }

    // Getters and setters
    public ViewingWindow getViewingWindow() {
        return viewingWindow;
    }

    public void setViewingWindow(ViewingWindow viewingWindow) {
        this.viewingWindow = viewingWindow;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }

    public PropertyType getType() {
        return type;
    }

    public void setType(PropertyType type) {
        this.type = type;
    }

    public PropertyCategory getCategory() {
        return category;
    }

    public void setCategory(PropertyCategory category) {
        this.category = category;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getBedrooms() {
        return bedrooms;
    }

    public void setBedrooms(int bedrooms) {
        this.bedrooms = bedrooms;
    }

    public int getBathrooms() {
        return bathrooms;
    }

    public void setBathrooms(int bathrooms) {
        this.bathrooms = bathrooms;
    }

    public int getNumberOfFloors() {
        return NumberOfFloors;
    }

    public void setNumberOfFloors(int NumberOfFloors) {
        this.NumberOfFloors = NumberOfFloors;
    }
}
