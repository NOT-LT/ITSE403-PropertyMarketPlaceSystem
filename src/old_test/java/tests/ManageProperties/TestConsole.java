package tests.ManageProperties;

import PropertyMarketPlaceSystem.ManageProperties.ManageProperties;
import PropertyMarketPlaceSystem.ManageUserAccounts.ManageUserAccounts;
import PropertyMarketPlaceSystem.DataLayer.ManagePropertiesDL;
import PropertyMarketPlaceSystem.DataLayer.ManageUserAccountsDL;
import PropertyMarketPlaceSystem.DataLayer.Models.Property;
import PropertyMarketPlaceSystem.DataLayer.Models.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TestConsole {

	private final PrintStream originalOut = System.out;
	private ByteArrayOutputStream outContent;

	@BeforeEach
	void setUp() {
		outContent = new ByteArrayOutputStream();
		System.setOut(new PrintStream(outContent));
	}

	@AfterEach
	void tearDown() {

		System.setOut(originalOut);
	}

	@Test
	/**
	 * Verify that accessing the manage properties menu abruptly exits
	 * returning an error message if the active session is not established.
	 */
	void run_whenNotLoggedIn_shouldShowAccessErrorAndReturn() {
		StubUserBL stubUserBL = new StubUserBL();
		stubUserBL.setSession(null, false);
		StubPropertiesBL stubPropertiesBL = new StubPropertiesBL(stubUserBL);
		Scanner scanner = new Scanner(new ByteArrayInputStream(new byte[0]));

		stubPropertiesBL.run(scanner);

		String output = outContent.toString();
		assertTrue(output.contains("You must be logged in to manage properties."));
		assertEquals(0, stubPropertiesBL.getMyPropertiesCalls);
	}

	@Test
	/**
	 * Verify choosing option "0" allows the user to exit cleanly 
	 * returning to the previous main menu cleanly without triggering BL actions.
	 */
	void run_whenLoggedInAndChoiceZero_shouldExitWithoutCallingBusinessActions() {
		StubUserBL stubUserBL = new StubUserBL();
		stubUserBL.setSession(new User("Normal", "normal@example.com", "hash", "33445566", false), true);
		StubPropertiesBL stubPropertiesBL = new StubPropertiesBL(stubUserBL);
		Scanner scanner = new Scanner(new ByteArrayInputStream("0\n".getBytes()));

		stubPropertiesBL.run(scanner);

		String output = outContent.toString();
		assertTrue(output.contains("Returning to main menu..."));
		assertEquals(0, stubPropertiesBL.getMyPropertiesCalls);
		assertFalse(stubPropertiesBL.addCalled);
		assertFalse(stubPropertiesBL.updateCalled);
		assertFalse(stubPropertiesBL.deleteCalled);
	}

	@Test
	/**
	 * Verify an admin choosing "5" correctly accesses the manage all properties
	 * list view directly triggering the respective target method on the properties business layer.
	 */
	void run_whenAdminChoosesManageAll_shouldCallGetAllProperties() {
		StubUserBL stubUserBL = new StubUserBL();
		stubUserBL.setSession(new User("Admin", "admin@example.com", "hash", "33445566", true), true);
		StubPropertiesBL stubPropertiesBL = new StubPropertiesBL(stubUserBL);
		Scanner scanner = new Scanner(new ByteArrayInputStream("5\n0\n".getBytes()));

		stubPropertiesBL.run(scanner);

		String output = outContent.toString();
		assertEquals(1, stubPropertiesBL.getAllPropertiesCalls);
		assertTrue(output.contains("No properties found in the system."));
	}

	@Test
	/**
	 * Verify that selecting the 1st option directly fetches all listed
	 * properties owned by the active logged-in user context.
	 */
	void run_whenListMyProperties_shouldCallGetMyProperties() {
		StubUserBL stubUserBL = new StubUserBL();
		stubUserBL.setSession(new User("Owner", "owner@example.com", "hash", "33445566", false), true);
		StubPropertiesBL stubPropertiesBL = new StubPropertiesBL(stubUserBL);
		Scanner scanner = new Scanner(new ByteArrayInputStream("1\n0\n".getBytes()));

		stubPropertiesBL.run(scanner);

		String output = outContent.toString();
		assertEquals(1, stubPropertiesBL.getMyPropertiesCalls);
		assertTrue(output.contains("You have no properties listed."));
	}

	@Test
	/**
	 * Verify that stepping through option "2" logically fills down property configurations 
	 * passing the input sequence safely resulting with correctly creating a new property logic callback.
	 */
	void run_whenAddProperty_withValidInputs_shouldCallAddProperty() {
		StubUserBL stubUserBL = new StubUserBL();
		stubUserBL.setSession(new User("Owner", "owner@example.com", "hash", "33445566", false), true);
		StubPropertiesBL stubPropertiesBL = new StubPropertiesBL(stubUserBL);
		
		// Address: Seef, Type: 1 (SELL), Price: 50000, Bedrooms: 3, Bathrooms: 2, Floors: 1, Category: 1 (HOUSE)
		String inputs = "2\nSeef\n1\n50000\n3\n2\n1\n1\n0\n";
		Scanner scanner = new Scanner(new ByteArrayInputStream(inputs.getBytes()));

		stubPropertiesBL.run(scanner);

		assertTrue(stubPropertiesBL.addCalled);
	}

	@Test
	/**
	 * Verify users bypassing frontend checks manually mapping a restricted choice identifier (e.g. 5) 
	 * halts returning an invalid selection error.
	 */
	void run_whenNormalUserTriesAdminManageAll_shouldShowError() {
		StubUserBL stubUserBL = new StubUserBL();
		stubUserBL.setSession(new User("Owner", "owner@example.com", "hash", "33445566", false), true);
		StubPropertiesBL stubPropertiesBL = new StubPropertiesBL(stubUserBL);
		
		String inputs = "5\n0\n";
		Scanner scanner = new Scanner(new ByteArrayInputStream(inputs.getBytes()));

		stubPropertiesBL.run(scanner);
		
		String output = outContent.toString();
		assertTrue(output.contains("Invalid choice. Please try again."));
		assertEquals(0, stubPropertiesBL.getAllPropertiesCalls);
	}

	@Test
	/**
	 * Verify entering prompt "4" (delete) stops processing deletion inputs
	 * if the stub properties business layer denotes no properties are stored.
	 */
	void run_whenDeleteProperty_withNoOwnedProperties_shouldShowInfoAndExit() {
		StubUserBL stubUserBL = new StubUserBL();
		stubUserBL.setSession(new User("Owner", "owner@example.com", "hash", "33445566", false), true);
		StubPropertiesBL stubPropertiesBL = new StubPropertiesBL(stubUserBL); // Returns empty properties
		
		String inputs = "4\n0\n";
		Scanner scanner = new Scanner(new ByteArrayInputStream(inputs.getBytes()));

		stubPropertiesBL.run(scanner);
		
		String output = outContent.toString();
		assertTrue(output.contains("You have no properties to delete."));
		assertFalse(stubPropertiesBL.deleteCalled);
	}

	@Test
	void run_whenAddTypeIsInvalid_shouldReadTheFullSubmission() throws Exception {
		StubUserBL stubUserBL = new StubUserBL();
		stubUserBL.setSession(new User("Owner", "owner@example.com", "hash", "33445566", false), true);
		ManageProperties manageProperties = new ManageProperties(new ManagePropertiesDL(), stubUserBL);

		String inputs = "2\nSeef\ninvalid\n50000\n3\n2\n1\n1\n1\n0\n";
		try (Scanner scanner = new Scanner(inputs)) {
			manageProperties.run(scanner);
		}

		String output = outContent.toString();
		assertTrue(output.contains("Enter category: "));
		assertTrue(output.indexOf("Enter category: ") < output.indexOf("Invalid choice."));
		assertTrue(output.contains("You have no properties listed."));
		assertTrue(manageProperties.getMyProperties().isEmpty());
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

	private static class StubPropertiesBL extends ManageProperties {
		int getMyPropertiesCalls;
		int getAllPropertiesCalls;
		boolean addCalled;
		boolean updateCalled;
		boolean deleteCalled;

		StubPropertiesBL(ManageUserAccounts userBusinessLayer) {
			super(new ManagePropertiesDL(), userBusinessLayer);
		}

		@Override
		public List<Property> getMyProperties() {
			getMyPropertiesCalls++;
			return new ArrayList<>();
		}

		@Override
		public List<Property> getAllProperties() {
			getAllPropertiesCalls++;
			return new ArrayList<>();
		}

		@Override
		public boolean addProperty(String address, String price, String bedrooms, String bathrooms,
								   String floors, String type, String category) {
			addCalled = true;
			return true;
		}

		@Override
		public boolean updateProperty(String id, String address, String price, String bedrooms,
									  String bathrooms, String floors, String category) {
			updateCalled = true;
			return true;
		}

		@Override
		public boolean deleteProperty(String id, String confirmation) {
			deleteCalled = true;
			return true;
		}
	}

}
