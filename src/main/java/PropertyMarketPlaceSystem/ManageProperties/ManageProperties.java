package PropertyMarketPlaceSystem.ManageProperties;

import PropertyMarketPlaceSystem.DataLayer.ManagePropertiesDL;
import PropertyMarketPlaceSystem.DataLayer.Models.Property;
import PropertyMarketPlaceSystem.DataLayer.Models.Property.PropertyCategory;
import PropertyMarketPlaceSystem.DataLayer.Models.User;
import PropertyMarketPlaceSystem.ManageUserAccounts.ManageUserAccounts;
import PropertyMarketPlaceSystem.Helpers.ConsolePrinter;

import java.util.List;
import java.util.Scanner;

/**
 * Manages properties, including listing, adding, updating, and deleting them.
 * Displays menus and reads input from the user.
 */
public class ManageProperties {

    private final ManagePropertiesDL propertiesDL;
    private final ManageUserAccounts userBusinessLayer;

    public ManageProperties(ManagePropertiesDL managePropertiesDL, ManageUserAccounts manageUserAccountsBL) {
        propertiesDL = managePropertiesDL;
        userBusinessLayer = manageUserAccountsBL;
    }

    /**
     * Adds a new property for the currently logged-in user.
     */
    public boolean addProperty(String address, String priceInput, String bedroomsInput, String bathroomsInput,
                               String floorsInput, String typeChoice, String categoryChoice) {
        if (!userBusinessLayer.isLoggedIn()) {
            ConsolePrinter.error("You must be logged in to add a property.");
            return false;
        }
        if (address == null || address.trim().isEmpty()) {
            ConsolePrinter.error("Address cannot be empty.");
            return false;
        }

        Property.PropertyType type = switch (typeChoice == null ? "" : typeChoice.trim()) {
            case "1", "SELL" -> Property.PropertyType.SELL;
            case "2", "RENT" -> Property.PropertyType.RENT;
            default -> null;
        };
        if (type == null) {
            ConsolePrinter.error("Invalid choice.");
            return false;
        }
        Double price = parsePrice(priceInput);
        if (price == null) return false;
        Integer bedrooms = parseInt(bedroomsInput, "Invalid number.");
        if (bedrooms == null) return false;
        Integer bathrooms = parseInt(bathroomsInput, "Invalid number.");
        if (bathrooms == null) return false;
        Integer floors = parseInt(floorsInput, "Invalid number.");
        if (floors == null) return false;
        PropertyCategory category = parseCategoryChoice(categoryChoice);
        if (category == null) {
            ConsolePrinter.error(keepPreviousCategory(categoryChoice)
                    ? "Property category must be specified." : "Invalid category choice.");
            return false;
        }

        if (price <= 0) {
            ConsolePrinter.error("Price must be greater than zero.");
            return false;
        }
        if (bedrooms <= 0) {
            ConsolePrinter.error("Number of bedrooms must be at least 1.");
            return false;
        }
        if (bathrooms <= 0) {
            ConsolePrinter.error("Number of bathrooms must be at least 1.");
            return false;
        }
        if (floors <= 0) {
            ConsolePrinter.error("Number of floors must be at least 1.");
            return false;
        }

        String ownerId = userBusinessLayer.getCurrentUser().getId();
        int id = propertiesDL.getNextId();
        Property property = new Property(id, ownerId, address.trim(), price, bedrooms, bathrooms, floors, type, category);
        propertiesDL.addProperty(property);
        ConsolePrinter.success("Property added successfully.");
        return true;
    }

    /**
     * Returns properties owned by the currently logged-in user.
     */
    public List<Property> getMyProperties() {
        if (!userBusinessLayer.isLoggedIn()) {
            ConsolePrinter.error("You must be logged in to view your properties.");
            return List.of();
        }
        String ownerId = userBusinessLayer.getCurrentUser().getId();
        return propertiesDL.getPropertiesByOwnerId(ownerId);
    }

    /**
     * Returns all properties. Admin only.
     */
    public List<Property> getAllProperties() {
        if (!userBusinessLayer.isLoggedIn()) {
            ConsolePrinter.error("You must be logged in.");
            return List.of();
        }
        User current = userBusinessLayer.getCurrentUser();
        if (current == null || !current.getIsAdmin()) {
            ConsolePrinter.error("Access denied. Admin only.");
            return List.of();
        }
        return propertiesDL.getAllProperties();
    }

