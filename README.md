
# Classroom Rental Application

## 1. Project Overview

A facility management company owns 20 training classrooms
of different sizes.

These classrooms can be rented by companies and individual
customers.

The application allows users to search for available classrooms,
create bookings and manage reservations.

The system must prevent double bookings and protect customer
information.

## 2. Project Objectives

- Develop a Java console-based application.
- Apply Object-Oriented Programming principles.
- Connect Java with MySQL using JDBC.
- Perform database CRUD operations.
- Apply business rules and input validation.
- Use Java Collections, Lambda Expressions and Stream API.
- Handle exceptions appropriately.
- Perform manual testing and JUnit testing.
- Use Git and GitHub for version control.

## 3. Functional Requirements

1. Register individual and corporate customers.
2. Manage 20 classrooms, including name, capacity, equipment and accessibility.
3. Search available classrooms by date, time, capacity, equipment and accessibility.
4. Create new bookings for customers.
5. Add optional comments to bookings.
6. Prevent double bookings.
7. View bookings for a specific classroom.
8. View bookings for a specific customer.
9. View all upcoming bookings.
10. Store and retrieve data using SQL and JDBC.
11. Interact with the application through a console menu.

## 4. Technologies Used

| Technology | Purpose |
|---|---|
| Java | Application development |
| MySQL | Database management |
| JDBC | Java database connectivity |
| Maven | Dependency and project management |
| JUnit 5 | Unit testing |
| IntelliJ IDEA | Development environment |
| MySQL Workbench | Database development |
| Git | Version control |
| GitHub | Source code management |
| Mermaid | UML diagrams |

## 5. User Roles

The application supports three user roles:

- ADMIN
- COMPANY_USER
- INDIVIDUAL_USER

### Administrator

The administrator can:

- View, add, update and delete classrooms.
- View, add, update and delete equipment.
- Assign equipment to classrooms.
- Remove equipment from classrooms.
- View registered customers.
- View bookings by classroom.
- View bookings by customer.
- View all upcoming bookings.

### Individual and Corporate Customers

Customers can:

- Register a new account.
- Log in to the application.
- View classrooms.
- Search for available classrooms.
- Create classroom bookings.
- Add optional booking comments.
- View their own bookings.
- Log out of the application.

## 6. Application Architecture

The application uses a layered architecture.

Each layer has its own responsibility. This makes the application
easier to understand, maintain and test.

```mermaid
flowchart TD
    A["Application Layer"] --> B["Service Layer"]
    B --> C["DAO Interfaces"]
    C --> D["DAO Implementations"]
    D --> E["JDBC Database Connection"]
    E --> F[("MySQL Database")]

    A -.-> G["Domain Model"]
    B -.-> G
    D -.-> G
```

### Layer Responsibilities

| Layer | Responsibility |
|---|---|
| Application | Console menus and user interaction |
| Service | Business logic and validation |
| DAO | Defines database operations |
| DAO Implementation | SQL and JDBC operations |
| Model | Represents application objects |
| Config | Database connection |
| Enums | Customer types and user roles |

## 7. UML Class Diagrams

The UML diagrams show the application classes, attributes,
methods and relationships.

The diagrams are simplified for readability.

### 7.1 Domain Model Class Diagram

```mermaid
classDiagram

class Customer {
    -int customerId
    -CustomerType customerType
    -String name
    -String email
    -String phone
    -String organisationName
}

class UserAccount {
    -int userId
    -Customer customer
    -Role role
    -String fullName
    -String email
    -String password
}

class Role {
    -int roleId
    -RoleType roleName
}

class Classroom {
    -int classroomId
    -String name
    -int capacity
    -boolean accessible
    -List~Equipment~ equipment
    +addEquipment(Equipment equipment)
}

class Equipment {
    -int equipmentId
    -String name
}

class Booking {
    -int bookingId
    -Customer customer
    -UserAccount userAccount
    -Classroom classroom
    -LocalDate bookingDate
    -LocalTime startTime
    -LocalTime endTime
    -String comments
}

class CustomerType {
    <<enumeration>>
    INDIVIDUAL
    CORPORATE
}

class RoleType {
    <<enumeration>>
    ADMIN
    COMPANY_USER
    INDIVIDUAL_USER
}

Customer "0..1" -- "0..*" UserAccount
Role "1" -- "0..*" UserAccount
Customer "1" -- "0..*" Booking
UserAccount "1" -- "0..*" Booking
Classroom "1" -- "0..*" Booking
Classroom "0..*" -- "0..*" Equipment

Customer --> CustomerType
Role --> RoleType
```

