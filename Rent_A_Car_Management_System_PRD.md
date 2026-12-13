# Rent A Car Management System
## Product Requirements Document

**Document status:** Updated to reflect the implemented Stage 1–4 feature set
**Version:** 2.0
**Prepared:** 14 December 2026
**Product name:** Rent a Car
**Platform:** Java desktop application using Swing

---

## Document Control

| Item | Details |
|---|---|
| Document owner | Rent A Car Management System project |
| Primary audience | Developers, testers, system administrators, academic reviewers |
| Source of truth | Java sources under `src/`, local data under `data/`, and the launcher/build scripts |
| Database | No SQL database identified; pipe-delimited text files are used |
| Build system | Windows PowerShell launcher; no Maven or Gradle build file |
| Java runtime | Java 25 runtime used for verification; source contains no module/build constraints |
| Current interface | Java Swing with the dark cyan/violet `UITheme` design system |

### Version History

| Version | Date | Change |
|---|---|---|
| 1.0 | 2026-12-14 | Initial PRD derived from source inspection |
| 2.0 | 2026-12-14 | Updated for customer booking/loyalty, safe persistence, invoices/CSV, and admin operations |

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

The Rent A Car Management System is a Java desktop application for maintaining a vehicle fleet, customer accounts, rental bookings and returns, promotions, invoices, reports, and automatic backups. It uses themed Swing panels and in-memory manager classes for business operations. Persistent records are stored in backward-compatible pipe-delimited text files under `data/`; file saves use temporary files and replacement moves.

The application supports two roles: an administrator and a customer. Administrators can manage vehicles and customer account restrictions, review rentals, inspect returns, manage promotions, review fleet alerts, and export reports. Customers can register, search/filter vehicles, configure dated bookings with optional drivers/add-ons/promotions, review HTML invoices and rental history, and update their profile. Loyalty points and account restriction status are persisted with customer records.

The system is operational but not a database-backed enterprise application. It has no Maven/Gradle build configuration, SQL database, network API, payment gateway, encrypted password storage, or formal transaction mechanism.

## 4. Project Introduction

This project demonstrates a complete small-scale rental workflow using Java object-oriented classes and Swing UI components. The entry point is `src/Main.java`. At startup:

1. A theme is initialized.
2. `VehicleManager`, `CustomerManager`, `RentalManager`, and `PromoManager` are created.
3. Vehicles, customers, promotions, and rentals are loaded from text files.
4. Vehicle statuses are reconciled against active rentals while preserving vehicles explicitly in maintenance.
5. An administrator account is created in memory; its password is read from the `RENTWHEELS_ADMIN_PASSWORD` environment variable.
6. `BackupThread` starts as a daemon thread.
7. `LoginFrame` is displayed.

The application is self-contained and intended for local desktop use.

## 5. Product Overview

### 5.1 Product Description

The system centralizes the basic records needed to operate a small vehicle rental business:

- Vehicle inventory and availability
- Customer records and credentials
- Rental activation and completion
- Automatic charge calculation
- HTML invoices for browser viewing/printing or browser “Save as PDF”
- Rental and report-summary CSV exports
- Loyalty tiers, points, and customer booking restrictions
- Promo code management and validated booking discounts
- Fleet fitness/service alerts and maintenance status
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
| Unclear vehicle availability | Vehicle status is stored as `Available`, `Rented`, or `Maintenance` |
| Manual booking records | `RentalManager.bookVehicle()` creates a rental and updates status |
| Disorganized customer records | `CustomerManager` maintains registered customers |
| Manual return tracking | Rental return changes status and restores vehicle availability |
| Manual charge calculation | `Rental` calculates days and charge from the daily rate |
| Return charge omissions | Inspection fees and overdue fines are calculated at return |
| Missing customer incentives | Loyalty tier/points are persisted and earned for qualifying returns |
| Limited operational visibility | Reports show fleet alerts, promotions, and completed revenue |
| Manual report preparation | Rental and report-summary data can be exported to CSV |

Remaining limitations include lack of concurrency control, payment state, and transactional database integrity across multiple files.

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
| Reduce billing errors | Base charge is calculated from duration/rate; options, discounts, inspection, and late fees are included in final total |
| Provide customer self-service | Customer registration and vehicle booking |
| Generate operational reports | Live totals, status counts, and completed revenue |
| Manage fleet condition | Fitness expiry, service intervals, and maintenance alerts |
| Encourage repeat use | Loyalty tiers/points and promo-code discounts |
| Reduce manual reporting | HTML invoices and spreadsheet-compatible CSV exports |
| Protect against local data loss | Periodic copies are stored in `data/backups/` |