    /**
     * Updates an existing property. Users can only update their own properties; admins can update any.
     * Fields left blank or set to zero retain their current values.
     */
    public boolean updateProperty(String idInput, String address, String priceInput, String bedroomsInput,
                                  String bathroomsInput, String floorsInput, String categoryChoice) {
        if (!userBusinessLayer.isLoggedIn()) {
            ConsolePrinter.error("You must be logged in to update a property.");
            return false;
        }

        Integer id = parseInt(idInput, "Invalid ID.");
        if (id == null) return false;
        Property existing = propertiesDL.findPropertyById(id);
        if (existing == null) {
            ConsolePrinter.error("Property #" + id + " not found.");
            return false;
        }

        User current = userBusinessLayer.getCurrentUser();
        if (!current.getIsAdmin() && !existing.getOwnerId().equals(current.getId())) {
            ConsolePrinter.error("Access denied. You can only update your own properties.");
            return false;
        }

        Double price = parsePrice(isBlank(priceInput) ? "0" : priceInput);
        if (price == null) return false;
        Integer bedrooms = parseInt(isBlank(bedroomsInput) ? "0" : bedroomsInput, "Invalid number.");
        if (bedrooms == null) return false;
        Integer bathrooms = parseInt(isBlank(bathroomsInput) ? "0" : bathroomsInput, "Invalid number.");
        if (bathrooms == null) return false;
        Integer floors = parseInt(isBlank(floorsInput) ? "0" : floorsInput, "Invalid number.");
        if (floors == null) return false;
        PropertyCategory category = parseCategoryChoice(categoryChoice);
        if (category == null && !keepPreviousCategory(categoryChoice)) {
            ConsolePrinter.error("Invalid category choice.");
            return false;
        }

        // Keep existing values for any fields left blank / zero
        String finalAddress = isBlank(address) ? existing.getAddress() : address.trim();
        double finalPrice = price > 0 ? price : existing.getPrice();
        int finalBedrooms = bedrooms > 0 ? bedrooms : existing.getBedrooms();
        int finalBathrooms = bathrooms > 0 ? bathrooms : existing.getBathrooms();
        int finalFloors = floors > 0 ? floors : existing.getNumberOfFloors();
        PropertyCategory finalCategory = category != null ? category : existing.getCategory();

        boolean updated = propertiesDL.updateProperty(id, finalAddress, finalPrice, finalBedrooms, finalBathrooms, finalFloors, finalCategory);
        if (updated) ConsolePrinter.success("Property updated successfully.");
        else ConsolePrinter.error("Failed to update property.");
        return updated;
    }

    /**
     * Deletes a property by id. Users can only delete their own; admins can delete any.
     */
    public boolean deleteProperty(String idInput, String confirmation) {
        if (!userBusinessLayer.isLoggedIn()) {
            ConsolePrinter.error("You must be logged in to delete a property.");
            return false;
        }

        Integer id = parseInt(idInput, "Invalid ID.");
        if (id == null) return false;
        User current = userBusinessLayer.getCurrentUser();
        if (id == 0 && current.getIsAdmin()) {
            ConsolePrinter.info("Cancelled.");
            return false;
        }
        if (!"y".equalsIgnoreCase(confirmation == null ? "" : confirmation.trim())) {
            ConsolePrinter.info("Deletion cancelled.");
            return false;
        }

        Property existing = propertiesDL.findPropertyById(id);
        if (existing == null) {
            ConsolePrinter.error("Property #" + id + " not found.");
            return false;
        }
        if (!current.getIsAdmin() && !existing.getOwnerId().equals(current.getId())) {
            ConsolePrinter.error("Access denied. You can only delete your own properties.");
            return false;
        }

        boolean deleted = propertiesDL.deleteProperty(id);
        if (deleted) ConsolePrinter.success("Property deleted successfully.");
        else ConsolePrinter.error("Property not found.");
        return deleted;
    }

    /**
     * Runs the manage properties menu.
     */
    public void run(Scanner scanner) {
        if (!userBusinessLayer.isLoggedIn()) {
            ConsolePrinter.error("You must be logged in to manage properties.");
            return;
        }

        int choice;

        do {
            User currentUser = userBusinessLayer.getCurrentUser();
            boolean isAdmin = currentUser != null && currentUser.getIsAdmin();

            ConsolePrinter.title("MANAGE PROPERTIES");
            ConsolePrinter.print("1. List My Properties");
            ConsolePrinter.print("2. Add Property");
            ConsolePrinter.print("3. Update Property");
            ConsolePrinter.print("4. Delete Property");
            if (isAdmin) ConsolePrinter.print("5. Manage All Properties (Admin)");
            ConsolePrinter.print("0. Back");

            try {
                choice = Integer.parseInt(ConsolePrinter.prompt(scanner, "\nEnter your choice: ").trim());
            } catch (NumberFormatException e) {
                ConsolePrinter.error("Invalid choice. Please enter a number.");
                choice = -1;
                continue;
            }

            switch (choice) {
                case 1:
                    listMyProperties();
                    break;
                case 2:
                    addPropertyPrompt(scanner);
                    break;
                case 3:
                    updatePropertyPrompt(scanner, isAdmin);
                    break;
                case 4:
                    deletePropertyPrompt(scanner);
                    break;
                case 5:
                    if (isAdmin) admin_manageAllPropertiesPrompt(scanner);
                    else ConsolePrinter.error("Invalid choice. Please try again.");
                    break;
                case 0:
                    ConsolePrinter.info("Returning to main menu...");
                    break;
                default:
                    ConsolePrinter.error("Invalid choice. Please try again.");
            }

        } while (choice != 0);
    }

    /** Displays a table of properties owned by the currently logged-in user. */
    private void listMyProperties() {
        ConsolePrinter.title("MY PROPERTIES");
        listPropertiesForAction(false, "You have no properties listed.");
    }

