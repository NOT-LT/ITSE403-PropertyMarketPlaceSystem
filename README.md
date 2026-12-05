# ITSE403-PropertyMarketPlaceSystem

| Student Name          | Student ID | Use Case                                         | Responsibilities                                                                  |
| --------------------- | ---------- | ------------------------------------------------ | --------------------------------------------------------------------------------- |
| Taha Fadhel A. Jabbar | 202308948  | **UC-1: Manage User Accounts**                   | • Create an account <br> • Login <br> • Reset Password <br> • Manage account info |
| Hasan Hisham Ali      | 202303350  | **UC-2: Search for Properties**                  | • Filter properties                                                               |
| Zuhair Mohammed       | 202308683  | **UC-3: Manage and Compare Favorite Properties** | • Manage favourite properties <br> • Compare two properties                       |
| Ali Mohammed Abbas    | 202309001  | **UC-4: Manage Properties**                      | • List property <br> • Delete property <br> • Modify property                     |

Review Plan: [Click here to view the review plan](./review_plan.md)

## Project Structure
```

├── README.md
├── pom.xml                                                   # Maven configuration file (dependencies, build, testing)
├── src
│   ├── main
│   │   └── java
│   │       └── PropertyMarketPlaceSystem
│   │           ├── Main.java                                 # Program entry point; starts the application and displays the main menu
│   │           ├── ManageUserAccounts/
│   │           │   └── ManageUserAccounts.java              # Account menu, input, and operations
│   │           ├── SearchForProperties/
│   │           │   └── SearchForProperties.java             # Search menu, filters, and property details
│   │           ├── ManageFavouriteProperties/
│   │           │   └── ManageFavouriteProperties.java      # Favorites menu, management, and comparison
│   │           ├── ManageProperties/
│   │           │   └── ManageProperties.java                # Property listing, creation, editing, and deletion
│   │           ├── ManageViewingRequests/
│   │           │   └── ManageViewingRequests.java          # Visit scheduling menu and operations
│   │           ├── DataLayer/                               # In-memory data access and models
│   │           │   ├── Datastore.java
│   │           │   ├── ManageFavouritePropertiesDL.java
│   │           │   ├── ManagePropertiesDL.java
│   │           │   ├── ManageUserAccountsDL.java
│   │           │   ├── ManageViewingRequestsDL.java
│   │           │   ├── SearchForPropertiesDL.java
│   │           │   └── Models/
│   │           │       ├── FavouriteProperty.java
│   │           │       ├── Property.java
│   │           │       ├── User.java
│   │           │       └── ViewingRequest.java
│   │           └── Helpers/
│   │               └── ConsolePrinter.java                  # Formats console output and reads prompted input
│   │
│   └── test
│       └── java
│           ├── RandoopTests/                                # Automatically generated regression tests
│           │   ├── ManageFavouriteProperties
│           │   ├── ManageProperties
│           │   ├── ManageUserAccounts
│           │   └── SearchForProperties
│           └── tests/                                       # Manual unit tests
│               ├── ManageFavouriteProperties
│               ├── ManageProperties
│               ├── ManagerUserAccounts
│               ├── SearchForProperties
│               └── ManageViewingRequests
│
├── target                                                   # Maven build output (ignored in Git)
└── task_distribution.pdf

```

## Build and Run

Use Java 21 and Maven.

```shell
mvn clean verify
java -cp target/classes PropertyMarketPlaceSystem.Main
```

The build runs the handwritten tests and the Randoop regression suites. In the console, each action reads its fields before validating them. Use the ID shown in search results with **View Property Details**. To retry a password reset, select **Reset Password** again and submit the email, old password, and new password together.

## Schedule a Visit

After signing in, choose **Request a visit** from **5. Schedule a Visit** or **2. Search for Properties**. Enter the property ID and a future date and time using day/month/year and 24-hour local time, for example `1/12/2026 16:30`. If the owner has set a visit window, the app shows it before asking for a time. Any future time within the window is valid, including its endpoints.

To respond as an owner, open **Schedule a Visit** and choose **4. View received visit requests**. The app lists the requests for your properties and lets you accept or decline a pending request by ID.

Owners can use **5. Set or change a visit window** or **6. Remove a visit window**. Window changes apply to new requests. Requesters can see their requests and cancel a pending request or an accepted upcoming visit.

Visit requests and visit windows are stored in memory for the current run.
