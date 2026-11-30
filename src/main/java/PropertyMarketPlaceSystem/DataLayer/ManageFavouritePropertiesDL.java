package PropertyMarketPlaceSystem.DataLayer;

import PropertyMarketPlaceSystem.DataLayer.Models.User;
import PropertyMarketPlaceSystem.DataLayer.Models.Property;

import java.util.ArrayList;
import java.util.List;

/**
 * Data layer for managing favorite properties.
 * Handles database operations for user favorites.
 */
public class ManageFavouritePropertiesDL {

    /**
     * Adds a property to a user's favorites.
     */
    public void addFavorite(User user, Property property) {
        if (user == null || property == null) return;

        if (!Datastore.favorites.containsKey(user)) {
            Datastore.favorites.put(user, new ArrayList<>());
        }

        Datastore.favorites.get(user).add(property);
    }

    /**
     * Removes a property from a user's favorites.
     */
    public void removeFavorite(User user, Property property) {
        if (user == null || property == null) return;

        if (Datastore.favorites.containsKey(user)) {
            Datastore.favorites.get(user).remove(property);
        }
    }

    /**
     * Checks if a property is already in a user's favorites.
     */
    public boolean isFavorite(User user, Property property) {
        if (user == null || property == null) return false;

        return Datastore.favorites.containsKey(user) &&
                Datastore.favorites.get(user).contains(property);
    }

    /**
     * Returns all favorite properties of a user.
     */
    public List<Property> getFavorites(User user) {
        if (user == null) return new ArrayList<>();

        return Datastore.favorites.getOrDefault(user, new ArrayList<>());
    }

    /**
     * Returns a property by its ID from the datastore.
     */
    public Property findPropertyById(String propertyId) {
        if (propertyId == null) return null;

        int parsedPropertyId;
        try {
            parsedPropertyId = Integer.parseInt(propertyId.trim());
        } catch (NumberFormatException ex) {
            return null;
        }

        for (Property property : Datastore.properties) {
            if (property.getId() == parsedPropertyId) {
                return property;
            }
        }
        return null;
    }

    /**
     * Returns all properties from the datastore.
     */
    public List<Property> getAllProperties() {
        return Datastore.properties;
    }
}