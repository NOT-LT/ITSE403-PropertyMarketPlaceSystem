package PropertyMarketPlaceSystem.SearchForProperties;

import PropertyMarketPlaceSystem.DataLayer.SearchForPropertiesDL;
import PropertyMarketPlaceSystem.DataLayer.Models.Property;
import PropertyMarketPlaceSystem.DataLayer.Models.Property.PropertyType;
import PropertyMarketPlaceSystem.Helpers.ConsolePrinter;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.function.Consumer;

/**
 * Displays property search menus and results.
 * Handles validation and search-related operations.
 */
public class SearchForProperties {

    private final SearchForPropertiesDL propertyDataLayer;

    public SearchForProperties(SearchForPropertiesDL searchForPropertiesDL) {
        propertyDataLayer = searchForPropertiesDL;
    }

    /**
     * Gets all available properties.
     */
    public List<Property> getAllAvailableProperties() {
        return propertyDataLayer.getAvailableProperties();
    }

    /**
     * Gets all properties (including sold/rented).
     */
    public List<Property> getAllProperties() {
        return propertyDataLayer.getAllProperties();
    }

    /**
     * Searches properties by keyword in title or description.
     */
    public List<Property> searchByKeyword(String keyword) {
        List<Property> results = keyword == null || keyword.trim().isEmpty()
                ? new ArrayList<>() : propertyDataLayer.searchByKeyword(keyword.trim());
        displaySearchResults(results, "Found " + results.size() + " property(ies):",
                "No properties found matching '" + keyword + "'.");
        return results;
    }

    /**
     * Filters properties by location.
     */
    public List<Property> filterByLocation(String location) {
        List<Property> results = location == null || location.trim().isEmpty()
                ? new ArrayList<>() : propertyDataLayer.findPropertiesByLocation(location.trim());
        displaySearchResults(results, "Found " + results.size() + " property(ies) in " + location + ":",
                "No properties found in '" + location + "'.");
        return results;
    }

    /**
     * Filters properties by type.
     */
    public List<Property> filterByType(String typeChoice) {
        if (typeChoice == null) return new ArrayList<>();
        PropertyType selectedType = parsePropertyType(typeChoice);
        if (selectedType == null) {
            ConsolePrinter.error(typeChoice.trim().matches("[+-]?\\d+") ? "Invalid selection." : "Invalid input.");
            return new ArrayList<>();
        }

        List<Property> results = propertyDataLayer.findPropertiesByType(selectedType);
        displaySearchResults(results, "Found " + results.size() + " " + selectedType + " property(ies):",
                "No " + selectedType + " properties found.");
        return results;
    }

    /**
     * Filters properties by price range.
     */
    public List<Property> filterByPriceRange(String minPriceInput, String maxPriceInput) {
        try {
            double minPrice = Double.parseDouble(minPriceInput == null ? "" : minPriceInput.trim());
            double maxPrice = Double.parseDouble(maxPriceInput == null ? "" : maxPriceInput.trim());
            if (minPrice > maxPrice) {
                ConsolePrinter.error("Minimum price cannot be greater than maximum price.");
                return new ArrayList<>();
            }

            List<Property> results = minPrice < 0 || maxPrice < 0
                    ? new ArrayList<>() : propertyDataLayer.findPropertiesByPriceRange(minPrice, maxPrice);
            displaySearchResults(results, "Found " + results.size() + " property(ies) in price range:",
                    "No properties found in price range " + minPrice + " - " + maxPrice + " BHD.");
            return results;
        } catch (NumberFormatException e) {
            ConsolePrinter.error("Invalid price.");
            return new ArrayList<>();
        }
    }

