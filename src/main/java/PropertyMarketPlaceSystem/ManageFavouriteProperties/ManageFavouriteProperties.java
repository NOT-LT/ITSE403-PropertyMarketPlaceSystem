package PropertyMarketPlaceSystem.ManageFavouriteProperties;

import PropertyMarketPlaceSystem.DataLayer.ManageFavouritePropertiesDL;
import PropertyMarketPlaceSystem.DataLayer.Models.Property;
import PropertyMarketPlaceSystem.DataLayer.Models.User;
import PropertyMarketPlaceSystem.Helpers.ConsolePrinter;

import java.util.*;

/**
 * Manages and compares favorite properties.
 * Handles user interaction, validation, and favorite-related operations.
 */
public class ManageFavouriteProperties {

    private final ManageFavouritePropertiesDL favoritesDataLayer;

    public ManageFavouriteProperties(ManageFavouritePropertiesDL manageFavouritePropertiesDL) {
        favoritesDataLayer = manageFavouritePropertiesDL;
    }

    /**
     * Returns all favorite properties for a user.
     */
    public List<Property> viewFavorites(User user) {
        if (user == null) {
            return new ArrayList<>();
        }
        return favoritesDataLayer.getFavorites(user);
    }

    /**
     * Adds a property to user's favorites.
     * Returns true if added successfully, false if already in favorites.
     */
    public boolean addFavorite(User user, String propertyId) {
        if (user == null) return false;

        Property property = findPropertyById(propertyId);
        if (property == null) {
            ConsolePrinter.error("Property not found.");
            return false;
        }

        // Check if already in favorites
        if (favoritesDataLayer.isFavorite(user, property)) {
            ConsolePrinter.error("Property is already in favorites.");
            return false;
        }

        favoritesDataLayer.addFavorite(user, property);
        ConsolePrinter.success("Property added to favorites.");
        return true;
    }

    /**
     * Removes a property from user's favorites.
     * Returns true if removed successfully, false if not in favorites.
     */
    public boolean removeFavorite(User user, String propertyId) {
        if (user == null) return false;

        Property property = findPropertyById(propertyId);
        if (property == null) {
            ConsolePrinter.error("Property not found.");
            return false;
        }

        // Check if property is in favorites
        if (!favoritesDataLayer.isFavorite(user, property)) {
            ConsolePrinter.error("Property not in favorites.");
            return false;
        }

        favoritesDataLayer.removeFavorite(user, property);
        ConsolePrinter.success("Property removed from favorites.");
        return true;
    }

    /**
     * Checks if a property is in user's favorites.
     */
    public boolean isFavorite(User user, Property property) {
        return favoritesDataLayer.isFavorite(user, property);
    }

    /**
     * Compares favorite properties by their attributes.
     * Returns a map of attribute names to property-value mappings.
     */
    public Map<String, Map<Property, Object>> compareFavorites(List<Property> favorites) {
        if (favorites == null || favorites.isEmpty()) {
            return new HashMap<>();
        }

        Map<String, Map<Property, Object>> comparison = new LinkedHashMap<>();

        // Compare each attribute across all favorite properties
        Map<Property, Object> priceComparison = new LinkedHashMap<>();
        Map<Property, Object> sizeComparison = new LinkedHashMap<>();
        Map<Property, Object> bedroomsComparison = new LinkedHashMap<>();
        Map<Property, Object> bathroomsComparison = new LinkedHashMap<>();
        Map<Property, Object> locationComparison = new LinkedHashMap<>();
        Map<Property, Object> typeComparison = new LinkedHashMap<>();
        Map<Property, Object> statusComparison = new LinkedHashMap<>();

        for (Property property : favorites) {
            priceComparison.put(property, property.getPrice());
            sizeComparison.put(property, property.getAddress());
            bedroomsComparison.put(property, property.getBedrooms());
            bathroomsComparison.put(property, property.getBathrooms());
            locationComparison.put(property, property.getCategory());
            typeComparison.put(property, property.getType());
            statusComparison.put(property, property.getNumberOfFloors());
        }

        comparison.put("Price", priceComparison);
        comparison.put("Size", sizeComparison);
        comparison.put("Bedrooms", bedroomsComparison);
        comparison.put("Bathrooms", bathroomsComparison);
        comparison.put("Location", locationComparison);
        comparison.put("Type", typeComparison);
        comparison.put("Status", statusComparison);

        return comparison;
    }

    /**
     * Finds a property by its ID.
     */
    public Property findPropertyById(String propertyId) {
        if (propertyId == null || propertyId.trim().isEmpty()) {
            return null;
        }
        return favoritesDataLayer.findPropertyById(propertyId);
    }

