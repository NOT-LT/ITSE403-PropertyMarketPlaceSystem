package PropertyMarketPlaceSystem;

import PropertyMarketPlaceSystem.ManageFavouriteProperties.ManageFavouriteProperties;
import PropertyMarketPlaceSystem.ManageProperties.ManageProperties;
import PropertyMarketPlaceSystem.ManageUserAccounts.ManageUserAccounts;
import PropertyMarketPlaceSystem.SearchForProperties.SearchForProperties;
import PropertyMarketPlaceSystem.ManageViewingRequests.ManageViewingRequests;
import PropertyMarketPlaceSystem.DataLayer.ManageFavouritePropertiesDL;
import PropertyMarketPlaceSystem.DataLayer.ManagePropertiesDL;
import PropertyMarketPlaceSystem.DataLayer.ManageUserAccountsDL;
import PropertyMarketPlaceSystem.DataLayer.ManageViewingRequestsDL;
import PropertyMarketPlaceSystem.DataLayer.SearchForPropertiesDL;
import PropertyMarketPlaceSystem.DataLayer.Models.User;
import PropertyMarketPlaceSystem.Helpers.ConsolePrinter;

import java.time.Clock;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * Entry point of the Property Marketplace System.
 * Connects the five features to the data layer and drives the main menu loop.
 * Routes the user to the appropriate feature module based on their selection.
 */
public class Main {

    // Pass each data-layer dependency to the feature that uses it.
    private static final ManageUserAccounts manageUserAccounts = new ManageUserAccounts(new ManageUserAccountsDL());
    private static final SearchForProperties searchForProperties = new SearchForProperties(new SearchForPropertiesDL());
    private static final ManageFavouriteProperties manageFavouriteProperties =
            new ManageFavouriteProperties(new ManageFavouritePropertiesDL());
    private static final ManagePropertiesDL propertiesDL = new ManagePropertiesDL();
    private static final ManageProperties manageProperties = new ManageProperties(propertiesDL, manageUserAccounts);
    private static final ManageViewingRequests manageViewingRequests =
            new ManageViewingRequests(new ManageViewingRequestsDL(), propertiesDL, manageUserAccounts, Clock.systemDefaultZone());

    /**
     * Starts the application and displays the main menu in a loop until the user exits.
     * Handles invalid input gracefully without crashing.
     */
    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        ConsolePrinter.title("The Property Marketplace System");

        while (running) {
            try {
                ConsolePrinter.print("");
                ConsolePrinter.print("┌─ 1. Manage User Accounts ──────────────────────────────────────────────────┐");
                ConsolePrinter.print("│  Create Account   Login/Logout   Reset Password   Manage Account & Info    │");
                ConsolePrinter.print("└────────────────────────────────────────────────────────────────────────────┘");
                ConsolePrinter.print("┌─ 2. Search For Properties ─────────────────────────────────────────────────┐");
                ConsolePrinter.print("│  Search by Filter   Search by Keyword   Advanced Search   Request a visit  │");
                ConsolePrinter.print("└────────────────────────────────────────────────────────────────────────────┘");
                ConsolePrinter.print("┌─ 3. Manage and Compare Favorite Properties ────────────────────────────────┐");
                ConsolePrinter.print("│  View Favorites   Add Favorite   Remove Favorite   Compare                 │");
                ConsolePrinter.print("└────────────────────────────────────────────────────────────────────────────┘");
                ConsolePrinter.print("┌─ 4. Manage Properties ─────────────────────────────────────────────────────┐");
                ConsolePrinter.print("│  Add Property   Edit Property   Delete Property                            │");
                ConsolePrinter.print("└────────────────────────────────────────────────────────────────────────────┘");
                ConsolePrinter.print("┌─ 5. Schedule a Visit ──────────────────────────────────────────────────────┐");
                ConsolePrinter.print("│  Request a visit   Review visit requests   Set visit availability          │");
                ConsolePrinter.print("└────────────────────────────────────────────────────────────────────────────┘");
                ConsolePrinter.print("  0. Exit");

                int choice = Integer.parseInt(ConsolePrinter.prompt(scanner, "\nSelect an option: ").trim());

                switch (choice) {
                    case 1:
                        manageUserAccounts.run(scanner);
                        break;
                    case 2:
                        searchForProperties.run(scanner, manageViewingRequests::requestVisitPrompt);
                        break;
                    case 3:
                        User currentUser = manageUserAccounts.getCurrentUser();
                        if (currentUser == null) {
                            ConsolePrinter.error("Please login first to manage favorite properties.");
                        } else {
                            manageFavouriteProperties.run(scanner, currentUser);
                        }
                        break;
                    case 4:
                        manageProperties.run(scanner);
                        break;
                    case 5:
                        manageViewingRequests.run(scanner);
                        break;
                    case 0: // Exit the system
                        ConsolePrinter.success("Exiting system...");
                        running = false;
                        break;
                    default:
                        ConsolePrinter.error("Invalid option. Please try again.");
                }

            } catch (NumberFormatException e) {
                ConsolePrinter.error("Invalid option. Please enter a number.");
            } catch (NoSuchElementException e) {
                break;
            } catch (Exception e) {
                ConsolePrinter.error("Something went wrong: " + e.getMessage());
            }
        }

        scanner.close();
    }
}
