package PropertyMarketPlaceSystem.DataLayer;

import PropertyMarketPlaceSystem.DataLayer.Models.Property;
import PropertyMarketPlaceSystem.DataLayer.Models.Property.PropertyCategory;

import java.util.ArrayList;
import java.util.List;

public class ManagePropertiesDL {

    /** Adds a new property to the datastore. */
    public void addProperty(Property property) {
        Datastore.properties.add(property);
    }

    /** Removes the property with the given ID from the datastore. Returns true if it was found and deleted. */
    public boolean deleteProperty(int propertyId) {
        return Datastore.properties.removeIf(p -> p.getId() == propertyId);
    }

    /** Returns the property with the given ID, or null if not found. */
    public Property findPropertyById(int id) {
        for (Property p : Datastore.properties) {
            if (p.getId() == id) return p;
        }
        return null;
    }

    /** Returns all properties in the datastore. */
    public List<Property> getAllProperties() {
        return Datastore.properties;
    }

    /** Returns all properties belonging to the specified owner. */
    public List<Property> getPropertiesByOwnerId(String ownerId) {
        List<Property> result = new ArrayList<>();
        for (Property p : Datastore.properties) {
            if (p.getOwnerId().equals(ownerId)) result.add(p);
        }
        return result;
    }

    /** Updates the fields of an existing property. Returns true if the property was found and updated. */
    public boolean updateProperty(int id, String address, double price, int bedrooms, int bathrooms, int floors, PropertyCategory category) {
        Property property = findPropertyById(id);
        if (property == null) return false;

        property.setAddress(address);
        property.setPrice(price);
        property.setBedrooms(bedrooms);
        property.setBathrooms(bathrooms);
        property.setNumberOfFloors(floors);
        if (category != null) property.setCategory(category);
        return true;
    }

    /** Returns the next available property ID (current max ID + 1). */
    public int getNextId() {
        return Datastore.properties.stream().mapToInt(Property::getId).max().orElse(0) + 1;
    }
}
