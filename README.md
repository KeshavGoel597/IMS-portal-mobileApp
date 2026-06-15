# IMS Portal Mobile App (Institute Management System)

[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.0-blue.svg?logo=kotlin)](http://kotlinlang.org)
[![Android Compose](https://img.shields.io/badge/Jetpack%20Compose-2024.02.00-green.svg?logo=android)](https://developer.android.com/jetpack/compose)
[![Room Database](https://img.shields.io/badge/Room-2.6.1-orange.svg)](https://developer.android.com/training/data-storage/room)
[![Minimum SDK](https://img.shields.io/badge/Min%20SDK-26-lightgrey.svg)](https://android-arsenal.com/api?level=26)

The IMS Portal Mobile Application is a comprehensive Institute Management System built natively for Android. It digitizes and streamlines core administrative, academic, and HR processes, offering a unified portal for students, faculty, and administrative staff. 

Beyond its UI, the application features a highly decoupled, modular backend architecture designed to enforce strict separation of concerns and avoid common software engineering anti-patterns.

## 🎨 UI/UX Prototyping & Wireframes

The application is built based on extensive wireframing and prototyping. The primary target dimension for the Android prototype is **412 x 917**.

* **Low-Fidelity & High-Fidelity Diagrams:** [View on Figma](https://www.figma.com/design/HCGzKwNRMYzXYP7vaN8exZ/Wireframe?node-id=0-1&t=WfsawRl6Gs55klRB-1)
* **High-Fidelity Only Workspace:** [View on Figma](https://www.figma.com/design/mcSCmSQcnFkdcohHUgpmgf/Untitled?node-id=0-1&t=d8AafQJD8GGoTSr2-1)

## 🚀 Key Features

The application is modularized into several core functionalities:

### 1. Authentication & Authorization
* Secure Login and Registration system.
* Role-based routing (Student, Faculty, HR/Admin).

### 2. Academic Dashboard
* **Academics Portal**: Overview of academic standing, schedules, and subjects.
* **Miscellaneous**: Additional tools and institute news/updates.

### 3. Attendance Management System
* **Subject-wise Attendance**: Track attendance percentages per course.
* **Day & Month-wise Logs**: Calendar-based viewing of attendance records.
* **Faculty Controls**: Ability to choose students and mark attendance dynamically.

### 4. Human Resources (HR) & Finance Module
* **Employee Management**: Admission and tracking of faculty/staff.
* **Leave Management**: Leave requests, form submissions, and administrative approval workflows.
* **Payroll System**: Payroll entry generation, forms, lists, and approval screens.
* **Unified Ledger**: Centralized tracking of Fees, Expenses, Income, Assets, Liabilities, and Donations.

---

## 🏗️ System Architecture & Design Principles

This project strictly adheres to the **MVVM (Model-View-ViewModel)** architectural pattern. To ensure robust separation of concerns, testability, and scalability, several advanced software engineering principles were implemented:

### Implemented Design Patterns
* **Façade Pattern (Dashboard):** The `DASHBOARD` acts as a unified entry interface, shielding the user from the complexities of the underlying subsystems (Student, Employee, Finance, Timetable). It mediates interactions via `search()`, `MapsTo()`, and `getNotifications()`, ensuring individual modules can evolve without breaking the UI.
* **Strategy-Inspired Algorithm Selection:** The `EvaluationMethod` enumeration (GPA, CCE, CWA) paired with `Result.calculate()` allows grading algorithms to be selected dynamically at runtime without modifying the core `Result` class.
* **Strict Separation of Concerns:** Core entities are not burdened with UI or query logic. For example, student logic is cleanly divided into `STUDENT` (core data), `StudentDetailView` (read-only aggregation), and `StudentSearchFilter` (query logic).

### Anti-Patterns Actively Avoided
* **The "God Class" Anti-Pattern:** We avoided creating a monolithic `Student` class that "knows everything." Fee logic is strictly handled by `FeeCollection`, attendance by `AttendanceRecord`, and results by `RESULT`.
* **Shotgun Surgery:** By centralizing all financial event types under a single `FinanceEntry` class, adding a new financial event (like a "Donation") requires only a new enum value, rather than modifying dozens of scattered classes.
* **Inappropriate Intimacy:** Modules do not directly query each other's internal structures. Instead, search operations return a lightweight `SearchResult` Data Transfer Object (DTO) containing only minimal routing data (`type`, `label`, `entityID`, `module`).

### Advanced Module Decoupling (Law of Demeter)
* **Notification Isolation:** The `SMSAlert` class is completely standalone. Modules like Admissions or Fee Collection do not wire SMS logic internally; they cleanly delegate it by passing contact info to `SMSAlert.sendSingle()`.
* **ID Generation Delegation:** The `AdmissionForm` does not generate Student IDs itself. It delegates this responsibility to `SystemConfig.getAutoIDConfig()`, preserving the Single Responsibility Principle.

---

## 🛠️ Tech Stack 

* **Language:** Kotlin
* **UI Toolkit:** Jetpack Compose (Material 3)
* **Local Database:** Room Database (SQLite abstraction with Kotlin Coroutines/Flow support)
* **Navigation:** Jetpack Navigation Compose
* **Asynchronous Programming:** Kotlin Coroutines
* **Dependency Versions:** Target SDK: 34 | Min SDK: 26 | Compose BOM: `2024.02.00` | Room: `2.6.1`

---

## 📂 Project Structure

```text
app/src/main/java/com/ims/app/
├── data/
│   ├── db/                 # Room Daos (Attendance, Employee, Leave, Payroll, etc.)
│   ├── model/              # Data Entities (User, FinanceEntry, LeaveRequest, NewsItem, etc.)
│   └── repository/         # Single Source of Truth Repositories (HR, Attendance, User)
├── ui/
│   ├── components/         # Reusable Compose UI widgets
│   ├── navigation/         # NavGraph and routing definitions
│   ├── screens/
│   │   ├── attendance/     # Day-wise, Month-wise, Subject-wise
│   │   ├── auth/           # Login, SignUp
│   │   ├── dashboard/      # Main Hub (Façade), Academics, Miscellaneous
│   │   └── hr/             # Leaves, Payroll, Forms, Advanced Search
│   ├── theme/              # Typography, Colors, and Theme wrappers
├── viewmodel/              # State holders (Auth, Dashboard, HR, Attendance)
└── MainActivity.kt         # Entry Point
```

## ⚙️ Build and Installation

Prerequisites
Android Studio: Iguana (2023.2.1) or newer recommended.

Java Development Kit (JDK): Version 8 (1.8) or higher.

Steps to Run Locally
Clone the repository:

Bash
git clone <repository_url>
cd ims-portal-mobileapp
Open the project:
Open Android Studio and select File > Open, then navigate to the cloned directory (specifically the TASK3 folder containing the build.gradle.kts files).

Sync Gradle:
Allow Android Studio to download the required dependencies (Compose BOM, Room, Coroutines).

Build the Project:
Click on the hammer icon 🔨 or run ./gradlew build in the terminal.

Run the App:
Select an emulator (API 26+) or a physical device and press Run (▶️).

---

## 📊 Database Schema (Room)
The local database (AppDatabase) consists of multiple interconnected entities ensuring full offline-first capabilities:

User & Employee tables.

AttendanceRecord logging timestamps and subjects.

LeaveRequest tracking leave states (Pending, Approved, Rejected).

PayrollEntry logging salary, deductions, and bonuses.

CustomFormField storing dynamically generated UI data.

NewsItem for dashboard broadcasts.

## 👥 App Identifiers
This application features a custom build configuration identifier mapped to specific student roll numbers:

APP_IDENTIFIER: "2024101051.2024101075"