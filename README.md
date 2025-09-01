# Afya Hospital Management System (JavaFX Desktop App)

Welcome to **Afya Hospital Management System** – a robust desktop application for hospital operations, built with JavaFX, Maven, and MySQL.

This README describes how to build, run, and use the application, as well as details about its major features, technology stack, and usage instructions.

---

## Table of Contents

- [Features](#features)
- [Technology Stack](#technology-stack)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Database Setup](#database-setup)
  - [Build & Run](#build--run)
- [Authentication](#authentication)
- [Application Structure](#application-structure)
- [UI Overview](#ui-overview)
- [Analytics & Reporting](#analytics--reporting)
- [Troubleshooting](#troubleshooting)

---

## Features

- **User Authentication:** Secure login for admins.
- **Patient Management:** Register, view, edit, and delete patient records.
- **Doctor & Nurse Management:** Manage staff, specialties, departments, and shifts.
- **Treatment Logging:** Record treatments, link to patients and doctors.
- **Supplies Management:** Track medical supplies, quantities, expiry dates.
- **Supply Usage Logging:** Track supply usage by doctors/nurses.
- **Analytics Dashboard:** Visualize real data using charts (treatments per doctor, gender distribution, supply usage).
- **Comprehensive Reports:** Trends, history, staff activity, supply utilization.
- **Modern, Responsive UI:** Styled with scrollable main content, sidebar navigation, and analytics.

---

## Technology Stack

- **Java 17**
- **JavaFX 17**
- **MySQL** (tested with 8.0+)
- **Maven**
- **JUnit 5** (for tests)
- **JDBC** (via `mysql-connector-j`)

---

## Getting Started

### Prerequisites

- **Java JDK 17** or higher
- **MySQL Server** (running and accessible)
- **Maven** (for build)
- **JavaFX SDK 17** ([Download](https://openjfx.io/))

### Database Setup

1. **Create the database and tables.**  
   Use provided SQL scripts to set up all required tables (Patients, Doctors, Nurses, Supplies, SupplyUsage, Treatments, etc.).

2. **Configure DB credentials.**  
   Make sure the connection parameters in your `DBUtil.java` point to your MySQL instance.

3. **Seed initial data.**  
   You can use the sample SQL inserts provided for doctors, nurses, patients, and supplies.

### Build & Run

1. **Build the JAR:**
   ```sh
   mvn clean install
   ```

2. **Run the application:**
   *(Update the path to your JavaFX SDK accordingly)*
   ```sh
   java --module-path "C:\Users\USER\Downloads\openjfx-17.0.16_windows-x64_bin-sdk\javafx-sdk-17.0.16\lib" --add-modules javafx.controls,javafx.fxml -jar target/frontend-1.0-SNAPSHOT.jar
   ```

   > **Note:** On Mac/Linux, adjust the JavaFX SDK path.

---

## Authentication

- **Default admin credentials:**
  - **Email:** `admin@afya.com`
  - **Password:** `admin123`

You can change these in your database or modify the authentication logic as needed.

---

## Application Structure

- **src/main/java/com/afya/controller/**  
  All JavaFX controllers for views and logic.
- **src/main/java/com/afya/dao/**  
  Data access objects for CRUD and DB interaction.
- **src/main/java/com/afya/models/**  
  Entity classes for Patients, Doctors, Nurses, Supplies, etc.
- **src/main/resources/**  
  Images (logo), FXML (if used), configuration.

Entry point:  
- **com.afya.App** (main class specified in pom.xml)

---

## UI Overview

- **Sidebar Navigation:**  
  Dashboard, Patients, Doctors, Nurses, Supplies, Treatments, Reports, Supply Usage, Logout.

- **Dashboard:**  
  - Quick stats (cards): total doctors, patients, nurses, treatments, supplies, usage log.
  - Analytics section: scrollable graphs and charts.

- **Patient, Doctor, Nurse Management:**  
  - Add, edit, search, delete records.

- **Treatment Logging:**  
  - Log treatments, link to patients and doctors.

- **Supply Usage:**  
  - Log supply usage per staff and view usage history.

- **Reports:**  
  - Trends, history, supply and staff analytics, all with real data.

---

## Analytics & Reporting

The Dashboard features live charts using real DB data:

- **Treatments per Doctor:** Bar chart showing how many treatments each doctor has performed.
- **Patient Gender Distribution:** Pie chart of male/female/other patients.
- **Supply Usage by Category:** Bar chart showing how many supplies (by category) have been used.
- **Staff Usage Distribution:** Pie chart of supply usage actions by Doctor vs Nurse.

All views are scrollable so you can always access analytics, no matter your screen size.

---

## Troubleshooting

- **JavaFX errors:**  
  Make sure your `--module-path` points to the correct JavaFX SDK lib directory.

- **DB connection issues:**  
  Check MySQL credentials and server status. Update `DBUtil.java` if needed.

- **Build problems:**  
  Ensure Maven, Java, and JavaFX SDK are installed and configured.

- **Authentication fails:**  
  Double check the admin user exists in your DB.
---

Enjoy using Afya HMS for modern hospital management!