### Domain Model Relationships

| Relationship | Type | Description |
|---|---|---|
| Customer and Booking | One-to-many | One customer can have many bookings |
| Classroom and Booking | One-to-many | One classroom can have many bookings |
| UserAccount and Booking | One-to-many | One user can create many bookings |
| Role and UserAccount | One-to-many | Many users can have the same role |
| Customer and UserAccount | One-to-many | A customer can have multiple user accounts |
| Classroom and Equipment | Many-to-many | Many classrooms can have the same equipment types |

An administrator account does not need to be connected to a customer.

### 7.2 DAO Layer Class Diagram

DAO stands for Data Access Object.

DAO interfaces define database operations.
DAO implementation classes contain SQL and JDBC code.

```mermaid
classDiagram

class CustomerDAO {
    <<interface>>
}

class UserAccountDAO {
    <<interface>>
}

class RoleDAO {
    <<interface>>
}

class ClassroomDAO {
    <<interface>>
}

class EquipmentDAO {
    <<interface>>
}

class BookingDAO {
    <<interface>>
}

class DatabaseConnection {
    +getConnection() Connection
}

CustomerDAO <|.. CustomerDAOImpl
UserAccountDAO <|.. UserAccountDAOImpl
RoleDAO <|.. RoleDAOImpl
ClassroomDAO <|.. ClassroomDAOImpl
EquipmentDAO <|.. EquipmentDAOImpl
BookingDAO <|.. BookingDAOImpl

CustomerDAOImpl ..> DatabaseConnection
UserAccountDAOImpl ..> DatabaseConnection
RoleDAOImpl ..> DatabaseConnection
ClassroomDAOImpl ..> DatabaseConnection
EquipmentDAOImpl ..> DatabaseConnection
BookingDAOImpl ..> DatabaseConnection
```

The DAO layer supports database operations such as:

- Save records.
- Find records.
- Update records.
- Delete records where allowed.
- Search available classrooms.
- Check overlapping bookings.

### 7.3 Service Layer Class Diagram

The service layer contains business logic and validation.

```mermaid
classDiagram

class CustomerService {
    +registerCustomer()
    +findById()
    +findByEmail()
    +findAllCustomers()
}

class AuthService {
    +register()
    +login()
}

class ClassroomService {
    +addClassroom()
    +findById()
    +findByName()
    +findAllClassrooms()
    +findByCapacity()
    +findAccessibleClassrooms()
    +findAvailableRooms()
    +updateClassroom()
    +deleteClassroom()
    +addEquipment()
    +removeEquipment()
}

class EquipmentService {
    +addEquipment()
    +findById()
    +findByName()
    +findAllEquipment()
    +findByClassroomId()
    +updateEquipment()
    +deleteEquipment()
}

class BookingService {
    +createBooking()
    +findById()
    +findAllBookings()
    +findByClassroomId()
    +findByCustomerId()
    +findUpcomingBookings()
    +updateComments()
}

CustomerService --> CustomerDAO

AuthService --> CustomerService
AuthService --> CustomerDAO
AuthService --> UserAccountDAO
AuthService --> RoleDAO

ClassroomService --> ClassroomDAO
ClassroomService --> BookingDAO

EquipmentService --> EquipmentDAO

BookingService --> BookingDAO
BookingService --> CustomerDAO
BookingService --> ClassroomDAO
BookingService --> UserAccountDAO
```

### Service Responsibilities

| Service | Responsibility |
|---|---|
| CustomerService | Customer registration and validation |
| AuthService | Account registration and login |
| ClassroomService | Classroom management and availability |
| EquipmentService | Equipment management |
| BookingService | Booking management and validation |

### 7.4 Application Layer Class Diagram

The application layer handles console menus and user input.

```mermaid
classDiagram

class Main {
    +main()
}

class ConsoleApplication {
    +start()
    -displayWelcomeMenu()
    -login()
    -register()
}

class InputHelper {
    +readString()
    +readInt()
    +readDate()
    +readTime()
    +readYesNo()
}

class AdminMenu {
    +start()
    -manageClassrooms()
    -manageEquipment()
    -viewCustomers()
    -viewBookingsByRoom()
    -viewBookingsByCustomer()
    -viewUpcomingBookings()
}

class CustomerMenu {
    +start()
    -viewClassrooms()
    -searchAvailableRooms()
    -createBooking()
    -viewMyBookings()
}

Main --> ConsoleApplication
Main ..> DatabaseConnection

ConsoleApplication --> AuthService
ConsoleApplication --> InputHelper
ConsoleApplication --> AdminMenu
ConsoleApplication --> CustomerMenu

AdminMenu --> InputHelper
AdminMenu --> ClassroomService
AdminMenu --> EquipmentService
AdminMenu --> CustomerService
AdminMenu --> BookingService

CustomerMenu --> InputHelper
CustomerMenu --> ClassroomService
CustomerMenu --> EquipmentService
CustomerMenu --> BookingService
```