    /** Prompts the user for property details and adds a new property to the system. */
    private void addPropertyPrompt(Scanner scanner) {
        ConsolePrinter.title("ADD PROPERTY");
        String address = ConsolePrinter.prompt(scanner, "Enter address: ");
        String typeChoice = ConsolePrinter.prompt(scanner, "Type (1: SELL, 2: RENT): ");
        String price = ConsolePrinter.prompt(scanner, "Enter price (BHD): ");
        String bedrooms = ConsolePrinter.prompt(scanner, "Enter number of bedrooms: ");
        String bathrooms = ConsolePrinter.prompt(scanner, "Enter number of bathrooms: ");
        String floors = ConsolePrinter.prompt(scanner, "Enter number of floors: ");
        ConsolePrinter.print("Category: 1-HOUSE  2-APARTMENT  3-VILLA  4-LAND");
        String categoryChoice = ConsolePrinter.prompt(scanner, "Enter category: ");
        addProperty(address, price, bedrooms, bathrooms, floors, typeChoice, categoryChoice);
    }

    /** Prompts the user to select a listed property and update its details. */
    private void updatePropertyPrompt(Scanner scanner, boolean isAdmin) {
        ConsolePrinter.title("UPDATE PROPERTY");
        String emptyMessage = isAdmin ? "No properties found in the system." : "You have no properties to update.";
        if (listPropertiesForAction(isAdmin, emptyMessage).isEmpty()) return;

        String id = ConsolePrinter.prompt(scanner, "Enter property ID to update: ");
        String address = ConsolePrinter.prompt(scanner, "Enter new address (leave empty to keep current): ");
        String price = ConsolePrinter.prompt(scanner, "Enter new price in BHD (0 to keep current): ");
        String bedrooms = ConsolePrinter.prompt(scanner, "Enter new number of bedrooms (0 to keep current): ");
        String bathrooms = ConsolePrinter.prompt(scanner, "Enter new number of bathrooms (0 to keep current): ");
        String floors = ConsolePrinter.prompt(scanner, "Enter new number of floors (0 to keep current): ");
        ConsolePrinter.print("Category: 1-HOUSE  2-APARTMENT  3-VILLA  4-LAND  0-keep current");
        String categoryChoice = ConsolePrinter.prompt(scanner, "Enter new category: ");
        updateProperty(id, address, price, bedrooms, bathrooms, floors, categoryChoice);
    }

    /** Prompts the user to select one of their properties and delete it after confirmation. */
    private void deletePropertyPrompt(Scanner scanner) {
        ConsolePrinter.title("DELETE PROPERTY");
        if (listPropertiesForAction(false, "You have no properties to delete.").isEmpty()) return;
        String id = ConsolePrinter.prompt(scanner, "Enter property ID to delete: ");
        String confirmation = ConsolePrinter.prompt(scanner, "Confirm deletion? (y/n): ");
        deleteProperty(id, confirmation);
    }

    /** Admin-only: displays all properties in the system and allows deleting any property. */
    private void admin_manageAllPropertiesPrompt(Scanner scanner) {
        ConsolePrinter.title("ADMIN: MANAGE ALL PROPERTIES");
        if (listPropertiesForAction(true, "No properties found in the system.").isEmpty()) return;
        String id = ConsolePrinter.prompt(scanner, "Enter property ID to delete (0 to cancel): ");
        String confirmation = ConsolePrinter.prompt(scanner, "Confirm deletion? (y/n): ");
        deleteProperty(id, confirmation);
    }

    /** Lists the properties the user can choose from before editing or deleting. */
    private List<Property> listPropertiesForAction(boolean adminMenu, String emptyMessage) {
        List<Property> properties = adminMenu ? getAllProperties() : getMyProperties();
        if (properties.isEmpty()) ConsolePrinter.info(emptyMessage);
        else printPropertiesTable(properties);
        return properties;
    }

    private Integer parseInt(String input, String message) {
        try {
            return Integer.parseInt(input == null ? "" : input.trim());
        } catch (NumberFormatException ex) {
            ConsolePrinter.error(message);
            return null;
        }
    }

    private Double parsePrice(String input) {
        Double price;
        try {
            price = Double.parseDouble(input == null ? "" : input.trim());
        } catch (NumberFormatException ex) {
            price = null;
        }
        if (price == null || !Double.isFinite(price)) {
            ConsolePrinter.error("Invalid price.");
            return null;
        }
        return price;
    }

    /** Prints a formatted table of the given properties to the console. */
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

    /** Converts a supported category choice. */
    private PropertyCategory parseCategoryChoice(String input) {
        return switch (input == null ? "" : input.trim()) {
            case "1", "HOUSE" -> PropertyCategory.HOUSE;
            case "2", "APARTMENT" -> PropertyCategory.APARTMENT;
            case "3", "VILLA" -> PropertyCategory.VILLA;
            case "4", "LAND" -> PropertyCategory.LAND;
            default -> null;
        };
    }

    private boolean keepPreviousCategory(String input) {
        return isBlank(input) || input.trim().equals("0");
    }

    private boolean isBlank(String input) {
        return input == null || input.isBlank();
    }
}