    /**
     * Returns all available properties.
     */
    public List<Property> getAllProperties() {
        return favoritesDataLayer.getAllProperties();
    }

    /**
     * Gets the count of favorite properties for a user.
     */
    public int getFavoriteCount(User user) {
        if (user == null) {
            return 0;
        }
        return favoritesDataLayer.getFavorites(user).size();
    }

    /**
     * Runs the favorites management menu.
     */
    public void run(Scanner scanner, User currentUser) {
        int choice;

        do {
            ConsolePrinter.title("MANAGE FAVORITE PROPERTIES");

            ConsolePrinter.print("1. View Favorites");
            ConsolePrinter.print("2. Add Favorite");
            ConsolePrinter.print("3. Remove Favorite");
            ConsolePrinter.print("4. Compare Favorites");
            ConsolePrinter.print("0. Back");

            try {
                choice = Integer.parseInt(ConsolePrinter.prompt(scanner, "\nEnter your choice: ").trim());
            } catch (NumberFormatException e) {
                ConsolePrinter.error("Invalid choice. Please enter a number.");
                choice = -1;
                continue;
            }

            switch (choice) {
                case 1 -> displayFavorites(currentUser);
                case 2 -> addFavoritePrompt(scanner, currentUser);
                case 3 -> removeFavoritePrompt(scanner, currentUser);
                case 4 -> displayComparison(currentUser);
                case 0 -> ConsolePrinter.info("Returning to main menu...");
                default -> ConsolePrinter.error("Invalid choice. Please try again.");
            }

        } while (choice != 0);
    }

    private void displayFavorites(User user) {
        ConsolePrinter.title("VIEW FAVORITES");

        List<Property> favorites = viewFavorites(user);

        if (favorites.isEmpty()) {
            ConsolePrinter.info("No favorite properties found.");
            return;
        }

        printPropertiesTable(favorites);
    }

    private void addFavoritePrompt(Scanner scanner, User user) {
        ConsolePrinter.title("ADD FAVORITE");

        // First, show all available properties
        List<Property> allProperties = getAllProperties();
        if (allProperties.isEmpty()) {
            ConsolePrinter.error("No properties available.");
            return;
        }

        ConsolePrinter.info("Available Properties:");
        printPropertiesTable(allProperties);

        String propertyId = ConsolePrinter.prompt(scanner, "Enter property ID to add: ");
        addFavorite(user, propertyId);
    }

    private void removeFavoritePrompt(Scanner scanner, User user) {
        ConsolePrinter.title("REMOVE FAVORITE");

        List<Property> favorites = viewFavorites(user);
        if (favorites.isEmpty()) {
            ConsolePrinter.info("No favorite properties to remove.");
            return;
        }

        ConsolePrinter.info("Your Favorite Properties:");
        printPropertiesTable(favorites);

        String propertyId = ConsolePrinter.prompt(scanner, "Enter property ID to remove: ");
        removeFavorite(user, propertyId);
    }

    private void displayComparison(User user) {
        ConsolePrinter.title("COMPARE FAVORITES");

        List<Property> favorites = viewFavorites(user);
        if (favorites.size() < 2) {
            ConsolePrinter.error("Need at least 2 favorites to compare.");
            return;
        }

        printPropertiesTable(favorites);

        ConsolePrinter.info("\nComparison by attributes:");
        var comparison = compareFavorites(favorites);

        comparison.forEach((attribute, values) -> {
            System.out.println("\n" + attribute + ":");
            values.forEach((property, value) ->
                    System.out.println(" - " + property.getAddress() + ": " + value));
        });
    }

    private void printPropertiesTable(List<Property> properties) {
        ConsolePrinter.print(String.format("%-5s %-30s %-12s %-12s %-10s %-10s %-8s %-10s",
                "ID", "Address", "Price (BHD)", "Category", "Bedrooms", "Bathrooms", "Floors", "Type"));
        ConsolePrinter.print("-".repeat(100));
        for (Property p : properties) {
            ConsolePrinter.print(String.format("%-5d %-30s %-12.2f %-12s %-10d %-10d %-8d %-10s",
                    p.getId(),
                    p.getAddress(),
                    p.getPrice(),
                    p.getCategory() != null ? p.getCategory().name() : "-",
                    p.getBedrooms(),
                    p.getBathrooms(),
                    p.getNumberOfFloors(),
                    p.getType() != null ? p.getType().name() : "-"));
        }
        ConsolePrinter.print("-".repeat(100));
    }
}
