package PropertyMarketPlaceSystem.DataLayer;

import PropertyMarketPlaceSystem.DataLayer.Models.Property;
import PropertyMarketPlaceSystem.DataLayer.Models.Property.PropertyType;

import java.util.ArrayList;
import java.util.List;

/**
 * Data layer for searching properties.
 * Handles data retrieval operations for property searches.
 */
public class SearchForPropertiesDL {

    /**
     * Returns all properties from the datastore.
     */
    public List<Property> getAllProperties() {
        List<Property> results = new ArrayList<>();
        for (Property property : Datastore.properties) {
            if (property != null) {
                results.add(property);
            }
        }
        return results;
    }

    /**
     * Returns all available properties.
     */
    public List<Property> getAvailableProperties() {
        List<Property> results = new ArrayList<>();
        for (Property property : Datastore.properties) {
            if (property != null) {
                results.add(property);
            }
        }
        return results;
    }

    /**
     * Finds a property by its ID.
     */
    public Property findPropertyById(String id) {
        int parsedId;
        try {
            parsedId = Integer.parseInt(id);
        } catch (NumberFormatException e) {
            return null;
        }

        for (Property property : Datastore.properties) {
            if (property == null) {
                continue;
            }

            if (property.getId() == parsedId) {
                return property;
            }
        }
        return null;
    }

    /**
     * Finds properties by location (partial match, case-insensitive).
     */
    public List<Property> findPropertiesByLocation(String location) {
        List<Property> results = new ArrayList<>();

        if (location == null) {
            return results;
        }

        String lowerLocation = location.toLowerCase();
        for (Property property : Datastore.properties) {
            if (property == null || property.getAddress() == null) {
                continue;
            }

            if (property.getAddress().toLowerCase().contains(lowerLocation)) {
                results.add(property);
            }
        }
        return results;
    }

    /**
     * Finds properties by type.
     */
    public List<Property> findPropertiesByType(PropertyType type) {
        List<Property> results = new ArrayList<>();

        for (Property property : Datastore.properties) {
            if (property == null) {
                continue;
            }

            if (property.getType() == type) {
                results.add(property);
            }
        }

        return results;
    }

    /**
     * Finds properties within a price range.
     */
    public List<Property> findPropertiesByPriceRange(double minPrice, double maxPrice) {
        List<Property> results = new ArrayList<>();

        for (Property property : Datastore.properties) {
            if (property == null) {
                continue;
            }

            if (property.getPrice() >= minPrice && property.getPrice() <= maxPrice) {
                results.add(property);
            }
        }
        return results;
    }

    /**
     * Finds properties by minimum number of bedrooms.
     */
    public List<Property> findPropertiesByMinBedrooms(int minBedrooms) {
        List<Property> results = new ArrayList<>();

        for (Property property : Datastore.properties) {
            if (property == null) {
                continue;
            }

            if (property.getBedrooms() >= minBedrooms) {
                results.add(property);
            }
        }
        return results;
    }

    /**
     * Searches properties by keyword in title or description.
     */
    public List<Property> searchByKeyword(String keyword) {
        List<Property> results = new ArrayList<>();

        if (keyword == null) {
            return results;
        }

        String lowerKeyword = keyword.toLowerCase();
        for (Property property : Datastore.properties) {
            if (property == null) {
                continue;
            }

            String address = property.getAddress();
            String category = property.getCategory() != null ? property.getCategory().name() : null;
            String type = property.getType() != null ? property.getType().name() : null;

            if ((address != null && address.toLowerCase().contains(lowerKeyword)) ||
                    (category != null && category.toLowerCase().contains(lowerKeyword)) ||
                    (type != null && type.toLowerCase().contains(lowerKeyword))) {
                results.add(property);
            }
        }
        return results;
    }
}