    /**
     * Filters properties by minimum bedrooms.
     */
    public List<Property> filterByMinBedrooms(String input) {
        try {
            int minBedrooms = Integer.parseInt(input == null ? "" : input.trim());
            List<Property> results = minBedrooms < 0
                    ? new ArrayList<>() : propertyDataLayer.findPropertiesByMinBedrooms(minBedrooms);
            displaySearchResults(results, "Found " + results.size() + " property(ies) with " + minBedrooms + "+ bedrooms:",
                    "No properties found with " + minBedrooms + "+ bedrooms.");
            return results;
        } catch (NumberFormatException e) {
            ConsolePrinter.error("Invalid number.");
            return new ArrayList<>();
        }
    }

    /**
     * Finds a specific property by ID.
     */
    public Property findPropertyById(String id) {
        if (id == null || id.trim().isEmpty()) {
            return null;
        }
        return propertyDataLayer.findPropertyById(id.trim());
    }

    /**
     * Advanced search with multiple filters.
     * Pass null or empty for filters you don't want to apply.
     */
    public List<Property> advancedSearch(String keyword, String location, String typeChoice,
                                         String minPriceStr, String maxPriceStr, String minBedroomsStr) {
        // Property Type
        PropertyType type = parsePropertyType(typeChoice);
        if (type == null && typeChoice != null && !typeChoice.isBlank()) {
            ConsolePrinter.warning("Skipping type filter.");
        }

        // Min Price
        Double minPrice = parseOptionalPrice(minPriceStr, "Skipping min price filter.");
        // Max Price
        Double maxPrice = parseOptionalPrice(maxPriceStr, "Skipping max price filter.");

        // Min Bedrooms
        Integer minBedrooms = null;
        if (minBedroomsStr != null && !minBedroomsStr.isBlank()) {
            try {
                minBedrooms = Integer.parseInt(minBedroomsStr.trim());
            } catch (NumberFormatException e) {
                ConsolePrinter.warning("Skipping bedrooms filter.");
            }
        }

        // Execute search
        List<Property> results = propertyDataLayer.getAllProperties();

        // Filter by keyword
        if (keyword != null && !keyword.trim().isEmpty()) {
            String lowerKeyword = keyword.trim().toLowerCase();
            results = filterList(results, p ->
                    p.getAddress().toLowerCase().contains(lowerKeyword) ||
                            p.getCategory().name().toLowerCase().contains(lowerKeyword) ||
                            p.getType().name().toLowerCase().contains(lowerKeyword)
            );
        }

        // Filter by location
        if (location != null && !location.trim().isEmpty()) {
            String lowerLocation = location.trim().toLowerCase();
            results = filterList(results, p ->
                    p.getAddress().toLowerCase().contains(lowerLocation)
            );
        }

        // Filter by type
        if (type != null) {
            results = filterList(results, p -> p.getType() == type);
        }

        // Filter by price range
        if (minPrice != null && maxPrice != null && minPrice >= 0 && maxPrice >= minPrice) {
            results = filterList(results, p ->
                    p.getPrice() >= minPrice && p.getPrice() <= maxPrice
            );
        } else if (minPrice != null && minPrice >= 0) {
            results = filterList(results, p -> p.getPrice() >= minPrice);
        } else if (maxPrice != null && maxPrice >= 0) {
            results = filterList(results, p -> p.getPrice() <= maxPrice);
        }

        // Filter by minimum bedrooms
        if (minBedrooms != null && minBedrooms >= 0) {
            int minimum = minBedrooms;
            results = filterList(results, p -> p.getBedrooms() >= minimum);
        }

        displaySearchResults(results, "Found " + results.size() + " property(ies):",
                "No properties found matching your criteria.");
        return results;
    }

    /**
     * Helper method to filter a list based on a condition.
     */
    private List<Property> filterList(List<Property> list, PropertyFilter filter) {
        List<Property> filtered = new ArrayList<>();
        for (Property property : list) {
            if (filter.matches(property)) {
                filtered.add(property);
            }
        }
        return filtered;
    }

    /**
     * Functional interface for filtering properties.
     */
    @FunctionalInterface
    private interface PropertyFilter {
        boolean matches(Property property);
    }

    /**
     * Gets all property types.
     */
    public PropertyType[] getPropertyTypes() {
        return PropertyType.values();
    }

