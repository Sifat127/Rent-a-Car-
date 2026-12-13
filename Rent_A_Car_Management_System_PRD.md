# Rent A Car Management System
## Product Requirements Document

**Document status:** Approved for technical review
**Version:** 1.0
**Prepared:** 14 December 2026
**Product name:** RentWheels (application branding implemented in the source UI)
**Platform:** Java desktop application using Swing

---

## Document Control

| Item | Details |
|---|---|
| Document owner | Rent A Car Management System project |
| Primary audience | Developers, testers, system administrators, academic reviewers |
| Source of truth | Files under `src/`, `data/`, and `Rent-A-Car.jar` |
| Database | No SQL database identified; pipe-delimited text files are used |
| Build system | No Maven or Gradle build file identified |
| Java runtime | Java 25 runtime used for verification; source contains no module/build constraints |
| Current interface | Java Swing with a custom navy/blue theme |

### Version History

| Version | Date | Change |
|---|---|---|
| 1.0 | 2026-12-14 | Initial PRD derived from source inspection |

### Status Definitions

- **Implemented:** Evidence exists in source code.
- **Partial:** Implemented but incomplete or lacking validation/integration.
- **Proposed:** Recommended only; no implementation evidence.
- **Not Identified:** Evidence is unavailable.

## Table of Contents