## 10. Project Scope

### Implemented

- Administrator authentication
- Customer authentication
- Customer registration
- Vehicle add, update, live search/category filter/price sort, maintenance toggle, and delete
- Customer update/delete, blacklist/unblock, and loyalty status
- Customer rental history
- Customer vehicle booking with start date, duration, add-ons, driver option, and promo code
- Rental filtering
- Inspected returns with fuel/damage charges, overdue fees, and loyalty rewards
- HTML invoice generation and browser print/PDF workflow
- Rental and report-summary CSV export with UTF-8 BOM
- Operational reports with fleet alerts, promo management, and final-total revenue
- Fitness-expiry and service-due tracking
- Backward-compatible loading and per-file atomic persistence
- Automatic data backup every five minutes
- Modern themed Swing sidebar navigation, live search, and toast notifications

### Partial

- Authentication uses plain-text customer passwords and has no session abstraction.
- File replacement is atomic per file, but multi-file operations are not database transactions.
- HTML invoices can be printed or saved as PDF by a browser; no native PDF renderer is included.
- Customer deletion is guarded for active rentals, but there is no durable foreign-key/history constraint.
- Payment state and payment collection are not modeled.
- Booking conflict checks cover overlapping active rentals; there is no reservation hold or concurrent-user service.

### Missing or Not Implemented

- SQL/database persistence
- Password hashing
- Email/SMS notifications
- Online payments
- Native PDF generation
- Maintenance history and work-order tracking (current support is status and alert based)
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
- Can view loyalty/account status and flag or unblock eligible customers.
- Can update and delete eligible customers.
- Can view customer rental history.
- Can process an inspected return, apply late/damage/fuel fees, and award loyalty points.
- Can manage promotions, review fleet alerts, open invoices, and export reports.

### Customer

- Self-registers or is loaded from `data/customers.txt`.
- Can search, filter, and sort available vehicles.
- Can book a vehicle for explicit dates/duration with optional driver, add-ons, and valid promo.
- Can view active/completed personal rentals and open invoices.
- Can earn and view loyalty points/tier; blacklisted accounts cannot create new bookings.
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
| Manage promo codes | Yes | Redeem valid codes |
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
BR-007a: The final total includes selected booking options/discounts and any return settlement charges.
BR-008: Rental and vehicle changes must be written to persistent files.
BR-009: Administrator and customer workspaces must remain separated.
BR-010: Data files must be backed up periodically.
BR-011: A blacklisted customer must not create new bookings.
BR-012: Booking totals must account for the selected driver, add-ons, and valid promo discount.
BR-013: Return settlement must include inspection fees and overdue fines before completion.
BR-014: Qualifying on-time returns without damage must award loyalty points.
BR-015: Legacy pipe-delimited rows with fewer columns must continue loading with safe defaults.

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
| FR-010 | Book vehicle | Customer | High | Available vehicle, dates/duration, options | Rental record, invoice, status change | Implemented |
| FR-011 | Calculate rental charge | Customer/Admin | High | Daily rate and duration | Rental days and charge | Implemented |
| FR-012 | Process inspected return | Administrator | High | Active rental, inspection values | Completed status, settlement, vehicle status | Implemented |
| FR-013 | Generate invoice | Administrator/Customer | Medium | Rental record | HTML invoice in `data/bills/` | Implemented |
| FR-014 | Filter rentals | Admin/Customer | Medium | All/active/completed | Filtered table | Implemented |
| FR-015 | Customer rental history | Administrator/Customer | Medium | Customer ID or login | Rental details | Implemented |
| FR-016 | Generate reports | Administrator | Medium | Managers/current data | KPIs, fleet alerts, promo list, CSV export | Implemented |
| FR-017 | Back up data | System | Medium | Existing text files | Timestamped backup folder | Implemented |
| FR-018 | Select rental start date and duration | Customer | Medium | Start date and duration | Validated booking with computed end date | Implemented |
| FR-019 | Payment processing | Admin/Customer | High | Payment method/amount | Payment record | Proposed |
| FR-020 | SQL persistence | System | High | CRUD operations | Relational database | Proposed |
| FR-021 | Search, filter, and sort vehicles live | Admin/Customer | Medium | Query, category, price order | Updated vehicle table | Implemented |
| FR-022 | Prevent restricted customers from booking | Customer | High | Customer account status | Booking blocked with feedback | Implemented |
| FR-023 | Calculate driver, add-on, and promo pricing | Customer | High | Booking options and valid promo | Final booking total | Implemented |
| FR-024 | Track fitness expiry and service interval | Administrator | Medium | Fitness date and rental count | Highlighted fleet alerts | Implemented |
| FR-025 | Maintain customer loyalty and blacklist state | Admin/Customer | Medium | Customer actions and returns | Persisted points/tier/restriction | Implemented |
| FR-026 | Export rental and report data | Administrator | Medium | Current manager data | UTF-8 BOM CSV files | Implemented |
| FR-027 | Load old and extended text-file rows | System | High | Existing or extended records | Safe defaults for absent columns | Implemented |
| FR-028 | Back up promo data | System | Medium | `data/promos.txt` | Timestamped promo snapshot | Implemented |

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
- **Features:** add/update/delete, live search, category filtering, price sorting, maintenance toggle, fitness-expiry and service-due alerts.
- **Categories:** `Car`, `Bike`, `Truck`, `Van`.
- **Validation:** non-empty fields, positive daily rate, unique vehicle ID, optional ISO fitness expiry date.
- **Persistence:** `data/vehicles.txt`.
- **Status:** Implemented.

