package tests.ManageFavouriteProperties;

import PropertyMarketPlaceSystem.DataLayer.Datastore;
import PropertyMarketPlaceSystem.DataLayer.ManageFavouritePropertiesDL;
import PropertyMarketPlaceSystem.DataLayer.Models.Property;
import PropertyMarketPlaceSystem.DataLayer.Models.User;
import PropertyMarketPlaceSystem.ManageFavouriteProperties.ManageFavouriteProperties;
import org.junit.jupiter.api.BeforeEach;
import java.util.List;

abstract class ManageFavouritePropertiesFixture {
    protected ManageFavouriteProperties bl;
    protected ManageFavouritePropertiesDL dl;
    protected User user;
    protected Property p1, p2;
    @BeforeEach
    void setUp() {
        Datastore.favorites.clear();
        Datastore.properties.clear();
        Datastore.users.clear();
        dl = new ManageFavouritePropertiesDL();
        bl = new ManageFavouriteProperties(dl);
        user = new User("Ahmed", "ahmed@example.com", "hashedpw", "33445566", false);
        Datastore.users.add(user);
        p1 = new Property(1, user.getId(), "Manama Street", 150000.0, 3, 2, 2, Property.PropertyType.SELL, Property.PropertyCategory.APARTMENT);
        p2 = new Property(2, user.getId(), "Riffa Avenue", 200000.0, 4, 3, 3, Property.PropertyType.SELL, Property.PropertyCategory.VILLA);
        Datastore.properties.addAll(List.of(p1, p2));
    }
}
