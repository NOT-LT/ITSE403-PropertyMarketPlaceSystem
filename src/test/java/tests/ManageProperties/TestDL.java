package tests.ManageProperties;

import PropertyMarketPlaceSystem.DataLayer.Datastore;
import PropertyMarketPlaceSystem.DataLayer.ManagePropertiesDL;
import PropertyMarketPlaceSystem.DataLayer.Models.Property;
import PropertyMarketPlaceSystem.DataLayer.Models.Property.PropertyCategory;
import PropertyMarketPlaceSystem.DataLayer.Models.Property.PropertyType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TestDL {

	private ManagePropertiesDL managePropertiesDL;
	private List<Property> originalProperties;

	@BeforeEach
	void setUp() {
		managePropertiesDL = new ManagePropertiesDL();
		originalProperties = cloneProperties(Datastore.properties);
		Datastore.properties.clear();
	}

	@AfterEach
	void tearDown() {
		Datastore.properties.clear();
		Datastore.properties.addAll(originalProperties);
	}

	@Test
	/**
	 * Verify that adding a new property stores it correctly in the datastore,
	 * and finding it by its ID retrieves the identical property.
	 */
	void addProperty_andFindById_shouldStoreProperty() {
		Property property = createProperty(1, "owner-1", "Isa Town", 90000, 3, 2, 2, PropertyType.SELL, PropertyCategory.HOUSE);

		managePropertiesDL.addProperty(property);

		Property found = managePropertiesDL.findPropertyById(1);
		assertNotNull(found);
		assertEquals("Isa Town", found.getAddress());
	}

	@Test
	/**
	 * Verify that updating an existing property successfully changes 
	 * the stored fields within the datastore correctly.
	 */
	void updateProperty_shouldModifyExistingFields() {
		Property property = createProperty(2, "owner-2", "Saar", 120000, 4, 3, 2, PropertyType.SELL, PropertyCategory.VILLA);
		Datastore.properties.add(property);

		boolean updated = managePropertiesDL.updateProperty(2, "Seef", 150000, 5, 4, 3, PropertyCategory.APARTMENT);

		assertTrue(updated);
		Property changed = managePropertiesDL.findPropertyById(2);
		assertEquals("Seef", changed.getAddress());
		assertEquals(150000, changed.getPrice());
		assertEquals(5, changed.getBedrooms());
		assertEquals(4, changed.getBathrooms());
		assertEquals(3, changed.getNumberOfFloors());
		assertEquals(PropertyCategory.APARTMENT, changed.getCategory());
	}

	@Test
	/**
	 * Verify that deleting an existing property evaluates correctly and
	 * physically removes that property object from the datastore.
	 */
	void deleteProperty_shouldRemoveMatchingId() {
		Datastore.properties.add(createProperty(3, "owner-3", "Juffair", 700, 2, 1, 1, PropertyType.RENT, PropertyCategory.APARTMENT));

		boolean deleted = managePropertiesDL.deleteProperty(3);

		assertTrue(deleted);
		assertNull(managePropertiesDL.findPropertyById(3));
	}

	@Test
	/**
	 * Verify that fetching by an owner's ID only returns the properties
	 * specifically created and mapped to that owner's ID.
	 */
	void getPropertiesByOwnerId_shouldReturnOnlyOwnerProperties() {
		Datastore.properties.add(createProperty(4, "owner-a", "Riffa", 100000, 3, 2, 2, PropertyType.SELL, PropertyCategory.HOUSE));
		Datastore.properties.add(createProperty(5, "owner-b", "Hamad Town", 85000, 3, 2, 1, PropertyType.SELL, PropertyCategory.HOUSE));
		Datastore.properties.add(createProperty(6, "owner-a", "Adliya", 500, 1, 1, 1, PropertyType.RENT, PropertyCategory.APARTMENT));

		List<Property> ownerAProperties = managePropertiesDL.getPropertiesByOwnerId("owner-a");

		assertEquals(2, ownerAProperties.size());
		assertTrue(ownerAProperties.stream().allMatch(p -> "owner-a".equals(p.getOwnerId())));
	}

	@Test
	/**
	 * Verify that querying an owner ID that has 0 properties returns a safely
	 * verified empty list rather than null.
	 */
	void getPropertiesByOwnerId_whenNoPropertiesFound_shouldReturnEmptyList() {
		Datastore.properties.add(createProperty(4, "owner-a", "Riffa", 100000, 3, 2, 2, PropertyType.SELL, PropertyCategory.HOUSE));

		List<Property> results = managePropertiesDL.getPropertiesByOwnerId("owner-b");

		assertTrue(results.isEmpty());
	}

	@Test
	/**
	 * Verify that retrieving all properties properly lists all items populated 
	 * in the overall application datastore.
	 */
	void getAllProperties_shouldReturnAllStoredProperties() {
		Datastore.properties.add(createProperty(1, "o1", "A", 1, 1, 1, 1, PropertyType.SELL, PropertyCategory.HOUSE));
		Datastore.properties.add(createProperty(2, "o2", "B", 1, 1, 1, 1, PropertyType.SELL, PropertyCategory.HOUSE));

		List<Property> allProps = managePropertiesDL.getAllProperties();

		assertEquals(2, allProps.size());
		assertEquals("A", allProps.get(0).getAddress());
		assertEquals("B", allProps.get(1).getAddress());
	}

	@Test
	/**
	 * Verify that updating a non-existent property evaluates safely 
	 * with a return state of false.
	 */
	void updateProperty_whenPropertyNotFound_shouldReturnFalse() {
		Datastore.properties.add(createProperty(1, "o1", "A", 1, 1, 1, 1, PropertyType.SELL, PropertyCategory.HOUSE));

		boolean updated = managePropertiesDL.updateProperty(99, "Address", 100, 1, 1, 1, PropertyCategory.HOUSE);

		assertFalse(updated);
	}

	@Test
	/**
	 * Verify that deleting a non-existent property evaluates safely 
	 * with a return state of false without interfering with properties.
	 */
	void deleteProperty_whenPropertyNotFound_shouldReturnFalse() {
		Datastore.properties.add(createProperty(1, "o1", "A", 1, 1, 1, 1, PropertyType.SELL, PropertyCategory.HOUSE));

		boolean deleted = managePropertiesDL.deleteProperty(99);

		assertFalse(deleted);
		assertEquals(1, Datastore.properties.size());
	}

	@Test
	/**
	 * Verify that ID generation mechanism properly parses the datastore
	 * and increments from the highest detected property ID number.
	 */
	void getNextId_shouldReturnHighestIdPlusOne() {
		Datastore.properties.add(createProperty(10, "owner-1", "A", 1, 1, 1, 1, PropertyType.SELL, PropertyCategory.HOUSE));
		Datastore.properties.add(createProperty(12, "owner-2", "B", 1, 1, 1, 1, PropertyType.SELL, PropertyCategory.HOUSE));

		int nextId = managePropertiesDL.getNextId();

		assertEquals(13, nextId);
	}

	private Property createProperty(int id, String ownerId, String address, double price, int bedrooms,
									int bathrooms, int floors, PropertyType type, PropertyCategory category) {
		return new Property(id, ownerId, address, price, bedrooms, bathrooms, floors, type, category);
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
}
