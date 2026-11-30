package tests.ManageProperties;

import PropertyMarketPlaceSystem.ManageProperties.ManageProperties;
import PropertyMarketPlaceSystem.ManageUserAccounts.ManageUserAccounts;
import PropertyMarketPlaceSystem.DataLayer.Datastore;
import PropertyMarketPlaceSystem.DataLayer.ManagePropertiesDL;
import PropertyMarketPlaceSystem.DataLayer.ManageUserAccountsDL;
import PropertyMarketPlaceSystem.DataLayer.Models.Property;
import PropertyMarketPlaceSystem.DataLayer.Models.Property.PropertyCategory;
import PropertyMarketPlaceSystem.DataLayer.Models.Property.PropertyType;
import PropertyMarketPlaceSystem.DataLayer.Models.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

public class TestOperations {

	private final PrintStream originalOut = System.out;
	private ByteArrayOutputStream output;
	private ManageProperties managePropertiesBL;
	private ManagePropertiesDL managePropertiesDL;
	private StubUserBL stubUserBL;
	private List<Property> originalProperties;

	@BeforeEach
	void setUp() {
		output = new ByteArrayOutputStream();
		System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
		managePropertiesDL = new ManagePropertiesDL();
		stubUserBL = new StubUserBL();
		managePropertiesBL = new ManageProperties(managePropertiesDL, stubUserBL);

		originalProperties = cloneProperties(Datastore.properties);
		Datastore.properties.clear();
	}

	@AfterEach
	void tearDown() {
		System.setOut(originalOut);
		Datastore.properties.clear();
		Datastore.properties.addAll(originalProperties);
	}

	@Test
	/**
	 * Verify that attempting to add a property while not logged in 
	 * prints the message indicating login is required.
	 */
	void addProperty_whenNotLoggedIn_shouldPrintError() {
		stubUserBL.setSession(null, false);

		assertFalse(managePropertiesBL.addProperty("Seef", "90000", "3", "2", "2", "1", "1"));

		assertTrue(output.toString(StandardCharsets.UTF_8).contains("You must be logged in to add a property."));
	}

	@Test
	/**
	 * Verify that providing valid property details while correctly logged in 
	 * successfully creates a property associated with the current user.
	 */
	void addProperty_whenValid_shouldCreatePropertyForCurrentUser() {
		User owner = new User("Owner", "owner@example.com", "hash", "33445566", false);
		stubUserBL.setSession(owner, true);

		boolean added = managePropertiesBL.addProperty("  Seef District  ", "120000", "4", "3", "2", "1", "3");

		assertTrue(added);
		assertEquals(1, Datastore.properties.size());
		Property created = Datastore.properties.get(0);
		assertEquals(owner.getId(), created.getOwnerId());
		assertEquals("Seef District", created.getAddress());
	}

	@Test
	/**
	 * Verify that a normal user cannot update a property owned by someone else. 
	 * It should print an access denied message.
	 */
	void updateProperty_whenNonOwnerAndNotAdmin_shouldPrintError() {
		User owner = new User("Owner", "owner@example.com", "hash", "33445566", false);
		User otherUser = new User("Other", "other@example.com", "hash", "33556677", false);
		Datastore.properties.add(new Property(1, owner.getId(), "Riffa", 100000, 3, 2, 2, PropertyType.SELL, PropertyCategory.HOUSE));
		stubUserBL.setSession(otherUser, true);

		assertFalse(managePropertiesBL.updateProperty("1", "", "0", "0", "0", "0", null));

		assertTrue(output.toString(StandardCharsets.UTF_8).contains("Access denied. You can only update your own properties."));
	}

	@Test
	/**
	 * Verify that an admin user can successfully delete any property, 
	 * even if they are not the owner of it.
	 */
	void deleteProperty_whenAdmin_shouldDeleteAnyProperty() {
		User owner = new User("Owner", "owner@example.com", "hash", "33445566", false);
		User admin = new User("Admin", "admin@example.com", "hash", "33667788", true);
		Datastore.properties.add(new Property(7, owner.getId(), "Muharraq", 80000, 3, 2, 1, PropertyType.SELL, PropertyCategory.HOUSE));
		stubUserBL.setSession(admin, true);

		boolean deleted = managePropertiesBL.deleteProperty("7", "y");

		assertTrue(deleted);
		assertTrue(Datastore.properties.isEmpty());
	}