### M-006 Customer Management

- **Purpose:** View/update customer records and rental history.
- **Implementation:** `CustomerPanel.java`, `CustomerManager.java`.
- **Features:** search, update, rental history, delete, loyalty/tier display, and blacklist/unblock.
- **Delete protection:** customers with active rentals are blocked.
- **Persistence:** `data/customers.txt`.
- **Status:** Implemented/Partial.

### M-007 Booking

- **Purpose:** Create a rental for an available vehicle.
- **Implementation:** `AvailableVehiclesPanel.java`, `RentalManager.bookVehicle()`.
- **Inputs:** available vehicle, start date, duration (1–90 days), driver option, add-ons, optional promo code.
- **Logic:** blacklisted customers and unavailable vehicles are blocked; active-rental date conflicts are checked; fees/discounts update the total live.
- **Output:** rental record, HTML invoice, persisted vehicle/rental data, and optional browser launch.
- **Status:** Implemented.

### M-008 Rental Management

- **Purpose:** Review rental records and process returns.
- **Implementation:** `RentalPanel.java`, `RentalManager.java`.
- **Filters:** all, active, completed.
- **Return behavior:** modal inspection records fuel/body condition, validates major-damage fee, calculates overdue days and late fee, updates final total/status, restores vehicle availability while preserving maintenance, and awards 10 points for on-time undamaged returns.
- **Actions:** view/print invoice and export rental CSV.
- **Status:** Implemented.

### M-009 Customer Rentals

- **Purpose:** Show the signed-in customer’s rental history.
- **Implementation:** `CustomerRentalsPanel.java`.
- **Filters:** all, active, completed.
- **Actions:** generate/open HTML invoices.
- **Status:** Implemented.

### M-010 Profile

- **Purpose:** Update customer name, phone, and optional password.
- **Implementation:** `CustomerProfilePanel.java`.
- **Validation:** name and phone must not be empty.
- **Loyalty card:** tier, points/progress, and account-restriction status.
- **Persistence:** `data/customers.txt`.
- **Status:** Implemented.

### M-011 Reports

- **Purpose:** Display live operational totals.
- **Implementation:** `ReportsPanel.java`.
- **Metrics:** total/available/rented vehicles, customers, active/completed rentals, and completed revenue from final totals.
- **Operations:** live maintenance/fitness/service alerts, promo creation/toggling, and summary CSV export.
- **Status:** Implemented.

### M-012 Billing

- **Purpose:** Generate a print-ready HTML invoice for booking and updated return settlement.
- **Implementation:** `InvoiceGenerator.java`; legacy text bills remain available through `FileHandler.generateBill()`.
- **Output:** `data/bills/<RentalId>_invoice.html`; browser may print or save as PDF.
- **CSV:** `CsvExporter.java` writes rental and report-summary CSV using UTF-8 BOM and RFC 4180 escaping.
- **Payment:** no payment method or payment state is modeled.
- **Status:** Partial.