## 8. Database Design

Database name: `classroom_booking_db`

The application uses MySQL to store and retrieve data.

### Database Tables

| Table | Description |
|---|---|
| customers | Stores customer information |
| role | Stores available user roles |
| user_account | Stores user account information |
| classroom | Stores classroom information |
| equipment | Stores equipment information |
| classroom_equipment | Connects classrooms and equipment |
| booking | Stores classroom reservations |

### Database Relationships

```mermaid
erDiagram

    CUSTOMERS o|--o{ USER_ACCOUNT : has
    ROLE ||--o{ USER_ACCOUNT : defines
    CUSTOMERS ||--o{ BOOKING : makes
    USER_ACCOUNT ||--o{ BOOKING : creates
    CLASSROOM ||--o{ BOOKING : receives
    CLASSROOM ||--o{ CLASSROOM_EQUIPMENT : contains
    EQUIPMENT ||--o{ CLASSROOM_EQUIPMENT : assigned
```

The database uses:

- Primary keys.
- Foreign keys.
- Unique constraints.
- Auto-increment IDs.
- Prepared statements through JDBC.
- Transactions for booking creation.

## 9. Project Structure

```text
Project1classroom-rental-app/
|
|-- README.md
|
|-- Project1classroom-rental-app/
    |
    |-- sql/
    |
    |-- src/
    |   |-- main/
    |   |   |-- java/
    |   |       |-- lexicon/se/
    |   |           |-- application/
    |   |           |-- config/
    |   |           |-- dao/
    |   |           |   |-- impl/
    |   |           |-- enums/
    |   |           |-- model/
    |   |           |-- service/
    |   |           |-- Main.java
    |   |
    |   |-- test/
    |       |-- java/
    |           |-- lexicon/se/
    |               |-- junit/
    |               |-- manualtest/
    |
    |-- pom.xml
```

## 10. Installation and Setup Instructions

### Prerequisites

- Java JDK compatible with the pom.xml configuration.
- IntelliJ IDEA.
- MySQL Server.
- MySQL Workbench.
- Maven support in IntelliJ IDEA.
- Git.

### Step 1: Clone the Repository

```bash
git clone https://github.com/Ezhilarasi28/Project1classroom-rental-app.git
```

### Step 2: Open the Project

Open the cloned repository in IntelliJ IDEA.

Locate the inner Project1classroom-rental-app folder
that contains pom.xml.

Load the Maven project and download the required dependencies.

### Step 3: Set Up the Database

1. Open MySQL Workbench.
2. Connect to MySQL Server.
3. Open the SQL scripts from the sql folder.
4. Execute the SQL scripts in numerical order.
5. Verify that the classroom_booking_db database is created.
6. Verify that the tables and sample data are available.

### Step 4: Configure Database Credentials

The application uses environment variables for database credentials.

In IntelliJ IDEA:

1. Open Run.
2. Select Edit Configurations.
3. Select the Main application configuration.
4. Add the following environment variables:

```text
DB_USER=your_mysql_username
DB_PASSWORD=your_mysql_password
```

Database connection URL:

```text
jdbc:mysql://localhost:3306/classroom_booking_db
```

Do not commit real database passwords to GitHub.

### Step 5: Run the Application

Open Main.java in IntelliJ IDEA.

Run the main method.

The application checks the database connection
and displays the welcome menu.

## 11. Console Menus

### Welcome Menu

```text
1. Login
2. Register
3. Exit
```

### Administrator Menu

```text
1. Manage Classrooms
2. Manage Equipment
3. View Customers
4. View Bookings by Room
5. View Bookings by Customer
6. View Upcoming Bookings
7. Logout
```

### Classroom Management Menu

```text
1. View All Classrooms
2. Add Classroom
3. Update Classroom
4. Delete Classroom
5. Assign Equipment
6. Remove Equipment
7. Back
```

### Equipment Management Menu

```text
1. View All Equipment
2. Add Equipment
3. Update Equipment
4. Delete Equipment
5. Back
```

### Customer Menu

```text
1. View Classrooms
2. Search Available Rooms
3. Create Booking
4. View My Bookings
5. Logout
```

## 12. Booking Workflow

