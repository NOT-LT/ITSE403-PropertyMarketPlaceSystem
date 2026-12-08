package tests.ManageProperties;

import PropertyMarketPlaceSystem.DataLayer.Datastore;
import PropertyMarketPlaceSystem.DataLayer.ManagePropertiesDL;
import PropertyMarketPlaceSystem.DataLayer.ManageUserAccountsDL;
import PropertyMarketPlaceSystem.DataLayer.Models.Property;
import PropertyMarketPlaceSystem.DataLayer.Models.User;
import PropertyMarketPlaceSystem.ManageProperties.ManageProperties;
import PropertyMarketPlaceSystem.ManageUserAccounts.ManageUserAccounts;

import org.junit.After;
import org.junit.Before;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static PropertyMarketPlaceSystem.DataLayer.Models.Property.PropertyCategory.HOUSE;
import static PropertyMarketPlaceSystem.DataLayer.Models.Property.PropertyCategory.VILLA;
import static PropertyMarketPlaceSystem.DataLayer.Models.Property.PropertyType.RENT;
import static PropertyMarketPlaceSystem.DataLayer.Models.Property.PropertyType.SELL;
import static java.nio.charset.StandardCharsets.UTF_8;

abstract class ManagePropertiesFixture {
    protected final ByteArrayOutputStream out = new ByteArrayOutputStream();
    protected final ManagePropertiesDL dl = new ManagePropertiesDL();
    protected final ManageProperties service = new ManageProperties(
            dl, new ManageUserAccounts(new ManageUserAccountsDL()));

    private PrintStream savedOut;
    private PrintStream capturedOut;
    private User savedUser;
    private List<Property> savedList;
    protected User owner;
    protected User other;
    protected User admin;
    protected Property first;
    protected Property second;

    @Before
    public void setUp() {
        savedOut = System.out;
        savedUser = Datastore.currentUser;
        savedList = Datastore.properties;
        capturedOut = new PrintStream(out, true, UTF_8);
        System.setOut(capturedOut);
        Datastore.properties = new ArrayList<>();
        owner = new User("Ali", "a@test.com", "hash", "11111111", false);
        other = new User("Zaid", "z@test.com", "hash", "22222222", false);
        admin = new User("Admin", "ad@test.com", "hash", "33333333", true);
        Datastore.currentUser = owner;
        first = new Property(101, owner.getId(), "Manama", 500, 2, 1, 1, RENT, HOUSE);
        second = new Property(102, other.getId(), "Riffa", 700, 3, 2, 1, SELL, VILLA);
        dl.addProperty(first);
        dl.addProperty(second);
    }

    @After
    public void tearDown() {
        System.setOut(savedOut);
        capturedOut.close();
        Datastore.currentUser = savedUser;
        Datastore.properties = savedList;
    }
}
