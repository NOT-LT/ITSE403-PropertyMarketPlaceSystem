package PropertyMarketPlaceSystem.DataLayer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import PropertyMarketPlaceSystem.DataLayer.Models.Property;
import PropertyMarketPlaceSystem.DataLayer.Models.Property.PropertyCategory;
import PropertyMarketPlaceSystem.DataLayer.Models.Property.PropertyType;
import PropertyMarketPlaceSystem.DataLayer.Models.User;

/**
 * DataStore acts as a temporary in-memory database for the system.
 * It stores all users, properties, and favorite properties while the
 * application is running.
 * Since the project does not use a real database, all data is stored
 * in static lists.
 */
public class Datastore {

    // List storing all users in the system
    public static User currentUser = null; // To track the current logged-in user information
    public static List<User> users = new ArrayList<>();
    public static List<Property> properties = new ArrayList<>();
    public static Map<User, List<Property>> favorites = new HashMap<>();

    // Static initializer block – runs automatically when the class loads
    static {

        // The password is pass123 for all demo users
        // Admin:
        users.add(new User("Taha Aljamri", "taha@gmail.com", "9b8769a4a742959a2d0298c36fb70623f2dfacda8436237df08d8dfd5b37374c", "38820989", true));
        // Normal users:
        users.add(new User( "Sara Ahmed", "sara@gmail.com", "9b8769a4a742959a2d0298c36fb70623f2dfacda8436237df08d8dfd5b37374c", "38287222", false));
        users.add(new User( "Mohammed Khalid", "mohammed@gmail.com", "9b8769a4a742959a2d0298c36fb70623f2dfacda8436237df08d8dfd5b37374c", "66287111", false));
        users.add(new User( "Lina Mahmoud", "lina@gmail.com", "9b8769a4a742959a2d0298c36fb70623f2dfacda8436237df08d8dfd5b37374c", "66887000", false));
        users.add(new User( "Omar Saleh", "omar@gmail.com", "9b8769a4a742959a2d0298c36fb70623f2dfacda8436237df08d8dfd5b37374c", "36620911", false));

        // Resolve user IDs at runtime (IDs are random UUIDs)
        String saraId     = users.get(1).getId();
        String mohammedId = users.get(2).getId();
        String linaId     = users.get(3).getId();
        String omarId     = users.get(4).getId();

        // Sara's properties
        properties.add(new Property(1, saraId, "Villa 12, Riffa Views, Riffa",        185000, 4, 3, 2, PropertyType.SELL, PropertyCategory.VILLA));
        properties.add(new Property(2, saraId, "Apt 5B, Juffair Heights, Juffair",     550,   2, 1, 1, PropertyType.RENT, PropertyCategory.APARTMENT));

        // Mohammed's properties
        properties.add(new Property(3, mohammedId, "House 7, Bu Quwah, Muharraq",      95000, 3, 2, 2, PropertyType.SELL, PropertyCategory.HOUSE));
        properties.add(new Property(4, mohammedId, "Apt 3A, Seef District, Manama",     700,   1, 1, 1, PropertyType.RENT, PropertyCategory.APARTMENT));

        // Lina's properties
        properties.add(new Property(5, linaId, "Villa 3, Saar Gardens, Saar",          220000, 5, 4, 3, PropertyType.SELL, PropertyCategory.VILLA));
        properties.add(new Property(6, linaId, "Land Plot 9, Isa Town",                 75000, 0, 0, 0, PropertyType.SELL, PropertyCategory.LAND));

        // Omar's properties
        properties.add(new Property(7, omarId, "House 21, Hamad Town, Block 902",       80000, 3, 2, 1, PropertyType.SELL, PropertyCategory.HOUSE));
        properties.add(new Property(8, omarId, "Apt 11C, Adliya, Manama",               450,   2, 1, 1, PropertyType.RENT, PropertyCategory.APARTMENT));


    }
}