### M-013 Backup

- **Purpose:** Periodically copy core data files.
- **Implementation:** `BackupThread.java`.
- **Interval:** five minutes.
- **Destination:** `data/backups/<timestamp>/`.
- **Coverage:** vehicles, customers, rentals, and promos.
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
    FH --> BILLS[HTML invoices and legacy text bills]
    GUI --> CSV[CSV exports]
```

### 16.1 Architectural Layers

| Layer | Components | Responsibility |
|---|---|---|
| Presentation | `gui/*.java`, `UITheme` | Frames, panels, tables, dialogs, action listeners |
| Event handling | Action listeners within Swing classes | Capture input and invoke managers |
| Business logic | `manager/*.java`, domain models | CRUD, rental validation, status, calculations |
| Persistence integration | `utility/FileHandler.java` | Backward-compatible text reads, atomic per-file writes, and startup status reconciliation |
| Invoice/export | `InvoiceGenerator`, `CsvExporter` | Print-ready HTML invoices and UTF-8 BOM CSV reports |
| Local data | `data/*.txt`, backups, invoices, exports | Persist application state and generated deliverables |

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
| `Customer` | Customer identity, loyalty points/tier, and blacklist state |
| `Vehicle` | Abstract vehicle properties, status, fitness expiry, and rental count |
| `Car` | Car category |
| `Bike` | Bike category |
| `Truck` | Truck category |
| `Van` | Van category |
| `PromoCode` | Code, percentage, expiry date, and active state |
| `Rental` | Customer, vehicle, dates, booking options, totals, inspection notes, status |

### Manager Classes

| Class | Responsibility |
|---|---|
| `VehicleManager` | Add/find/update/delete vehicles |
| `CustomerManager` | Register/find/update/delete customers |
| `RentalManager` | Book/find/process/filter rentals |
| `PromoManager` | Add/find/validate/toggle promo codes |

### Utility Classes

| Class | Responsibility |
|---|---|
| `FileHandler` | Backward-compatible load/save, atomic replacement, status reconciliation |
| `BackupThread` | Copy data files every five minutes |
| `InvoiceGenerator` | Generate and open print-ready HTML invoices |
| `CsvExporter` | Export rental and report-summary CSV files |
| `ToastNotification` | Themed, non-blocking status notifications |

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
3. ID/required fields/rate/category/optional fitness date are validated.
4. Manager adds or updates the vehicle; category, fitness, service, and maintenance details are displayed.
5. `FileHandler.saveVehicles()` writes the list.
6. Table refreshes.

### 18.3 Customer Registration

1. Customer enters name, username, password, and phone.
2. Required fields are checked.
3. A `Cxxx` ID is generated.
4. `CustomerManager.registerCustomer()` blocks duplicate ID/username.
5. Customer is saved.

### 18.4 Booking

1. Customer searches/filters vehicles and selects an available vehicle.
2. Blacklist and current availability are checked.
3. Customer selects a start date and duration (1–90 days); overlapping active rentals are rejected.
4. Customer selects self-drive/driver, optional add-ons, and an optional validated promo.
5. Base, driver, add-on, discount, and final totals update live.
6. Customer confirms; the application generates a unique rental ID and stores the booking options/final total.
7. Vehicle is marked rented and its rental count is incremented.
8. Rental and vehicle data are saved, an HTML invoice is generated, and the customer may open it in a browser.

### 18.5 Return

1. Administrator selects an active rental; completed rentals cannot be returned again.
2. A modal inspection collects fuel level and body condition; major damage requires a non-negative fee.
3. The application calculates overdue days and a late fee of `overdueDays × dailyRate × 1.5`.
4. Fuel, damage, and late fees are added to the existing final total and shown before confirmation.
5. On confirmation, inspection notes and updated total are stored and the rental becomes `COMPLETED`.
6. Vehicle becomes available unless it remains in maintenance.
7. An on-time return with no damage awards 10 loyalty points.
8. Rental, vehicle, and customer files are saved; the HTML invoice is regenerated and may be opened.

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
    Utility --> Bills["HTML invoices and legacy text bills"]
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
    class Customer {
        -int loyaltyPoints
        -boolean blacklisted
        +getLoyaltyTier() String
    }
    class Vehicle {
        <<abstract>>
        -String vehicleId
        -String brand
        -String model
        -String registrationNumber
        -double dailyRate
        -String status
        -LocalDate fitnessExpiryDate
        -int totalRentals
        +getCategory()* String
    }
    class Car
    class Bike
    class Truck
    class Van
    class PromoCode {
        -String code
        -int discountPercent
        -LocalDate expiryDate
        -boolean active
    }
    class Rental {
        -String rentalId
        -LocalDate rentalDate
        -LocalDate returnDate
        -int rentalDays
        -double rentalCharge
        -double finalTotal
        -boolean withDriver
        -String addons
        -String promoCode
        -String inspectionNotes
        -String status
    }
    class VehicleManager
    class CustomerManager
    class RentalManager
    class PromoManager

    User <|-- Admin
    User <|-- Customer
    Vehicle <|-- Car
    Vehicle <|-- Bike
    Vehicle <|-- Truck
    Vehicle <|-- Van
    Rental --> Customer
    Rental --> Vehicle
    PromoManager --> PromoCode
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
    C -->|Yes| E[Choose start date and duration]
    E --> F{Valid dates and duration?}
    F -->|No| G[Show validation error]
    F -->|Yes| H[Select driver, add-ons, promo]
    H --> I[Calculate and display live total]
    I --> J{Customer confirms?}
    J -->|No| K[Cancel booking]
    J -->|Yes| L[Generate unique rental ID]
    L --> M[Create rental and mark vehicle rented]
    M --> N[Save rental and vehicle files]
    N --> O[Generate HTML invoice]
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

    Customer->>Panel: Select vehicle, dates, and options
    Panel->>VM: findVehicle(vehicleId)
    VM-->>Panel: Vehicle
    Panel->>Panel: Validate blacklist, availability, date overlap, and promo
    Panel->>RM: bookVehicle(...)
    RM->>RM: Validate and create Rental
    RM->>RM: Set vehicle Rented
    RM-->>Panel: Rental or null
    Panel->>FH: Save rental/vehicle and generate HTML invoice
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
    RP->>RP: Inspect fuel and body condition
    RP->>RP: Calculate overdue and settlement
    RP->>RP: Set COMPLETED and preserve maintenance
    RP->>FH: Save rental, vehicle, customer and regenerate HTML invoice
    RP-->>Admin: Show settlement and offer invoice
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
    P5 --> D4[(data/bills/*.html)]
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
| `data/vehicles.txt` | `id|category|brand|model|registration|rate|status|fitnessExpiry|totalRentals` | Vehicle records; legacy rows may omit trailing fields |
| `data/customers.txt` | `id|name|username|password|phone|loyaltyPoints|blacklisted` | Customer profiles and account status; legacy rows may omit trailing fields |
| `data/rentals.txt` | `id|customerId|vehicleId|rentalDate|returnDate|status|withDriver|addons|promoCode|finalTotal|inspectionNotes` | Booking, settlement, and inspection records; legacy rows may omit trailing fields |
| `data/promos.txt` | `code|discountPercent|expiryDate|active` | Promo code records |
| `data/bills/<rentalId>_invoice.html` | UTF-8 HTML | Printable invoice and return settlement |
| `data/bills/<rentalId>_bill.txt` | Plain text | Legacy bill output |
| User-selected `*.csv` | UTF-8 with BOM, RFC 4180 quoting | Rental and summary exports |
| `data/backups/<timestamp>/` | Copies of vehicle/customer/rental/promo files | Backup snapshots |

FileHandler sanitizes pipe and line-break characters on save, reads old rows with safe defaults, and writes each text file through a `.tmp` file followed by replacement. Atomicity is per file only; a multi-file booking or return can still be partially persisted if one save fails.

### 21.2 Vehicle Record

| Logical field | Text column | Data type | Constraint |
|---|---|---|---|
| Vehicle ID | 1 | String | Unique in `VehicleManager` |
| Category | 2 | String | `Car`, `Bike`, `Truck`, or `Van` |
| Brand | 3 | String | Required |
| Model | 4 | String | Required |
| Registration | 5 | String | Required in UI |
| Daily rate | 6 | Double | Positive in UI |
| Status | 7 | String | `Available`, `Rented`, or `Maintenance` |
| Fitness expiry | 8 | ISO `LocalDate` or blank | Optional |
| Total rentals | 9 | Integer | Non-negative; service due every tenth rental |

### 21.3 Customer Record

| Logical field | Text column | Data type | Constraint |
|---|---|---|---|
| Customer ID | 1 | String | Unique in `CustomerManager` |
| Full name | 2 | String | Required |
| Username | 3 | String | Unique and case-insensitive |
| Password | 4 | String | Plain text; required |
| Phone | 5 | String | Required |
| Loyalty points | 6 | Integer | Defaults to zero |
| Blacklisted | 7 | Boolean | Defaults to false; blocks new bookings |

### 21.4 Rental Record

| Logical field | Text column | Data type | Constraint |
|---|---|---|---|
| Rental ID | 1 | String | Unique in `RentalManager` |
| Customer ID | 2 | String | Must resolve to loaded customer |
| Vehicle ID | 3 | String | Must resolve to loaded vehicle |
| Rental date | 4 | ISO `LocalDate` | Required |
| Return date | 5 | ISO `LocalDate` | Must be after rental date |
| Status | 6 | String | `ACTIVE` or `COMPLETED` |
| With driver | 7 | Boolean | Defaults to false |
| Add-ons | 8 | String | Defaults to `NONE` |
| Promo code | 9 | String | Defaults to `NONE` |
| Final total | 10 | Double | Defaults to the legacy rental charge |
| Inspection notes | 11 | String | Defaults to `NONE` |

### 21.5 Promo Record

| Logical field | Text column | Data type | Constraint |
|---|---|---|---|
| Code | 1 | String | Stored uppercase and unique |
| Discount | 2 | Integer | Customer booking accepts 1–90%; model clamps to 0–100 |
| Expiry date | 3 | ISO `LocalDate` or blank | Blank means no expiry |
| Active | 4 | Boolean | Must be active and not expired to validate |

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
| Invoice files | Generate/open through application | Generate/open own invoice |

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
| Background | `#090A0F` |
| Navy/sidebar | `#111420` |
| Surface | `#161B2B` |
| Field | `#0D111C` |
| Cyan accent | `#00F0FF` |
| Violet accent | `#9D4EDD` |
| Success | `#39FF14` |
| Warning | `#FCE803` |
| Error | `#FF0055` |
| Text / muted | `#E2E8F0` / `#64748B` |
| Border / alternate row | `#1E293B` / `#141926` |
| Typography | Consolas headings/buttons and Segoe UI body, with installed-font fallbacks |
| Tables | 42px row height, dark rows, cyan headers, status badges |
| Inputs | Dark fields with cyan caret and high-contrast text |
| Feedback | Themed non-blocking toast banners for routine status messages |

### 24.5 Recommended UX Improvements

- Consider a dedicated calendar widget; the current booking dialog provides a start-date spinner and duration selector.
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
| Language | Java | Application implementation | 42 source `.java` files |
| UI | Java Swing | Desktop interface | `gui/*.java` |
| Data storage | Pipe-delimited text | Local persistence | `data/*.txt`, `FileHandler` |
| Runtime | Java runtime | Execute application | Java 25 used for compilation verification |
| Build | `javac`, PowerShell launcher | Compile and run | `run.ps1 -BuildOnly`; `run.bat` launches on Windows |
| IDE | VS Code / Java extension | Source development and launch | Environment evidence |
| Version control | Git/GitHub | Source history and remote hosting | Configured `origin` remote |
| Dependencies | JDK/Swing only | Standard library application | No external JAR dependencies identified |

No `pom.xml`, `build.gradle`, Java module descriptor, SQL driver, or dependency manifest was identified.

## 26. Module Integration

```mermaid
flowchart LR
    Login[LoginFrame] --> CM[CustomerManager]
    Login --> AD[AdminDashboard]
    Login --> CD[CustomerDashboard]
    Login --> PM[PromoManager]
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
    RP2 --> PM
    AV --> RM
    AV --> VM
    AV --> PM
    CR --> RM
    PR --> CM
    Managers[Managers] --> FH[FileHandler]
    RP --> IG[InvoiceGenerator]
    RP2 --> CE[CsvExporter]
    RP --> CE
```

## 27. Non-Functional Requirements

### Verified

| Area | Verified characteristic |
|---|---|
| Performance | In-memory `ArrayList` collections provide small-scale local operations |
| Reliability | Text files and backup snapshots; no transaction guarantees |
| Persistence | Individual files are written through temporary files and replacement moves; legacy shorter rows load with defaults |
| Usability | Responsive Swing sidebars, live filters, structured booking/inspection dialogs, and toast feedback |
| Maintainability | Package separation and manager/domain classes |
| Compatibility | Desktop JDK, Swing, local filesystem |
| Error handling | Save helpers report failure; UI shows operation errors rather than success when a save fails |
| Exports | HTML values are escaped; CSV fields use RFC 4180 quoting and UTF-8 BOM |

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
| Input sanitization | FileHandler replaces pipes and line breaks before writing; passwords remain plain text |

### Recommendations

1. Add hashed password storage with a modern algorithm.
2. Persist a migration/rehash indicator.
3. Use a database and server-side role authorization.
4. Protect customer data files using OS permissions.
5. Continue validating all user input and extend sanitization to other control characters where needed.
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

- Verify manager wiring from login through admin/customer dashboard.
- Round-trip legacy and extended vehicle/customer/rental/promo rows through FileHandler.
- Verify startup reconciliation marks active rentals as rented and preserves maintenance.
- Exercise booking options, promo validation, overlap checks, return settlement, loyalty persistence, invoices, and CSV export.
- Verify backup includes all four persistent record files.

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
- Invoice and settlement accuracy
- Backup restore

### Verification Performed

- `.\run.ps1 -BuildOnly` compiled all project sources successfully with JDK 25.
- Isolated headless smoke checks covered file round-trips, active/maintenance reconciliation, promo validation, overdue calculations, loyalty persistence, CSV BOM/escaping, panel construction, vehicle live filters, maintenance toggle, promo creation, and fleet-alert counts.
- Full interactive desktop acceptance (login and modal confirmation/browser flows) remains a manual verification item.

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
| TC-014 | Booking | Select available vehicle and 3 days with no options | ACTIVE rental and ৳ charge equals daily rate × 3 | High |
| TC-015 | Booking | Enter zero duration | Booking denied | High |
| TC-016 | Booking | Enter nonnumeric duration | Validation error | High |
| TC-017 | Booking | Select rented vehicle | Booking denied | High |
| TC-018 | Booking | Generate rental ID | No collision with existing IDs | High |
| TC-019 | Return | Process active rental | COMPLETED; vehicle Available unless maintained; invoice regenerated | High |
| TC-020 | Return | Process completed rental | Already-completed error | High |
| TC-021 | Invoice | Generate invoice | Correct escaped rental/customer/vehicle/date/options/final-total fields | High |
| TC-022 | Rental filter | Filter active/completed | Correct rows returned | Medium |
| TC-023 | Reports | Change status or data | Metrics refresh to actual data | High |
| TC-024 | Backup | Wait for interval | Timestamped copies of four data files exist | Medium |
| TC-025 | Startup | Missing data file | Managers start without crash | High |
| TC-026 | Startup | Malformed text row | Row skipped; application remains usable | High |
| TC-027 | Persistence | Save and restart | Records and statuses load correctly | High |
| TC-028 | Profile | Blank name/phone | Update denied | Medium |
| TC-029 | Profile | New password | Password updated and saved | Medium |
| TC-030 | UI | Resize to supported window | No major overlap or clipped controls | Medium |
| TC-031 | Vehicle filters | Type keyword/change category/sort | Table updates immediately and category/sort are applied | Medium |
| TC-032 | Blacklist | Blacklisted customer starts a booking | Booking is blocked with an explanatory error | High |
| TC-033 | Booking conflict | Select dates overlapping an active rental | Booking is rejected | High |
| TC-034 | Booking pricing | Add driver, add-ons, and valid promo | Live breakdown and final total include each item/discount | High |
| TC-035 | Promo management | Add duplicate/invalid/valid promo | Invalid promo rejected; valid unique promo persists and validates | High |
| TC-036 | Return | Overdue return with inspection fees | Late, fuel, and damage fees update final total and invoice | High |
| TC-037 | Loyalty | On-time return with no damage, then restart | 10 points are awarded and remain persisted | High |
| TC-038 | Fleet alerts | Maintenance/fitness-expiring/service-due vehicle | Alert row/count and vehicle highlight are shown | Medium |
| TC-039 | Persistence | Load legacy rows with missing new columns | Safe defaults are used without startup failure | High |
| TC-040 | CSV export | Export values with commas/quotes/newlines and BDT | UTF-8 BOM and CSV escaping preserve columns/currency | Medium |
| TC-041 | Invoice | Dynamic customer/vehicle strings contain HTML characters | Invoice escapes values and can be opened when supported | Medium |
| TC-042 | Backup | Wait for interval with promo data present | Vehicle, customer, rental, and promo files are copied | Medium |

## 32. Project Limitations

1. Text files do not provide relational constraints or transactions.
2. Customer passwords are stored in plain text.
3. Atomic replacement applies to each file individually; booking/return changes spanning multiple files are not transactional.
4. There is no payment or payment status model.
5. Conflict checks cover active rentals; there is no reservation-hold lifecycle or concurrent booking service.
6. Maintenance is represented as a status/alert, without maintenance history or work orders.
7. There is no formal automated test suite in the repository.
8. No Maven/Gradle build configuration exists; the Windows PowerShell launcher is the current compile/run path.
9. Concurrent instances can overwrite text files.
10. No restore UI exists for backup files.
11. No audit logging exists.
12. The project is currently compiled with JDK 25; other runtime versions are not certified.

## 33. Development Roadmap

### Immediate Improvements

1. Add a formal automated test suite for model, persistence, booking, and settlement behavior.
2. Add restore verification and backup health reporting.
3. Add durable customer deletion/history constraints.
4. Complete desktop accessibility and interactive acceptance testing.

### Short-Term Development

1. Migrate to SQLite or a relational database.
2. Introduce password hashing.
3. Add a reservation lifecycle and concurrency-safe date availability.
4. Add payment status/collection and audit records.
5. Add database-backed persistence and multi-file transactions.
6. Add native PDF generation if browser printing is insufficient.
7. Improve report charts and fleet maintenance workflows.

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
| Vehicle status consistency | Active rentals reconcile to Rented; Maintenance remains preserved |
| Return consistency | Confirmed returns complete with correct vehicle status and settlement |
| Invoice accuracy | Dynamic invoice fields and final total match stored rental/customer/vehicle data |
| Persistence after restart | 100% of valid records reload |
| Malformed row handling | No startup crash |
| Promo validation | Only active, unexpired promos can be used |
| Loyalty persistence | Qualifying returns award points that survive restart |
| CSV compatibility | UTF-8 BOM and RFC 4180 escaping preserve spreadsheet data |
| Backup | Complete snapshot every five minutes where files exist |
| Navigation | All implemented sidebar entries open correct content |

## 35. Acceptance Criteria

- The application compiles with `run.ps1 -BuildOnly` and launches through `run.bat` or the documented Java commands.
- Administrator and customer users can reach their own dashboards.
- Invalid credentials are rejected.
- Valid registrations are stored and survive restart.
- Vehicles support all four categories, live filters, fitness/service alerts, and maintenance toggling.
- Blacklisted customers and customers selecting overlapping active-rental dates cannot book.
- Booking totals include selected driver, add-ons, and valid promotion discounts.
- A booking updates vehicle status/count, persists rental data, and generates an HTML invoice.
- An administrator can inspect and return an active rental with late/fuel/damage settlement.
- Qualifying on-time undamaged returns award loyalty points and persist them.
- Reports show final-total revenue, fleet alerts, and promo management; CSV exports preserve BDT and quoting.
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
| Fitness expiring | Fitness date is expired or within seven days |
| Service due | Rental count is a positive multiple of ten |
| Loyalty tier | Bronze below 50 points, Silver from 50, Gold from 100 |
| Blacklisted | Customer account is restricted from new bookings |
| Promo code | Active, unexpired discount code applied at booking |
| Final total | Booking total after options/discount and later return adjustments |
| Manager | In-memory collection and business-logic class |
| Swing | Java standard desktop UI toolkit |
| Data file | Pipe-delimited text file under `data/` |
| Backup snapshot | Timestamped copy of core data files |
| Invoice | HTML rental/settlement document that can be printed or saved as PDF by a browser |

## 37. Conclusion

The Rent A Car Management System is a small-scale Swing desktop application for fleet, customer, booking, return settlement, promotions, invoices, reporting, and local backups. The Stage 1–4 feature set is implemented and compiles with the documented JDK. Production deployment would still require password hashing, database-backed transactions and concurrency control, payment support, stronger authorization, and a formal automated test suite.