	@Test
	/**
	 * Verify that a non-admin user cannot fetch the list of all properties.
	 * It should print an admin-only message.
	 */
	void getAllProperties_whenNonAdmin_shouldPrintError() {
		User user = new User("User", "user@example.com", "hash", "33998877", false);
		stubUserBL.setSession(user, true);

		assertTrue(managePropertiesBL.getAllProperties().isEmpty());

		assertTrue(output.toString(StandardCharsets.UTF_8).contains("Access denied. Admin only."));
	}

	@Test
	/**
	 * Verify that attempting to create a property with an empty or 
	 * blank address prints an invalid input message.
	 */
	void addProperty_whenEmptyAddress_shouldPrintError() {
		User owner = new User("Owner", "owner@example.com", "hash", "33445566", false);
		stubUserBL.setSession(owner, true);

		assertFalse(managePropertiesBL.addProperty("", "120000", "4", "3", "2", "1", "3"));

		assertTrue(output.toString(StandardCharsets.UTF_8).contains("Address cannot be empty."));
	}

	@Test
	/**
	 * Verify that attempting to create a property with a negative or 
	 * zero price prints the positive price requirement.
	 */
	void addProperty_whenInvalidPrice_shouldPrintError() {
		User owner = new User("Owner", "owner@example.com", "hash", "33445566", false);
		stubUserBL.setSession(owner, true);

		assertFalse(managePropertiesBL.addProperty("Seef District", "-5000", "4", "3", "2", "1", "3"));

		assertTrue(output.toString(StandardCharsets.UTF_8).contains("Price must be greater than zero."));
	}

	@Test
	/**
	 * Verify that fetching 'my properties' fails when the user is not logged in.
	 */
	void getMyProperties_whenNotLoggedIn_shouldPrintError() {
		stubUserBL.setSession(null, false);

		assertTrue(managePropertiesBL.getMyProperties().isEmpty());

		assertTrue(output.toString(StandardCharsets.UTF_8).contains("You must be logged in to view your properties."));
	}

	@Test
	/**
	 * Verify that getting a user's properties only returns the 
	 * list of properties explicitly belonging to that user ID.
	 */
	void getMyProperties_whenValid_shouldReturnUserProperties() {
		User owner = new User("Owner", "owner@example.com", "hash", "33445566", false);
		stubUserBL.setSession(owner, true);
		Datastore.properties.add(new Property(1, owner.getId(), "Prop 1", 100000, 3, 2, 2, PropertyType.SELL, PropertyCategory.HOUSE));
		Datastore.properties.add(new Property(2, "otherOwnerId", "Prop 2", 90000, 3, 2, 2, PropertyType.SELL, PropertyCategory.HOUSE));

		List<Property> myProperties = managePropertiesBL.getMyProperties();

		assertEquals(1, myProperties.size());
		assertEquals("Prop 1", myProperties.get(0).getAddress());
	}

	@Test
	/**
	 * Verify that an admin can successfully fetch all properties in the system.
	 */
	void getAllProperties_whenAdmin_shouldReturnAllProperties() {
		User admin = new User("Admin", "admin@example.com", "hash", "33667788", true);
		stubUserBL.setSession(admin, true);
		Datastore.properties.add(new Property(1, "user1", "Prop 1", 100000, 3, 2, 2, PropertyType.SELL, PropertyCategory.HOUSE));
		Datastore.properties.add(new Property(2, "user2", "Prop 2", 90000, 3, 2, 2, PropertyType.SELL, PropertyCategory.HOUSE));

		List<Property> properties = managePropertiesBL.getAllProperties();

		assertEquals(2, properties.size());
	}