    /**
     * Runs the property search menu.
     */
    public void run(Scanner scanner) {
        run(scanner, null);
    }

    /** Runs the search menu with an optional shortcut to request a visit. */
    public void run(Scanner scanner, Consumer<Scanner> requestVisit) {
        int choice;

        do {
            ConsolePrinter.title("SEARCH FOR PROPERTIES");

            ConsolePrinter.print("1. View All Properties");
            ConsolePrinter.print("2. Search by Keyword");
            ConsolePrinter.print("3. Filter by Location");
            ConsolePrinter.print("4. Filter by Property Type");
            ConsolePrinter.print("5. Filter by Price Range");
            ConsolePrinter.print("6. Filter by Bedrooms");
            ConsolePrinter.print("7. Advanced Search");
            ConsolePrinter.print("8. View Property Details");
            if (requestVisit != null) ConsolePrinter.print("9. Request a visit");
            ConsolePrinter.print("0. Back");

            try {
                choice = Integer.parseInt(ConsolePrinter.prompt(scanner, "\nEnter your choice: ").trim());
            } catch (NumberFormatException e) {
                ConsolePrinter.error("Invalid choice. Please enter a number.");
                choice = -1;
                continue;
            }

            if (choice == 9 && requestVisit != null) {
                requestVisit.accept(scanner);
                continue;
            }

            switch (choice) {
                case 1:
                    viewAllProperties();
                    break;
                case 2:
                    searchByKeywordPrompt(scanner);
                    break;
                case 3:
                    filterByLocationPrompt(scanner);
                    break;
                case 4:
                    filterByTypePrompt(scanner);
                    break;
                case 5:
                    filterByPriceRangePrompt(scanner);
                    break;
                case 6:
                    filterByBedroomsPrompt(scanner);
                    break;
                case 7:
                    advancedSearchPrompt(scanner);
                    break;
                case 8:
                    viewPropertyDetailsPrompt(scanner);
                    break;
                case 0:
                    ConsolePrinter.info("Returning to main menu...");
                    break;
                default:
                    ConsolePrinter.error("Invalid choice. Please try again.");
            }

        } while (choice != 0);
    }

    private void viewAllProperties() {
        ConsolePrinter.title("ALL AVAILABLE PROPERTIES");

        List<Property> properties = getAllAvailableProperties();

        if (properties.isEmpty()) {
            ConsolePrinter.warning("No properties found.");
            return;
        }

        printPropertiesTable(properties);
    }

    private void searchByKeywordPrompt(Scanner scanner) {
        ConsolePrinter.title("SEARCH BY KEYWORD");
        String keyword = ConsolePrinter.prompt(scanner, "Enter keyword to search: ");
        searchByKeyword(keyword);
    }

    private void filterByLocationPrompt(Scanner scanner) {
        ConsolePrinter.title("FILTER BY LOCATION");
        String location = ConsolePrinter.prompt(scanner, "Enter location to search: ");
        filterByLocation(location);
    }

    private void filterByTypePrompt(Scanner scanner) {
        ConsolePrinter.title("FILTER BY PROPERTY TYPE");
        PropertyType[] types = getPropertyTypes();
        for (int i = 0; i < types.length; i++) {
            ConsolePrinter.print((i + 1) + ". " + types[i]);
        }
        String typeChoice = ConsolePrinter.prompt(scanner, "Select property type (1-" + types.length + "): ");
        filterByType(typeChoice);
    }

    private void filterByPriceRangePrompt(Scanner scanner) {
        ConsolePrinter.title("FILTER BY PRICE RANGE");
        String minPrice = ConsolePrinter.prompt(scanner, "Enter minimum price (BHD): ");
        String maxPrice = ConsolePrinter.prompt(scanner, "Enter maximum price (BHD): ");
        filterByPriceRange(minPrice, maxPrice);
    }