The following diagram shows how a customer creates a booking.

```mermaid
flowchart TD

    A["Customer Login"] --> B["Enter Booking Requirements"]
    B --> C["Search Available Classrooms"]
    C --> D{"Classrooms Available?"}

    D -- No --> E["Display No Available Classrooms"]
    D -- Yes --> F["Select Classroom"]

    F --> G["Enter Optional Comments"]
    G --> H{"Confirm Booking?"}

    H -- No --> I["Cancel Booking"]
    H -- Yes --> J["Validate Booking and Recheck Availability"]

    J --> K{"Booking Valid?"}

    K -- No --> L["Display Error Message"]
    K -- Yes --> M["Save Booking Using JDBC"]

    M --> N["Display Booking Confirmation"]
```

## 13. Business Rules and Validation

### Customer Validation

- Customer name is required.
- Email address must be valid.
- Duplicate email addresses are not allowed.
- Phone number is required.
- Customer type is required.
- Organisation name is required for corporate customers.

### User Account Validation

- Email and password are required.
- Duplicate user email addresses are not allowed.
- Password must contain at least six characters.
- Login credentials must be correct.
- The user role decides which menu is displayed.

### Classroom Validation

- Classroom name is required.
- Duplicate classroom names are not allowed.
- Capacity must be greater than zero.
- Classroom must exist before updating or deleting.
- Classrooms with existing bookings cannot be deleted.

### Equipment Validation

- Equipment name is required.
- Duplicate equipment names are not allowed.
- Equipment must exist before updating or deleting.
- Assigned equipment cannot be deleted through the admin menu.

### Booking Validation

- Customer must exist.
- User account must exist.
- Classroom must exist.
- User account must belong to the customer.
- Booking date cannot be in the past.
- Start time and end time are required.
- End time must be after start time.
- The selected classroom must meet customer requirements.
- Overlapping bookings are not allowed.

## 14. Double-Booking Prevention

The application checks existing bookings before creating
a new booking.

A booking overlaps when:

```text
Existing Start Time < New End Time

AND

Existing End Time > New Start Time
```

The check is performed for the same classroom and booking date.

### Example

| Existing Booking | New Booking | Result |
|---|---|---|
| 09:00 - 12:00 | 10:00 - 11:00 | Rejected |
| 09:00 - 12:00 | 11:00 - 13:00 | Rejected |
| 09:00 - 12:00 | 09:00 - 12:00 | Rejected |
| 09:00 - 12:00 | 08:00 - 09:00 | Allowed |
| 09:00 - 12:00 | 12:00 - 14:00 | Allowed |

The DAO implementation uses a database transaction and
classroom row locking when creating a booking.

This helps prevent conflicting booking requests.

## 15. Java Concepts Used

### Object-Oriented Programming

#### Encapsulation

Private fields, getters and setters are used
to manage object data.

Example: Customer, Classroom and Booking classes.

#### Abstraction

DAO interfaces define database operations
without showing implementation details.

#### Polymorphism

DAO interfaces are used with their implementation classes.

```java
CustomerDAO customerDAO = new CustomerDAOImpl();
```

#### Class Relationships

The application uses relationships between objects.

Examples:

- Customer and Booking.
- Classroom and Equipment.
- UserAccount and Role.

### Java Collections

List and ArrayList are used to manage collections
of customers, classrooms, equipment and bookings.

### Lambda Expressions

Lambda expressions are used to filter and search data.

```text
room -> room.getCapacity() >= capacity
```

### Stream API

Stream API is used for:

- Filtering classrooms by capacity.
- Finding accessible classrooms.
- Filtering bookings.
- Searching equipment.
- Sorting upcoming bookings.

### Method References

Method references are used to make code shorter
and easier to read.

```text
Classroom::isAccessible
```

### Optional

Optional is used when a database record
may or may not exist.

### Java Date and Time API

The application uses:

- LocalDate
- LocalTime
- LocalDateTime

These classes are used to manage booking dates and times.

### Exception Handling

Exception handling is used for:

- Invalid user input.
- Invalid business operations.
- Database connection errors.
- Database operation errors.

The application uses try-with-resources
to close database resources automatically.

## 16. SQL and JDBC

The application uses JDBC to communicate with MySQL.

The following SQL operations are used:

| Operation | SQL Command |
|---|---|
| Create | INSERT |
| Read | SELECT |
| Update | UPDATE |
| Delete | DELETE |

PreparedStatement is used to pass values
to SQL queries safely.

ResultSet is used to read database query results.

DatabaseConnection provides a reusable database connection.

## 17. Testing

