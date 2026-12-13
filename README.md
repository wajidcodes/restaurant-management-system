# Restaurant Management System (RESTAURANT)

A professional Point of Sale (POS) application built with Java and JavaFX, designed for efficient restaurant management.

## 🌟 Overview

The Restaurant Management System is a modular application focusing on role-based access control, real-time order management, and detailed financial analytics. It features a modern UI with glassmorphism effects and smooth transitions.

## 🚀 Key Features

- **Role-Based Access Control**: Tailored views and permissions for Owners, Waiters, and Front Desk staff.
- **Interactive Order Management**: Real-time order placement, automatic price calculation, and bill generation.
- **Kitchen Sync**: Instant display of pending orders for kitchen staff.
- **Analytics Dashboard**: Comprehensive financial reports and sales statistics.
- **Inventory Management**: Track and manage stock levels in real-time.
- **Modern UX**: Premium UI with animations and custom CSS.
- **Table Reservations**: Book a table in advance, then confirm or cancel the booking from the Reservations screen.

## 🛠️ Technology Stack

- **Language**: Java 21
- **UI Framework**: JavaFX 21
- **Persistence**: SQLite (via JDBC)
- **Build Tool**: Maven

## 📂 Project Structure

```text
RESTAURANT/
├── src/main/java/com/mycompany/restaurant/
│   ├── RestaurantApp.java      # Application entry point
│   ├── Icon/                   # Image assets (login.jpg)
│   ├── models/                 # Data entities (Order, MenuItem, etc.)
│   ├── services/               # Business logic (OrderService, MenuService, etc.)
│   ├── utils/                  # Utility classes (DatabaseHelper, SceneManager)
│   └── views/                  # UI view classes
├── src/main/resources/         # Images and CSS only (no FXML files; UI is built in code)
├── Database/                   # Local SQLite database (restaurant.db)
└── pom.xml                     # Maven configuration
```

## Table Reservations

Open **Reservations** in the sidebar to book a table.
Enter the customer name, party size, date, and time (`HH:mm`); phone, table number, and special requests are optional.
Use **Add Reservation** to save the booking, then select it in the table to use **Confirm Selected** or **Cancel Selected**, or **Refresh** to reload the list.
New bookings start as `PENDING` and can become `CONFIRMED` or `CANCELLED`.
Bookings are stored in their own `reservations` table through `ReservationService`, separate from orders.

## 📊 Diagrams

Design diagrams from `Diagrams/`:

![Class Diagram](Diagrams/Class%20Diagram.png)

![Entity Relationship Diagram](Diagrams/ERD.png)

![Order Processing Flowchart](Diagrams/Order%20Processing%20Flowchart.png)

## ▶️ How to Run

### Prerequisites

- JDK 21
- Apache Maven 3.9 or later

### Run the app

```bash
cd RESTAURANT
mvn javafx:run
```

The app starts with the login screen. Data is stored in a local SQLite database, so no database server or extra setup is needed.

### Login

The login screen offers three roles:

- **Restaurant Owner**: Opens the owner dashboard (admin access and reports). It asks for the owner password. The default owner password is `Apple`, as defined by `ownerPassword` in `RESTAURANT/src/main/java/com/mycompany/restaurant/RestaurantApp.java`. Change it before real use.
- **Front Desk**: Opens reservations and reception. No password is needed.
- **Service Staff**: Opens orders and tables. No password is needed.

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE.md) file for details.