1. [Executive Summary](#3-executive-summary)
2. [Project Introduction](#4-project-introduction)
3. [Product Overview](#5-product-overview)
4. [Problem Statement](#6-problem-statement)
5. [Project Purpose](#7-project-purpose)
6. [Product Vision and Mission](#8-product-vision-and-mission)
7. [Business Objectives](#9-business-objectives)
8. [Project Scope](#10-project-scope)
9. [Stakeholder Analysis](#11-stakeholder-analysis)
10. [User Roles and Personas](#12-user-roles-and-personas)
11. [Business Requirements](#13-business-requirements)
12. [Functional Requirements](#14-functional-requirements)
13. [Detailed Module Specifications](#15-detailed-module-specifications)
14. [System Architecture](#16-system-architecture)
15. [Component Architecture](#17-component-architecture)
16. [Application Workflows](#18-application-workflows)
17. [UML and System Diagrams](#19-uml-and-system-diagrams)
18. [Data Flow Diagrams](#20-data-flow-diagrams)
19. [Database and Data Design](#21-database-and-data-design)
20. [ER Model](#22-er-model)
21. [User Permissions](#23-user-permissions)
22. [UI/UX Analysis](#24-uiux-analysis)
23. [Technical Stack](#25-technical-stack)
24. [Module Integration](#26-module-integration)
25. [Non-Functional Requirements](#27-non-functional-requirements)
26. [Security Requirements](#28-security-requirements)
27. [Error Handling](#29-error-handling)
28. [Testing Strategy](#30-testing-strategy)
29. [Test Cases](#31-test-cases)
30. [Limitations](#32-project-limitations)
31. [Development Roadmap](#33-development-roadmap)
32. [Success Metrics](#34-success-metrics)
33. [Acceptance Criteria](#35-acceptance-criteria)
34. [Glossary](#36-glossary)
35. [Conclusion](#37-conclusion)

## 3. Executive Summary

The Rent A Car Management System is a Java desktop application for maintaining vehicles, customer accounts, rental bookings, rental returns, bills, reports, and automatic backups. It uses Swing for presentation and in-memory manager classes for business operations. Persistent records are stored in pipe-delimited text files under `data/`.

The application supports two implemented roles: an administrator and a customer. The administrator can manage vehicles and customers, review rentals, process returns, and view reports. Customers can register, log in, browse vehicles, book a vehicle for a positive number of days, review rental history, and update their profile.

The system is operational but not a database-backed enterprise application. It has no Maven/Gradle build configuration, SQL database, network API, payment gateway, encrypted password storage, or formal transaction mechanism.

## 4. Project Introduction

This project demonstrates a complete small-scale rental workflow using Java object-oriented classes and Swing UI components. The entry point is `src/Main.java`. At startup:

1. A theme is initialized.
2. `VehicleManager`, `CustomerManager`, and `RentalManager` are created.
3. Vehicles, customers, and rentals are loaded from text files.
4. An administrator account is created in memory; its password is read from the `RENTWHEELS_ADMIN_PASSWORD` environment variable.
5. `BackupThread` starts as a daemon thread.
6. `LoginFrame` is displayed.

The application is self-contained and intended for local desktop use.

## 5. Product Overview

### 5.1 Product Description

The system centralizes the basic records needed to operate a small vehicle rental business:

- Vehicle inventory and availability
- Customer records and credentials
- Rental activation and completion
- Automatic charge calculation
- Text-file bills
- Live operational reports
- Periodic backup snapshots

### 5.2 Users

| Actual user | Implemented access |
|---|---|
| Administrator | Vehicle, customer, rental, and report workspaces |
| Customer | Vehicle booking, personal rentals, and profile |

### 5.3 Business Value

The product removes the need to maintain separate manual vehicle, customer, and rental lists by providing one desktop workspace and persistent local files.

## 6. Problem Statement

Traditional rental operations often rely on disconnected records, making vehicle availability difficult to determine and rental billing easy to calculate incorrectly. The application addresses these problems by keeping vehicles, customers, and rentals in shared in-memory managers and synchronizing updates to text files.

| Traditional problem | Existing implementation |
|---|---|
| Unclear vehicle availability | Vehicle status is stored as `Available` or `Rented` |
| Manual booking records | `RentalManager.bookVehicle()` creates a rental and updates status |
| Disorganized customer records | `CustomerManager` maintains registered customers |
| Manual return tracking | Rental return changes status and restores vehicle availability |
| Manual charge calculation | `Rental` calculates days and charge from the daily rate |
| Missing bills | `FileHandler.generateBill()` creates a text invoice |
| No operational summary | `ReportsPanel` calculates live counts and completed revenue |

Remaining limitations include lack of concurrency control, payment state, real conflict reservations, and transactional database integrity.

## 7. Project Purpose

The purpose is to provide a functional, maintainable Java desktop prototype for local vehicle-rental operations. It demonstrates:

- Object-oriented domain modeling
- Swing presentation
- In-memory collections
- File persistence
- Role-based navigation
- Basic booking and return workflows

## 8. Product Vision and Mission

**Vision:** A secure, reliable, modern rental operations platform usable by a rental business across vehicles, customers, bookings, billing, reporting, and branches.

**Mission:** Maintain accurate inventory and customer records while making booking and return processing straightforward and auditable.

## 9. Business Objectives

| Objective | Implemented result |
|---|---|
| Centralize rental data | Text files hold vehicles, customers, and rentals |
| Improve availability tracking | Vehicle status changes during booking and return |
| Reduce billing errors | Charge is calculated from rental duration and daily rate |
| Provide customer self-service | Customer registration and vehicle booking |
| Generate operational reports | Live totals, status counts, and completed revenue |
| Protect against local data loss | Periodic copies are stored in `data/backups/` |

## 10. Project Scope

### Implemented

- Administrator authentication
- Customer authentication
- Customer registration
- Vehicle add, update, search, and delete
- Customer update and delete
- Customer rental history
- Customer vehicle booking
- Rental filtering
- Vehicle return processing
- Text bill generation
- Operational reports
- Automatic data backup every five minutes
- Modern Swing sidebar navigation and themed components

### Partial

- Date selection: customers enter duration rather than explicit start/end dates
- Vehicle loading: active rented status is not preserved during startup
- Customer deletion: can delete a customer without database-style foreign-key checks
- Authentication: plain-text credentials and no session abstraction
- Billing: bill text is generated but no payment status or payment collection exists
- Reporting: completed rentals determine revenue; active rental revenue is excluded

### Missing or Not Implemented

- SQL/database persistence
- Password hashing
- Email/SMS notifications
- Online payments
- Digital PDF/print invoice UI
- Maintenance tracking
- GPS or vehicle telemetry
- Multi-user concurrent/server operation
- Role hierarchy beyond Administrator and Customer

### Proposed Improvements

See [Development Roadmap](#33-development-roadmap).

## 11. Stakeholder Analysis

| Stakeholder | Interest | Actual relationship |
|---|---|---|
| Rental administrator | Accurate operations and reports | Implemented user role |
| Rental customer | Booking and profile access | Implemented user role |
| Developer | Maintainable source code | External |
| System administrator | Local runtime, backups, data files | External operational responsibility |
| Business owner | Revenue and fleet visibility | External stakeholder; report consumer |
| Tester | Functional and error validation | External |

## 12. User Roles and Personas

### Administrator

- Administrator ID/name/username are `A001 / Administrator / admin`; the password is supplied through `RENTWHEELS_ADMIN_PASSWORD`. If unset, administrator login is disabled.
- Can view Overview, Vehicles, Customers, and Rentals.
- Can add, update, search, and delete available vehicles.
- Can update and delete eligible customers.
- Can view customer rental history.
- Can process a rental return and create a bill.
- Can view live reports.

### Customer

- Self-registers or is loaded from `data/customers.txt`.
- Can search available vehicle records.
- Can book a vehicle for a positive duration.
- Can view active/completed personal rentals.
- Can update name, phone, and password.

### Role-Permission Matrix

| Capability | Administrator | Customer |
|---|---|---|
| Sign in | Yes | Yes |
| Register customer | No; separate customer registration | Yes |
| Manage vehicles | Yes | No |
| View all customers | Yes | No |
| View all rentals | Yes | No |
| View own rental history | No | Yes |
| Book vehicle | No | Yes |
| Process return | Yes | No |
| Update own profile | No | Yes |
| Update other customers | Yes | No |
| View reports | Yes | No |
| Sign out | Yes | Yes |

## 13. Business Requirements

BR-001: A customer can register only with an available username and non-empty required fields.
BR-002: A vehicle must be `Available` before booking.
BR-003: Booking duration must be an integer greater than zero.
BR-004: A rental return date must be after a rental start date.
BR-005: Booking changes vehicle status to `Rented`.
BR-006: Return changes rental status to `COMPLETED` and vehicle status to `Available`.
BR-007: The charge equals daily rate multiplied by rental days.
BR-008: Rental and vehicle changes must be written to persistent files.
BR-009: Administrator and customer workspaces must remain separated.
BR-010: Data files must be backed up periodically.

## 14. Functional Requirements

| ID | Requirement | Role | Priority | Input | Output | Status |
|---|---|---|---|---|---|---|
| FR-001 | Authenticate administrator | Administrator | High | Username/password/role | Administrator dashboard or error | Implemented |
| FR-002 | Authenticate customer | Customer | High | Username/password/role | Customer dashboard or error | Implemented |
| FR-003 | Register customer | Customer | High | Name, username, password, phone | Customer record and success/error | Implemented |
| FR-004 | Register vehicle | Administrator | High | ID, category, brand, model, registration, daily rate | Vehicle record | Implemented |
| FR-005 | Update vehicle | Administrator | High | Vehicle ID and editable fields | Updated vehicle | Implemented |
| FR-006 | Search vehicle | Administrator/Customer | Medium | Keyword | Filtered table/list | Implemented |
| FR-007 | Delete vehicle | Administrator | High | Selected vehicle | Delete or block when rented | Implemented |
| FR-008 | Update customer | Administrator/Customer | High | Name, phone, password | Updated profile | Implemented |
| FR-009 | Delete customer | Administrator | Medium | Selected customer | Delete eligible customer | Implemented/Partial |
| FR-010 | Book vehicle | Customer | High | Vehicle, positive duration | Rental record, bill, status change | Implemented |
| FR-011 | Calculate rental charge | Customer/Admin | High | Daily rate and duration | Rental days and charge | Implemented |
| FR-012 | Process return | Administrator | High | Selected rental | Completed status and available vehicle | Implemented |
| FR-013 | Generate bill | Administrator/Customer | Medium | Completed/created rental | `data/bills/<id>_bill.txt` | Implemented |
| FR-014 | Filter rentals | Admin/Customer | Medium | All/active/completed | Filtered table | Implemented |
| FR-015 | Customer rental history | Administrator/Customer | Medium | Customer ID or login | Rental details | Implemented |
| FR-016 | Generate reports | Administrator | Medium | Managers/current data | Live report cards | Implemented |
| FR-017 | Back up data | System | Medium | Existing text files | Timestamped backup folder | Implemented |
| FR-018 | Explicit rental start/end date selection | Customer | Medium | Start and end date | Validated booking | Proposed |
| FR-019 | Payment processing | Admin/Customer | High | Payment method/amount | Payment record | Proposed |
| FR-020 | SQL persistence | System | High | CRUD operations | Relational database | Proposed |

## 15. Detailed Module Specifications

### M-001 Authentication and Login

- **Purpose:** Authenticate an administrator or customer.
- **Implementation:** `LoginFrame.java`.
- **Inputs:** username, password, role.
- **Outputs:** dashboard or “Invalid … Credentials” message.
- **Logic:** administrator credentials are matched against an in-memory `Admin`; customers are searched by username.
- **Validation:** role is selected and credentials must match.
- **Persistence:** customer credentials are loaded/saved in `data/customers.txt`.
- **Status:** Implemented, with plain-text credentials.

### M-002 Registration

- **Purpose:** Create a customer account.
- **Implementation:** `RegisterFrame.java`, `CustomerManager.registerCustomer()`.
- **Inputs:** full name, username, password, phone.
- **Outputs:** generated ID in `Cxxx` format or error.
- **Validation:** all fields are required; source checks at least name/phone/form rules.
- **Duplicate prevention:** customer ID or username already exists.
- **Persistence:** `FileHandler.saveCustomers()`.
- **Status:** Implemented.

### M-003 Administrator Dashboard

- **Purpose:** Provide role-specific navigation.
- **Implementation:** `AdminDashboard.java`.
- **Screens:** Overview, Vehicles, Customers, Rentals.
- **Outputs:** switching cards, sign out.
- **Dependencies:** all managers and report panels.
- **Status:** Implemented.

### M-004 Customer Dashboard

- **Purpose:** Provide customer navigation.
- **Implementation:** `CustomerDashboard.java`.
- **Screens:** Available Vehicles, My Rentals, My Profile.
- **Status:** Implemented.

### M-005 Vehicle Management

- **Purpose:** Maintain the vehicle fleet.
- **Implementation:** `VehiclePanel.java`, `VehicleManager.java`, `Vehicle` and subclasses.
- **Features:** add, update, search, show all, delete.
- **Categories:** `Car`, `Bike`, `Truck`.
- **Validation:** non-empty fields, positive daily rate, unique vehicle ID.
- **Persistence:** `data/vehicles.txt`.
- **Status:** Implemented.

### M-006 Customer Management

- **Purpose:** View/update customer records and rental history.
- **Implementation:** `CustomerPanel.java`, `CustomerManager.java`.
- **Features:** search, update, rental history, delete.
- **Delete protection:** active-rental customers are blocked.
- **Persistence:** `data/customers.txt`.
- **Status:** Implemented/Partial.

### M-007 Booking

- **Purpose:** Create a rental for an available vehicle.
- **Implementation:** `AvailableVehiclesPanel.java`, `RentalManager.bookVehicle()`.
- **Inputs:** selected vehicle and duration in whole days.
- **Logic:** status must be `Available`; return date follows rental date; vehicle becomes `Rented`.
- **Output:** rental record, text bill, saved data.
- **Status:** Implemented.

### M-008 Rental Management

- **Purpose:** Review rental records and process returns.
- **Implementation:** `RentalPanel.java`, `RentalManager.java`.
- **Filters:** all, active, completed.
- **Return behavior:** confirmation, status completion, vehicle availability update, bill generation.
- **Status:** Implemented.

### M-009 Customer Rentals

- **Purpose:** Show the signed-in customer’s rental history.
- **Implementation:** `CustomerRentalsPanel.java`.
- **Filters:** all, active, completed.
- **Status:** Implemented.

### M-010 Profile

- **Purpose:** Update customer name, phone, and optional password.
- **Implementation:** `CustomerProfilePanel.java`.
- **Validation:** name and phone must not be empty.
- **Persistence:** `data/customers.txt`.
- **Status:** Implemented.

### M-011 Reports

- **Purpose:** Display live operational totals.
- **Implementation:** `ReportsPanel.java`.
- **Metrics:** total vehicles, available, rented, customers, active rentals, completed rentals, completed revenue.
- **Status:** Implemented.

### M-012 Billing

- **Purpose:** Generate a text-format bill.
- **Implementation:** `FileHandler.generateBill()`.
- **Output:** `data/bills/<RentalId>_bill.txt`.
- **Payment:** no payment method or payment state is modeled.
- **Status:** Partial.

### M-013 Backup

- **Purpose:** Periodically copy core data files.
- **Implementation:** `BackupThread.java`.
- **Interval:** five minutes.
- **Destination:** `data/backups/<timestamp>/`.
- **Lifecycle:** daemon thread.
- **Status:** Implemented.

## 16. System Architecture

The application follows a **presentation/business/data-integration architecture** that is close to a layered Swing desktop design, but it is not a formal MVC framework.

```mermaid
flowchart LR
    U1[Administrator] --> GUI[Swing Presentation Layer]
    U2[Customer] --> GUI
    GUI --> EH[Event Handlers and Dialogs]
    EH --> MGR[Manager Classes]
    MGR --> MODELS[Domain Model Classes]
    EH --> FH[FileHandler]
    FH --> TXT[(Pipe-delimited text files)]
    BT[BackupThread] --> TXT
    FH --> BILLS[Text bill files]
```

### 16.1 Architectural Layers

| Layer | Components | Responsibility |
|---|---|---|
| Presentation | `gui/*.java`, `UITheme` | Frames, panels, tables, dialogs, action listeners |
| Event handling | Action listeners within Swing classes | Capture input and invoke managers |
| Business logic | `manager/*.java`, domain models | CRUD, rental validation, status, calculations |
| Persistence integration | `utility/FileHandler.java` | Read/write text records and bills |
| Local data | `data/*.txt`, backups, bills | Persist application state |

### 16.2 Architectural Advantages

- Simple to compile and run locally.
- Minimal external dependencies.
- Clear separation between Swing and manager/model classes.
- Easy local backup/inspection.

### 16.3 Architectural Limitations

- No formal repository/data-access interface.
- File I/O is mixed with UI-adjacent code.
- No transactions or locking.
- No service/API boundary.
- No formal session/security model.

## 17. Component Architecture

### Entry Point

`Main.main()` initializes managers, loads persistence, creates the administrator using `RENTWHEELS_ADMIN_PASSWORD`, starts backups, and opens the login frame.

### Domain Classes

| Class | Responsibility |
|---|---|
| `User` | Abstract common user fields and role |
| `Admin` | Administrator identity |
| `Customer` | Customer identity and role |
| `Vehicle` | Abstract vehicle properties and status |
| `Car` | Car category |
| `Bike` | Bike category |
| `Truck` | Truck category |
| `Rental` | Customer, vehicle, dates, duration, charge, status |

### Manager Classes

| Class | Responsibility |
|---|---|
| `VehicleManager` | Add/find/update/delete vehicles |
| `CustomerManager` | Register/find/update/delete customers |
| `RentalManager` | Book/find/process/filter rentals |

### Utility Classes

| Class | Responsibility |
|---|---|
| `FileHandler` | Load/save text files and generate bills |
| `BackupThread` | Copy data files every five minutes |

## 18. Application Workflows

### 18.1 Authentication

1. User selects Administrator or Customer.
2. User enters username/password.
3. Administrator matches the in-memory admin configured from `RENTWHEELS_ADMIN_PASSWORD`; if it is unset, admin login is disabled.
4. Customer searches by username and compares password.
5. Success closes the login frame and opens the appropriate dashboard.
6. Failure displays an invalid credentials message.

### 18.2 Vehicle Management

1. Administrator selects a vehicle action.
2. Form values are collected.
3. ID/required fields/rate are validated.
4. Manager adds or updates the vehicle.
5. `FileHandler.saveVehicles()` writes the list.
6. Table refreshes.

### 18.3 Customer Registration

1. Customer enters name, username, password, and phone.
2. Required fields are checked.
3. A `Cxxx` ID is generated.
4. `CustomerManager.registerCustomer()` blocks duplicate ID/username.
5. Customer is saved.

### 18.4 Booking

1. Customer selects a vehicle.
2. Vehicle availability is checked.
3. Customer enters whole-day duration.
4. Rental and return dates are computed from `LocalDate.now()`.
5. Rental charge is calculated.
6. Customer confirms.
7. Rental ID is generated/checked for uniqueness.
8. `RentalManager.bookVehicle()` adds the rental and marks vehicle rented.
9. Rental, vehicle, and bill are saved.

### 18.5 Return

1. Administrator selects an active rental.
2. System rejects already completed rentals.
3. Administrator confirms physical return.
4. Rental status becomes `COMPLETED`.
5. Vehicle status becomes `Available`.
6. Rental and vehicle files are saved.
7. Bill is generated.
8. Rental table refreshes.

## 19. UML and System Diagrams

### 19.1 System Architecture Diagram

```mermaid
flowchart TB
    subgraph Desktop["Desktop Application"]
        Main["Main"]
        GUI["Swing GUI"]
        Managers["Manager Classes"]
        Models["Model Classes"]
        Utility["FileHandler / BackupThread"]
    end
    Admin["Administrator"] --> GUI
    Customer["Customer"] --> GUI
    Main --> GUI
    GUI --> Managers
    Managers --> Models
    GUI --> Utility
    Utility --> Files["data/*.txt"]
    Utility --> Bills["data/bills/*.txt"]
```

### 19.2 Use Case Diagram

```mermaid
flowchart LR
    Admin((Administrator))
    Customer((Customer))

    Admin --> UC1[Login]
    Admin --> UC2[Manage Vehicles]
    Admin --> UC3[Manage Customers]
    Admin --> UC4[View Rentals]
    Admin --> UC5[Process Returns]
    Admin --> UC6[View Reports]

    Customer --> UC7[Register]
    Customer --> UC7a[Login]
    Customer --> UC8[View Vehicles]
    Customer --> UC9[Book Vehicle]
    Customer --> UC10[View Own Rentals]
    Customer --> UC11[Update Profile]
```

### 19.3 Class Diagram

```mermaid
classDiagram
    class User {
        <<abstract>>
        -String userId
        -String fullName
        -String username
        -String password
        -String phone
        +getRole()* String
    }
    class Admin
    class Customer
    class Vehicle {
        <<abstract>>
        -String vehicleId
        -String brand
        -String model
        -String registrationNumber
        -double dailyRate
        -String status
        +getCategory()* String
    }
    class Car
    class Bike
    class Truck
    class Rental {
        -String rentalId
        -LocalDate rentalDate
        -LocalDate returnDate
        -int rentalDays
        -double rentalCharge
        -String status
    }
    class VehicleManager
    class CustomerManager
    class RentalManager

    User <|-- Admin
    User <|-- Customer
    Vehicle <|-- Car
    Vehicle <|-- Bike
    Vehicle <|-- Truck
    Rental --> Customer
    Rental --> Vehicle
    VehicleManager --> Vehicle
    CustomerManager --> Customer
    RentalManager --> Rental
```

### 19.4 ER Diagram

The following is a logical representation of the text-file entities, not a verified relational schema.

```mermaid
erDiagram
    CUSTOMER ||--o{ RENTAL : creates
    VEHICLE ||--o{ RENTAL : "is booked in"
    RENTAL {
        string rentalId PK
        string customerId FK
        string vehicleId FK
        date rentalDate
        date returnDate
        string status
    }
    CUSTOMER {
        string userId PK
        string fullName
        string username UK
        string password
        string phone
    }
    VEHICLE {
        string vehicleId PK
        string category
        string brand
        string model
        string registrationNumber
        double dailyRate
        string status
    }
```

### 19.5 Booking Activity Diagram

```mermaid
flowchart TD
    A[Customer opens Available Vehicles] --> B[Select vehicle]
    B --> C{Status Available?}
    C -->|No| D[Show unavailable message]
    C -->|Yes| E[Enter rental duration]
    E --> F{Duration positive integer?}
    F -->|No| G[Show validation error]
    F -->|Yes| H[Calculate dates and charge]
    H --> I[Display confirmation]
    I --> J{Customer confirms?}
    J -->|No| K[Cancel booking]
    J -->|Yes| L[Generate unique rental ID]
    L --> M[Create rental and mark vehicle rented]
    M --> N[Save rental and vehicle files]
    N --> O[Generate bill]
    O --> P[Refresh table and show success]
```

### 19.6 Authentication Sequence

```mermaid
sequenceDiagram
    actor User
    participant Login as LoginFrame
    participant CM as CustomerManager
    participant Admin as In-memory Admin
    participant UI as Dashboard

    User->>Login: Enter role, username, password
    alt Administrator
        Login->>Admin: Compare credentials
        Admin-->>Login: Match or mismatch
    else Customer
        Login->>CM: findByUsername(username)
        CM-->>Login: Customer or null
        Login->>Login: Compare password
    end
    alt Valid
        Login->>UI: Open role dashboard
    else Invalid
        Login-->>User: Show error
    end
```

### 19.7 Vehicle Booking Sequence

```mermaid
sequenceDiagram
    actor Customer
    participant Panel as AvailableVehiclesPanel
    participant VM as VehicleManager
    participant RM as RentalManager
    participant FH as FileHandler

    Customer->>Panel: Select vehicle and duration
    Panel->>VM: findVehicle(vehicleId)
    VM-->>Panel: Vehicle
    Panel->>Panel: Validate availability/duration
    Panel->>RM: bookVehicle(...)
    RM->>RM: Validate and create Rental
    RM->>RM: Set vehicle Rented
    RM-->>Panel: Rental or null
    Panel->>FH: saveRentals/saveVehicles/generateBill
    Panel-->>Customer: Success and rental ID
```

### 19.8 Vehicle Return Sequence

```mermaid
sequenceDiagram
    actor Admin
    participant RP as RentalPanel
    participant RM as RentalManager
    participant FH as FileHandler

    Admin->>RP: Select rental
    RP->>RM: findRental(rentalId)
    RM-->>RP: Rental
    RP->>RP: Confirm physical return
    RP->>RM: processReturn(rentalId)
    RM->>RM: Set COMPLETED and vehicle Available
    RM-->>RP: Success
    RP->>FH: saveRentals/saveVehicles/generateBill
    RP-->>Admin: Show success
```

## 20. Data Flow Diagrams

### 20.1 Context Diagram

```mermaid
flowchart LR
    Admin[Administrator] -->|Vehicle/customer/rental commands| System[Rent A Car Management System]
    Customer[Customer] -->|Registration, booking, profile| System
    System -->|Reports, bills, confirmations| Admin
    System -->|Rental status, bill, profile confirmation| Customer
    System <--> Files[(Local text files and backups)]
```

### 20.2 Level 1 DFD

```mermaid
flowchart LR
    A[Administrator] --> P1[1.0 Authentication]
    C[Customer] --> P1
    P1 --> P2[2.0 Vehicle Management]
    P1 --> P3[3.0 Customer Management]
    P1 --> P4[4.0 Rental Booking]
    P1 --> P5[5.0 Return Processing]
    P1 --> P6[6.0 Reporting]

    P2 <--> D1[(data/vehicles.txt)]
    P3 <--> D2[(data/customers.txt)]
    P4 <--> D3[(data/rentals.txt)]
    P5 <--> D3
    P5 <--> D1
    P4 <--> D1
    P4 <--> D2
    P5 --> D4[(data/bills/*.txt)]
    P7[7.0 Backup] --> D5[(data/backups/*)]
    D1 --> P7
    D2 --> P7
    D3 --> P7
```

## 21. Database and Data Design

### 21.1 Database Overview

No SQL database or JDBC configuration was identified. The application uses text files as the persistence layer.

| File | Format | Purpose |
|---|---|---|
| `data/vehicles.txt` | `id|category|brand|model|registration|rate|status` | Vehicle records |
| `data/customers.txt` | `id|name|username|password|phone` | Customer credentials and profiles |
| `data/rentals.txt` | `id|customerId|vehicleId|rentalDate|returnDate|status` | Rental records |
| `data/bills/<rentalId>_bill.txt` | Plain text | Bills |
| `data/backups/<timestamp>/` | Copies of core files | Backup snapshots |

### 21.2 Vehicle Record

| Logical field | Text column | Data type | Constraint |
|---|---|---|---|
| Vehicle ID | 1 | String | Unique in `VehicleManager` |
| Category | 2 | String | Car/Bike/Truck from loader; UI offers Van/Truck |
| Brand | 3 | String | Required |
| Model | 4 | String | Required |
| Registration | 5 | String | Required in UI |
| Daily rate | 6 | Double | Positive in UI |
| Status | 7 | String | `Available` or `Rented` in memory |

### 21.3 Customer Record

| Logical field | Text column | Data type | Constraint |
|---|---|---|---|
| Customer ID | 1 | String | Unique in `CustomerManager` |
| Full name | 2 | String | Required |
| Username | 3 | String | Unique and case-insensitive |
| Password | 4 | String | Plain text; required |
| Phone | 5 | String | Required |

### 21.4 Rental Record

| Logical field | Text column | Data type | Constraint |
|---|---|---|---|
| Rental ID | 1 | String | Unique in `RentalManager` |
| Customer ID | 2 | String | Must resolve to loaded customer |
| Vehicle ID | 3 | String | Must resolve to loaded vehicle |
| Rental date | 4 | ISO `LocalDate` | Required |
| Return date | 5 | ISO `LocalDate` | Must be after rental date |
| Status | 6 | String | `ACTIVE` or `COMPLETED` |

## 22. ER Model

The logical relations are:

- A customer can have zero or many rentals.
- A vehicle can have zero or many rentals.
- A rental has exactly one referenced customer and vehicle.
- The file format does not enforce these constraints.

## 23. User Permissions

No formal authorization framework or role object is used beyond separate dashboard construction and UI role selection. A customer cannot open the administrator dashboard through UI navigation, but application classes do not expose a security boundary.

| Resource/action | Administrator | Customer |
|---|---|---|
| Local data files | Indirect through application | Indirect through application |
| Vehicle inventory | CRUD | Read and book |
| Customer list | Read/update/delete/history | Own profile only |
| Rental list | Read/all rentals/process return | Own rentals |
| Reports | Read | No UI |
| Bill files | Generate/read through file system | Generate own bill |

## 24. UI/UX Analysis

### 24.1 UI Technology

- Java Swing
- `JFrame`, `JPanel`, `JTabbedPane/CardLayout`, `JTable`, `JComboBox`, `JTextField`, `JPasswordField`, `JOptionPane`
- Custom `UITheme.java`
- No JavaFX, web frontend, FXML, CSS, or external UI dependency identified

### 24.2 Existing Screens

| Screen | Type | Purpose |
|---|---|---|
| Login | `JFrame` | Admin/customer sign-in and registration entry |
| Registration | `JFrame` | Create customer |
| Administrator workspace | `JFrame` + sidebar | Overview, fleet, customers, rentals |
| Customer workspace | `JFrame` + sidebar | Vehicles, rentals, profile |
| Overview/Reports | `JPanel` | Live metrics |
| Vehicle management | `JPanel` | Search and CRUD dialogs |
| Customer management | `JPanel` | Search/update/delete/history |
| Rental management | `JPanel` | Filter and return |
| Available vehicles | `JPanel` | Browse and book |
| Customer rentals | `JPanel` | Filter personal rentals |
| Profile | `JPanel` | Update details/password |

### 24.3 Navigation

Administrator and customer dashboards use a fixed left sidebar and `CardLayout`. Logout disposes the current dashboard and creates a login frame.

### 24.4 Design System

| Element | Specification |
|---|---|
| Primary navy | `#14213D` |
| Royal blue | `#2563EB` |
| Accent blue | `#3B82F6` |
| Background | `#F8FAFC` |
| Surface | `#FFFFFF` |
| Text | `#0F172A` |
| Muted text | `#64748B` |
| Border | `#E2E8F0` |
| Success | `#16A34A` |
| Warning | `#F59E0B` |
| Error | `#DC2626` |
| Typography | Segoe UI, with 28px headings and 14px body |
| Tables | 42px row height, navy headers, 38px header height |
| Inputs | Light border and 9-12px internal padding |
| Buttons | Bold 13px text, 10-16px padding, hand cursor |

### 24.5 Recommended UX Improvements

- Add explicit calendar date pickers rather than duration-only booking.
- Move destructive actions behind confirmation dialogs consistently.
- Provide accessible labels and keyboard navigation.
- Add empty-state illustrations/messages.
- Add in-form validation instead of only `JOptionPane`.
- Show loading states for future database/network operations.
- Add sort controls and pagination for large lists.
- Preserve tables and scroll positions after updates.

## 25. Technical Stack

| Category | Technology | Purpose | Verification |
|---|---|---|---|
| Language | Java | Application implementation | 26 source `.java` files |
| UI | Java Swing | Desktop interface | `gui/*.java` |
| Data storage | Pipe-delimited text | Local persistence | `data/*.txt`, `FileHandler` |
| Runtime | Java runtime | Execute JAR | Java 25 runtime verified; JAR runtime compatibility previously required rebuilding |
| Build | `javac` and `jar` CLI | Compile and package | No build file identified |
| IDE | VS Code / Java extension | Source development and launch | Environment evidence |
| Version control | Not identified | Not identified | No git repository metadata identified |
| Dependencies | JDK/Swing only | Standard library application | No external JAR dependencies identified |

No `pom.xml`, `build.gradle`, Java module descriptor, SQL driver, or dependency manifest was identified.

## 26. Module Integration

```mermaid
flowchart LR
    Login[LoginFrame] --> CM[CustomerManager]
    Login --> AD[AdminDashboard]
    Login --> CD[CustomerDashboard]
    AD --> VP[VehiclePanel]
    AD --> CP[CustomerPanel]
    AD --> RP[RentalPanel]
    AD --> RP2[ReportsPanel]
    CD --> AV[AvailableVehiclesPanel]
    CD --> CR[CustomerRentalsPanel]
    CD --> PR[CustomerProfilePanel]
    VP --> VM[VehicleManager]
    CP --> CM
    RP --> RM[RentalManager]
    AV --> RM
    AV --> VM
    CR --> RM
    PR --> CM
    Managers[Managers] --> FH[FileHandler]
```

## 27. Non-Functional Requirements

### Verified

| Area | Verified characteristic |
|---|---|
| Performance | In-memory `ArrayList` collections provide small-scale local operations |
| Reliability | Text files and backup snapshots; no transaction guarantees |
| Usability | Swing dialogs and modern sidebar components |
| Maintainability | Package separation and manager/domain classes |
| Compatibility | Desktop JDK, Swing, local filesystem |
| Error handling | `IOException`/`RuntimeException` catches and user dialogs |

### Target Requirements

| Area | Target |
|---|---|
| Performance | Return typical CRUD/search/booking operations within two seconds |
| Reliability | Persist every committed operation atomically or with recovery |
| Security | Hash passwords, restrict file access, authenticate server-side |
| Scalability | Support larger fleets and concurrent users through a database |
| Maintainability | Repository interfaces and automated tests |
| Compatibility | Document one supported Java LTS/runtime |
| Accessibility | Keyboard navigation and readable contrast |
| Availability | Regular backups and restore verification |

## 28. Security Requirements

### Existing

- Administrator/customer role selection
- Credential comparison
- Customer account lookup
- Basic required-field validation
- Confirmation dialogs for sensitive/destructive operations

### Identified Weaknesses

| Requirement | Finding |
|---|---|
| Password storage | Plain text in `data/customers.txt` |
| Password hashing | Not implemented |
| Authorization | UI-only role separation; no security/session boundary |
| SQL injection | Not applicable without SQL |
| Data file protection | No permissions or encryption |
| Session management | No session token or timeout |
| Duplicate concurrency | No file locking |
| Input sanitization | Minimal; pipe characters could corrupt text formats |

### Recommendations

1. Add hashed password storage with a modern algorithm.
2. Persist a migration/rehash indicator.
3. Use a database and server-side role authorization.
4. Protect customer data files using OS permissions.
5. Validate and escape pipe, newline, and control characters.
6. Add audit records for rental and administrative actions.
7. Rotate administrator credentials through a secure configuration mechanism; the application now reads the password from `RENTWHEELS_ADMIN_PASSWORD`.

## 29. Error Handling

| Scenario | Existing behavior | Recommended behavior |
|---|---|---|
| Invalid login | Dialog | Inline and auditable error |
| Missing form field | Dialog | Field-level validation |
| Duplicate vehicle ID | Dialog | Clear duplicate message |
| Duplicate customer ID/username | Dialog | Clear duplicate message |
| Invalid daily rate | NumberFormatException dialog | Numeric validator |
| Invalid rental duration | NumberFormatException/message | Date/duration validator |
| Unavailable vehicle | Dialog | Disabled action/filter |
| Invalid return date | `null` rental | Explicit date validation |
| Completed rental return | Dialog | Prevent button/table action |
| Rented vehicle deletion | Manager returns false | Disable/delete confirmation message |
| Active-rental customer delete | Dialog in updated customer UI | Server/database constraint |
| Missing data file | Skip load | Log and create safely |
| Malformed text row | Skip row in loader | Quarantine/log malformed row |
| File I/O failure | Print to console | User-visible error and retry |
| Backup failure | Print error and continue/interrupt | User-visible health indicator |
| Bill failure | Print error | Explicit save failure |

## 30. Testing Strategy

### Unit Testing

- `Rental` calculation
- `VehicleManager` CRUD
- `CustomerManager` registration/update
- `RentalManager` validation/status
- `FileHandler` parse/save behavior

### Integration Testing

- Login to dashboard
- Booking from UI through manager and files
- Return through UI through bill and status updates
- Backup with live data files

### Functional Testing

- All menus and buttons
- Table refresh/filter behavior
- Confirmation dialogs
- Empty states
- Profile updates

### UI Testing

- 1180×760 layouts
- Dialog size/overlap
- Theme consistency
- Keyboard and focus behavior

### Data and Security Testing

- Malformed text rows
- Missing files
- Duplicate values
- Plain-text credential exposure
- Unauthorized UI/navigation attempts

### User Acceptance Testing

- Administrator workflow
- Customer workflow
- Bill accuracy
- Backup restore

## 31. Test Cases

| Test ID | Module | Scenario | Expected Result | Priority |
|---|---|---|---|---|
| TC-001 | Authentication | Valid admin credentials | Admin dashboard opens | High |
| TC-002 | Authentication | Invalid admin credentials | Error dialog; login remains open | High |
| TC-003 | Authentication | Valid customer credentials | Customer dashboard opens | High |
| TC-004 | Registration | Valid customer data | Customer saved; ID and success displayed | High |
| TC-005 | Registration | Duplicate username | Registration denied | High |
| TC-006 | Registration | Empty required field | Validation error | High |
| TC-007 | Vehicle | Add valid vehicle | Vehicle saved and table refreshes | High |
| TC-008 | Vehicle | Duplicate vehicle ID | Vehicle not added | High |
| TC-009 | Vehicle | Negative daily rate | Validation error | High |
| TC-010 | Vehicle | Delete rented vehicle | Deletion denied | High |
| TC-011 | Vehicle | Update available vehicle | Record and file updated | High |
| TC-012 | Customer | Update name/phone | Customer updated and saved | Medium |
| TC-013 | Customer | Delete active-rental customer | Deletion blocked | High |
| TC-014 | Booking | Select available vehicle and 3 days | ACTIVE rental and ৳ charge equals daily rate × 3 | High |
| TC-015 | Booking | Enter zero duration | Booking denied | High |
| TC-016 | Booking | Enter nonnumeric duration | Validation error | High |
| TC-017 | Booking | Select rented vehicle | Booking denied | High |
| TC-018 | Booking | Generate rental ID | No collision with existing IDs | High |
| TC-019 | Return | Process active rental | COMPLETED; vehicle Available; bill generated | High |
| TC-020 | Return | Process completed rental | Already-completed error | High |
| TC-021 | Bill | Generate bill | Correct rental/customer/vehicle/dates/days/rate/total | High |
| TC-022 | Rental filter | Filter active/completed | Correct rows returned | Medium |
| TC-023 | Reports | Change status or data | Metrics refresh to actual data | High |
| TC-024 | Backup | Wait for interval | Timestamped copies of three data files exist | Medium |
| TC-025 | Startup | Missing data file | Managers start without crash | High |
| TC-026 | Startup | Malformed text row | Row skipped; application remains usable | High |
| TC-027 | Persistence | Save and restart | Records and statuses load correctly | High |
| TC-028 | Profile | Blank name/phone | Update denied | Medium |
| TC-029 | Profile | New password | Password updated and saved | Medium |
| TC-030 | UI | Resize to supported window | No major overlap or clipped controls | Medium |

## 32. Project Limitations

1. Text files do not provide relational constraints or transactions.
2. Passwords are stored in plain text.
3. Startup reloads vehicles as `Available`, regardless of saved status.
4. Rental loading may mark a vehicle rented only by recreated active rentals.
5. There is no payment or payment status model.
6. There is no explicit rental conflict calendar.
7. The UI offers “Van/Truck” while domain/loader recognizes `Truck`.
8. There is no formal test suite in the repository.
9. No Maven/Gradle build configuration or reproducible dependency setup exists.
10. Concurrent instances can overwrite text files.
11. No restore UI exists for backup files.
12. No audit logging exists.
13. The JAR and source should be rebuilt against one documented Java runtime.

## 33. Development Roadmap

### Immediate Improvements

1. Add a documented Java runtime and reproducible build script.
2. Fix vehicle status restoration on startup.
3. Add pipe/newline validation and atomic file writes.
4. Add formal unit tests.
5. Add field-level validation.
6. Add restore and backup health messages.
7. Add customer deletion history constraints.

### Short-Term Development

1. Migrate to SQLite or a relational database.
2. Introduce password hashing.
3. Add explicit rental start and end date selection.
4. Add vehicle reservation/date overlap checks.
5. Add payment status and invoice persistence.
6. Add audit and search logs.
7. Add print/PDF invoice support.
8. Improve report charts and export.

### Long-Term Enhancements

1. Convert to client-server architecture.
2. Add online customer booking.
3. Integrate secure payments.
4. Add email/SMS notifications.
5. Add maintenance, insurance, and GPS tracking.
6. Add branches and employee roles.
7. Add mobile or web applications.

## 34. Success Metrics

| Metric | Target |
|---|---|
| Successful valid authentication | 100% for seeded/registered credentials |
| Invalid authentication rejection | 100% |
| Booking charge accuracy | 100% where rate and duration are valid |
| Vehicle status consistency | No active rental with its vehicle left Available |
| Return consistency | 100% of confirmed returns produce COMPLETED + Available |
| Bill accuracy | All fields match rental/vehicle/customer data |
| Persistence after restart | 100% of valid records reload |
| Malformed row handling | No startup crash |
| Backup | Complete snapshot every five minutes where files exist |
| Navigation | All implemented sidebar entries open correct content |

## 35. Acceptance Criteria

- The JAR/application launches with a documented supported Java runtime.
- Administrator and customer users can reach their own dashboards.
- Invalid credentials are rejected.
- Valid registrations are stored and survive restart.
- Vehicles can be created, viewed, updated, searched, and deleted according to status rules.
- A customer cannot book an unavailable vehicle.
- Valid duration produces correct dates and charge.
- A booking updates vehicle status and persists rental data.
- An administrator can return an active rental.
- A return updates both statuses and generates a bill.
- Reports reflect live manager data.
- Logout returns to login.
- Core text files remain readable after normal CRUD operations.
- No button leaves a documented unhandled crash path.

## 36. Glossary

| Term | Meaning |
|---|---|
| Available | Vehicle can be selected for a new rental |
| Rented | Vehicle is assigned to an active rental |
| ACTIVE | Rental is in progress |
| COMPLETED | Rental return has been processed |
| Daily rate | Charge in BDT for one rental day |
| Rental duration | Number of whole days between rental and return dates |
| Manager | In-memory collection and business-logic class |
| Swing | Java standard desktop UI toolkit |
| Data file | Pipe-delimited text file under `data/` |
| Backup snapshot | Timestamped copy of core data files |
| Bill | Plain-text invoice generated for a rental |

## 37. Conclusion

The Rent A Car Management System is a complete small-scale Swing desktop prototype for vehicle, customer, booking, return, reporting, and local backup operations. The implementation is technically coherent and usable for local academic or operational demonstration, but a production deployment would require database migration, password security, atomic persistence, explicit authorization, payment support, overlap-safe booking, and reproducible build/deployment configuration.