	@Test
	/**
	 * Verify that the property owner can successfully update the given property details.
	 */
	void updateProperty_whenOwner_shouldUpdateSuccessfully() {
		User owner = new User("Owner", "owner@example.com", "hash", "33445566", false);
		stubUserBL.setSession(owner, true);
		Datastore.properties.add(new Property(1, owner.getId(), "Old Address", 100000, 3, 2, 2, PropertyType.SELL, PropertyCategory.HOUSE));

		boolean updated = managePropertiesBL.updateProperty("1", "New Address", "150000", "4", "3", "3", "3");

		assertTrue(updated);
		Property updatedProperty = Datastore.properties.get(0);
		assertEquals("New Address", updatedProperty.getAddress());
		assertEquals(150000, updatedProperty.getPrice());
	}

	@Test
	/**
	 * Verify that the update function prints an error 
	 * when trying to modify a property which does not exist in the datastore.
	 */
	void updateProperty_whenPropertyNotFound_shouldPrintError() {
		User owner = new User("Owner", "owner@example.com", "hash", "33445566", false);
		stubUserBL.setSession(owner, true);

		assertFalse(managePropertiesBL.updateProperty("99", "Address", "100", "1", "1", "1", "1"));

		assertTrue(output.toString(StandardCharsets.UTF_8).contains("Property #99 not found."));
	}

	@Test
	/**
	 * Verify that a property owner can successfully delete their own property.
	 */
	void deleteProperty_whenOwner_shouldDeleteSuccessfully() {
		User owner = new User("Owner", "owner@example.com", "hash", "33445566", false);
		stubUserBL.setSession(owner, true);
		Datastore.properties.add(new Property(1, owner.getId(), "Prop 1", 100000, 3, 2, 2, PropertyType.SELL, PropertyCategory.HOUSE));

		boolean deleted = managePropertiesBL.deleteProperty("1", "y");

		assertTrue(deleted);
		assertTrue(Datastore.properties.isEmpty());
	}

	@Test
	/**
	 * Verify that an error is printed when attempting to delete a property 
	 * that does not exist in the datastore.
	 */
	void deleteProperty_whenPropertyNotFound_shouldPrintError() {
		User owner = new User("Owner", "owner@example.com", "hash", "33445566", false);
		stubUserBL.setSession(owner, true);

		assertFalse(managePropertiesBL.deleteProperty("99", "y"));

		assertTrue(output.toString(StandardCharsets.UTF_8).contains("Property #99 not found."));
	}

	@Test
	/**
	 * Verify that a normal user trying to delete another user's property 
	 * gets an access denied message. 
	 */
	void deleteProperty_whenNonOwnerAndNotAdmin_shouldPrintError() {
		User owner = new User("Owner", "owner@example.com", "hash", "33445566", false);
		User otherUser = new User("Other", "other@example.com", "hash", "33556677", false);
		stubUserBL.setSession(otherUser, true);
		Datastore.properties.add(new Property(1, owner.getId(), "Prop 1", 100000, 3, 2, 2, PropertyType.SELL, PropertyCategory.HOUSE));

		assertFalse(managePropertiesBL.deleteProperty("1", "y"));

		assertTrue(output.toString(StandardCharsets.UTF_8).contains("Access denied. You can only delete your own properties."));
	}

	private List<Property> cloneProperties(List<Property> source) {
		List<Property> copy = new ArrayList<>();
		for (Property p : source) {
			copy.add(new Property(
					p.getId(),
					p.getOwnerId(),
					p.getAddress(),
					p.getPrice(),
					p.getBedrooms(),
					p.getBathrooms(),
					p.getNumberOfFloors(),
					p.getType(),
					p.getCategory()
			));
		}
		return copy;
	}

	private static class StubUserBL extends ManageUserAccounts {
		private boolean loggedIn;
		private User currentUser;

		StubUserBL() {
			super(new ManageUserAccountsDL());
		}

		void setSession(User user, boolean isLoggedIn) {
			this.currentUser = user;
			this.loggedIn = isLoggedIn;
		}

		@Override
		public boolean isLoggedIn() {
			return loggedIn;
		}

		@Override
		public User getCurrentUser() {
			return currentUser;
		}
	}
}