    private void filterByBedroomsPrompt(Scanner scanner) {
        ConsolePrinter.title("FILTER BY BEDROOMS");
        String minBedrooms = ConsolePrinter.prompt(scanner, "Enter minimum number of bedrooms: ");
        filterByMinBedrooms(minBedrooms);
    }

    private void advancedSearchPrompt(Scanner scanner) {
        ConsolePrinter.title("ADVANCED SEARCH");
        ConsolePrinter.info("Leave fields empty to skip that filter.\n");
        String keyword = ConsolePrinter.prompt(scanner, "Enter keyword: ");
        String location = ConsolePrinter.prompt(scanner, "Enter location: ");
        String typeChoice = ConsolePrinter.prompt(scanner, "Enter property type (1: SELL, 2: RENT): ");
        String minPriceStr = ConsolePrinter.prompt(scanner, "Enter minimum price (BHD): ");
        String maxPriceStr = ConsolePrinter.prompt(scanner, "Enter maximum price (BHD): ");
        String minBedroomsStr = ConsolePrinter.prompt(scanner, "Enter minimum bedrooms: ");
        advancedSearch(keyword, location, typeChoice, minPriceStr, maxPriceStr, minBedroomsStr);
    }

    private PropertyType parsePropertyType(String input) {
        return switch (input == null ? "" : input.trim()) {
            case "1", "SELL" -> PropertyType.SELL;
            case "2", "RENT" -> PropertyType.RENT;
            default -> null;
        };
    }

    private Double parseOptionalPrice(String input, String warning) {
        if (input == null || input.isBlank()) return null;
        try {
            return Double.parseDouble(input.trim());
        } catch (NumberFormatException e) {
            ConsolePrinter.warning(warning);
            return null;
        }
    }

    private void displaySearchResults(List<Property> results, String foundMessage, String emptyMessage) {
        if (results.isEmpty()) {
            ConsolePrinter.warning(emptyMessage);
            return;
        }
        ConsolePrinter.success(foundMessage);
        printPropertiesTable(results);
    }

    /** Prompts for the ID shown in the search results. */
    private void viewPropertyDetailsPrompt(Scanner scanner) {
        String id = ConsolePrinter.prompt(scanner, "Enter property ID: ");
        viewPropertyDetails(id);
    }

    private void viewPropertyDetails(String id) {
        Property selected = findPropertyById(id);
        if (selected == null) {
            ConsolePrinter.warning("Property not found.");
            return;
        }

        ConsolePrinter.title("PROPERTY DETAILS");
        ConsolePrinter.print("ID: " + selected.getId());
        ConsolePrinter.print("Address: " + selected.getAddress());
        ConsolePrinter.print("Type: " + selected.getType());
        ConsolePrinter.print("Price (BHD): " + selected.getPrice());
        ConsolePrinter.print("Category: " + selected.getCategory());
        ConsolePrinter.print("Bedrooms: " + selected.getBedrooms());
        ConsolePrinter.print("Bathrooms: " + selected.getBathrooms());
        ConsolePrinter.print("Floors: " + selected.getNumberOfFloors());
        ConsolePrinter.line();
    }

    /**
     * Prints a formatted table of properties.
     */
    private void printPropertiesTable(List<Property> properties) {
        System.out.println("\n" + String.format("%-4s %-30s %-12s %-12s %-6s %-10s",
                "ID", "Address", "Type", "Price (BHD)", "Beds", "Category"));
        System.out.println(repeatChar('-', 90));

        for (Property p : properties) {
            String address = p.getAddress().length() > 28 ? p.getAddress().substring(0, 25) + "..." : p.getAddress();

            System.out.println(String.format("%-4d %-30s %-12s %-12.2f %-6d %-10s",
                    p.getId(),
                    address,
                    p.getType(),
                    p.getPrice(),
                    p.getBedrooms(),
                    p.getCategory()
            ));
        }
        System.out.println(repeatChar('-', 90));
    }

    /**
     * Helper method to repeat a character (Java 8 compatible).
     */
    private String repeatChar(char c, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) sb.append(c);
        return sb.toString();
    }
}