The application was tested using manual testing
and JUnit 5.

### 17.1 Manual Testing

Manual testing was performed for:

- Database connection.
- DAO operations.
- Customer registration.
- User login.
- Classroom management.
- Equipment management.
- Classroom availability.
- Booking creation.
- Double-booking prevention.
- Booking searches.
- Console input validation.
- Error handling.

### Service Layer Manual Tests

| Service | Test Cases |
|---|---:|
| CustomerService | 11 |
| AuthService | 11 |
| ClassroomService | 14 |
| EquipmentService | 13 |
| BookingService | 23 |
| Total | 72 |

The service layer manual tests completed successfully.

Additional manual tests were performed for the DAO layer
and console application.

### 17.2 JUnit Testing

JUnit 5 is used to test service layer validation.

Test class:

ClassroomRentalAppTest.java

| Test Category | Number of Tests |
|---|---:|
| Customer validation | 5 |
| Classroom validation | 6 |
| Booking validation | 9 |
| Total | 20 |

### JUnit Test Results

- Total tests: 20
- Passed: 20
- Failed: 0

All 20 JUnit tests passed in IntelliJ IDEA.

### How to Run JUnit Tests

1. Open IntelliJ IDEA.
2. Navigate to src/test/java/lexicon/se/junit.
3. Right-click ClassroomRentalAppTest.java.
4. Select Run ClassroomRentalAppTest.
5. Check the test results.

## 18. Git and GitHub Workflow

Git was used to manage the source code during development.

Separate feature branches were created for different
parts of the application.

| Branch | Purpose |
|---|---|
| master | Main project branch |
| feature/domain-model | Model classes and enums |
| feature/dao-layer | DAO interfaces and implementations |
| feature/service-layer | Business logic and validation |
| feature/application-layer | Console application |
| feature/junit-tests | JUnit testing |

Regular commits with clear commit messages
were used during development.

All five feature branches were merged into the master branch.

```mermaid
flowchart LR

    A["Domain Model"] --> F["master"]
    B["DAO Layer"] --> F
    C["Service Layer"] --> F
    D["Application Layer"] --> F
    E["JUnit Tests"] --> F
```

## 19. Current Limitations

This application was developed for educational purposes.

- The application uses a console-based interface.
- Dummy user passwords are stored as plain text.
- Real passwords and personal customer information
  should not be used.
- Concurrent booking requests have not been tested.
- Payment processing is not included.
- Booking cancellation is not included.

## 20. Future Improvements

Possible future improvements include:

- Password hashing.
- Booking cancellation and modification.
- Online payment integration.
- Graphical user interface.
- REST API using Spring Boot.
- Additional automated tests.

## 21. Learning Outcomes

During this project, I improved my knowledge of:

- Java programming.
- Object-Oriented Programming.
- Application architecture.
- Database design.
- SQL and JDBC.
- Collections and Stream API.
- Lambda expressions.
- Exception handling.
- Manual testing and JUnit testing.
- Git and GitHub.
- Problem-solving and debugging.

## 22. Conclusion

The Classroom Rental Application brings together the Java
concepts learned during the course.

The project demonstrates how to build a database-connected
Java application using layered architecture, business logic,
validation and testing.

This project helped me understand how different parts of
a Java application work together.

---

Developed as part of the Java Software Developer course at Lexicon. 2. Project Objectives

### 2.1 Main Project Objectives

- Manage company and individual customers.
- Manage the 20 classrooms, including capacity, equipment
  and accessibility.
- Search for available classrooms based on customer requirements.
- Create and manage classroom bookings.
- Prevent double bookings and scheduling conflicts.
- Allow optional comments for special requirements.
- View bookings for a specific classroom.
- View bookings for a specific customer.
- View all upcoming bookings.
- Apply object-oriented programming principles.
- Design a UML class diagram with correct relationships.
- Use Java Collections, Stream API and Lambda expressions.
- Create and manage the database using SQL.
- Insert, update, delete and retrieve data.
- Connect the Java application to the database using JDBC.
- Provide a simple console-based application.
- Handle exceptions appropriately.


### 2.2 Additional Functional Objectives

- Allow users to book multiple classrooms based on availability.
- Allow users to book different classrooms at the same time.
- Validate each classroom booking independently.
- Display confirmation for successful bookings.
- Display meaningful messages for rejected bookings.
- Suggest alternative available classrooms.
- Maintain database integrity and consistency.
- Test positive and negative booking scenarios.
- Maintain project documentation.

**Project Status:** Completed successfully with all required features, manual testing, and 20 passing JUnit tests.