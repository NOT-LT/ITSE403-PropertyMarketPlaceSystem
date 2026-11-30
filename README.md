# ITSE403-PropertyMarketPlaceSystem

| Student Name          | Student ID | Functionality                                 |
| --------------------- | ---------- | ------------------------------------------------ 
| Taha Fadhel A. Jabbar | 202308948  | **Visit Request Management**                   |
| Hasan Hisham Ali      | 202303350  | **Search for Properties**                  |
| Zuhair Mohammed       | 202308683  | Manage and Compare Favorite Properties** | 
| Ali Mohammed Abbas    | 202309001  | **Manage Properties**                      | 


## Testing Coverage Criteria
1. 100% statement coverage
2. At least 80% branch coverage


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
│           └── tests/                                       # Manual unit tests
│               ├── ManageFavouriteProperties
│               ├── ManageProperties
│               ├── ManagerUserAccounts
│               ├── SearchForProperties
│               └── ManageViewingRequests
│
├── target                                                   # Maven build output (ignored in Git)

```

## Build and Run

Use Java 21 and Maven.

```shell
mvn clean verify
java -cp target/classes PropertyMarketPlaceSystem.Main
```
