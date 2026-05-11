<div align="center">

# Academic Course & Certification Portal

**A university database management desktop app built in Java with JavaFX + Scene Builder**

![Java](https://img.shields.io/badge/Java-17-orange?style=flat-square&logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-17.0.19-blue?style=flat-square&logo=java&logoColor=white)
![FXML](https://img.shields.io/badge/Scene%20Builder-FXML-green?style=flat-square&logo=java&logoColor=white)
![SQL Server](https://img.shields.io/badge/MS%20SQL%20Server-2017%2B-red?style=flat-square&logo=microsoftsqlserver&logoColor=white)
![JDBC](https://img.shields.io/badge/MSSQL%20JDBC-13.4.0-lightblue?style=flat-square)
![Platform](https://img.shields.io/badge/Platform-Linux%20%7C%20Windows-informational?style=flat-square&logo=linux)
![Course](https://img.shields.io/badge/IS211%2FSIS211-Introduction%20to%20Database-purple?style=flat-square)
![University](https://img.shields.io/badge/Cairo%20University-FCAI-darkred?style=flat-square)

A full-featured desktop portal for managing an **academic e-learning platform** — students, programs, enrollments, credentials, and 6 analytical inquiries — built on JavaFX with FXML layouts designed in Scene Builder, connected to a live MS SQL Server database via raw JDBC (no ORM).

</div>

---

## About

This application was built as part of **IS211/SIS211 — Introduction to Database** at Cairo University FCAI (Spring 2026). It implements Phase 2 & 3 of the course project, covering a full database application with a graphical user interface.

The system manages an online academic certification platform. Every INSERT, UPDATE, DELETE, and SELECT statement is written manually in raw SQL — no ORM framework is used anywhere. The GUI layouts are defined in FXML files designed with Scene Builder, each paired with a dedicated Java Controller class.

---

## Features

### Dashboard
- Live stat cards — total students, programs, enrollments, credentials, and instructors loaded from the DB on every launch
- Recent enrollments table — last 8 sign-ups with student name, program, date, and progress
- Recently issued credentials table

### Students
- View all registered students in a live table
- Add a new student with name and email (INSERT on STUDENT)
- Update any student's name and email by ID (UPDATE on STUDENT)

### Programs
- View all programs with category, instructor, difficulty, fee, and status
- Add a new program — category and instructor selected from live dropdowns (INSERT on PROGRAM)
- Toggle any program's status between Active and Inactive (UPDATE on PROGRAM)

### Enrollments
- View all enrollments with student name, program, signup date, and progress
- Enroll a student in a program via dropdowns (INSERT on ENROLLMENT)
- Update a student's progress — units completed and percentage (UPDATE on ENROLLMENT)
- Remove any enrollment with a confirmation dialog (DELETE on ENROLLMENT)

### Credentials
- View all issued credentials with student, program, verification code, and date
- Issue a credential with an auto-generated unique verification code (INSERT on CREDENTIAL)
- Revoke any credential with a confirmation dialog (DELETE on CREDENTIAL)

### Read-only Views
- Instructors, Categories, Learning Units — all loaded from live SELECT queries

### Analytics — 6 Inquiry Queries

| # | Question | SQL Technique |
|---|----------|---------------|
| 1 | Most popular program by signups | JOIN + GROUP BY + TOP 1 |
| 2 | Programs with zero signups last month | NOT IN subquery + DATEADD |
| 3 | Top instructor by signups last month | 3-table JOIN + GROUP BY |
| 4 | Students who signed up but made no progress | 3-table JOIN + WHERE |
| 5 | Active programs grouped by category | 3-table JOIN + WHERE STATUS |
| 6 | Each student's total credentials earned | LEFT JOIN + COUNT |

---

## How Scene Builder + FXML Works

### The Pattern

Every screen in this app is split into two files:

```
students.fxml                 ←  Scene Builder edits this (layout)
StudentsController.java       ←  You write this (logic)
```

Scene Builder is a drag-and-drop visual editor that writes FXML for you. When you drag a `Button` onto the canvas and set its `onAction`, Scene Builder writes:

```xml
<Button text="Add Student" onAction="#addStudent" fx:id="btnAdd"/>
```

The `fx:controller` at the top of every FXML file declares which Java class handles the logic:

```xml
<VBox fx:controller="controller.StudentsController">
```

JavaFX then automatically wires every `fx:id` and `onAction` in the FXML to the matching `@FXML` fields and methods in the controller:

```java
@FXML private Button btnAdd;         // wired to fx:id="btnAdd"
@FXML private void addStudent() {    // wired to onAction="#addStudent"
    DAO.insertStudent(...);
}
```

### How the Sidebar Navigation Works

`main.fxml` defines the shell — top bar, sidebar, and an empty `StackPane` center area. `MainController` handles every sidebar button by loading a different FXML into that center pane:

```java
@FXML private void showStudents() {
    Node pane = FXMLLoader.load(getClass().getClassLoader().getResource("fxml/students.fxml"));
    contentArea.getChildren().setAll(pane);  // swap the center content
}
```

This means the sidebar never reloads — only the center content changes on every click.

### How the DB Connection Works

```
JavaFX UI  →  Controller  →  DAO.java  →  DBConnection.java  →  JDBC Driver  →  SQL Server
```

`DBConnection` is a Singleton that opens the connection once and reuses it:

```java
// DBConnection.java
String URL = "jdbc:sqlserver://localhost:1433;databaseName=AcademicPortalDB;encrypt=false;trustServerCertificate=true;";
connection = DriverManager.getConnection(URL, "sa", "yourpassword");
```

`DAO` sends every SQL query using `PreparedStatement` — never raw string concatenation:

```java
// DAO.java — safe, parameterized SQL
String sql = "INSERT INTO STUDENT (STUDENT_ID, FULL_NAME, EMAIL, ACCOUNT_CREATED) VALUES (?, ?, ?, GETDATE())";
PreparedStatement ps = con.prepareStatement(sql);
ps.setInt(1, id);
ps.setString(2, fullName);
ps.setString(3, email);
ps.executeUpdate();
```

---

## Architecture

```
┌──────────────────────────────────────────────────────┐
│              UI LAYER — JavaFX + FXML                │
│                                                      │
│  main.fxml         ←→  MainController.java           │
│  dashboard.fxml    ←→  DashboardController.java      │
│  students.fxml     ←→  StudentsController.java       │
│  programs.fxml     ←→  ProgramsController.java       │
│  enrollments.fxml  ←→  EnrollmentsController.java    │
│  credentials.fxml  ←→  CredentialsController.java    │
│  inquiries.fxml    ←→  InquiriesController.java      │
│  instructors.fxml  ←→  ReadOnlyController.java       │
│  categories.fxml   ←→  ReadOnlyController.java       │
│  units.fxml        ←→  ReadOnlyController.java       │
└─────────────────────────┬────────────────────────────┘
                          │  method calls
┌─────────────────────────▼────────────────────────────┐
│                DATA LAYER — JDBC                     │
│  DBConnection.java  ←  Singleton connection manager  │
│  DAO.java           ←  All raw SQL statements        │
└─────────────────────────┬────────────────────────────┘
                          │  TCP port 1433
┌─────────────────────────▼────────────────────────────┐
│            MS SQL SERVER (localhost)                 │
│  AcademicPortalDB                                    │
│  CATEGORY · INSTRUCTOR · PROGRAM · LEARNING_UNIT    │
│  STUDENT · ENROLLMENT · CREDENTIAL                  │
└──────────────────────────────────────────────────────┘
```

---

## Database Schema

```sql
CATEGORY      (CATEGORY_ID PK, CATEGORY_NAME)

INSTRUCTOR    (INSTRUCTOR_ID PK, FULL_NAME, EMAIL)

PROGRAM       (PROGRAM_ID PK, TITLE, DIFFICYLTY_LEVEL, REGISTRATION_FEE,
               STATUS, CATEGORY_ID FK, INSTRUCTOR_ID FK)

LEARNING_UNIT (UNIT_ID PK, PROGRAM_ID FK, SEQUENCE_ORDER, UNIT_TITLE, ESTIMATED_TIME)

STUDENT       (STUDENT_ID PK, FULL_NAME, EMAIL, ACCOUNT_CREATED)

ENROLLMENT    (ENROLLMENT_ID PK, STUDENT_ID FK, PROGRAM_ID FK,
               SIGNUP_DATE, UNITS_COMPLETED, PROGRESS_PCT)

CREDENTIAL    (CREDENTIAL_ID PK, STUDENT_ID FK, PROGRAM_ID FK,
               VERIFICATION_CODE UNIQUE, ISSUED_DATE)
```

---

## Project Structure

```
AcademicPortalFX/
├── lib/
│   └── mssql-jdbc-13.4.0.jre11.jar     ← JDBC driver (bundled, no download needed)
│
├── sql/
│   └── Phase2.sql                       ← Full DDL + seed data (run this first)
│
├── resources/
│   └── fxml/                            ← Scene Builder edits these
│       ├── main.fxml                    ← Shell: top bar + sidebar + content area
│       ├── dashboard.fxml               ← Stat cards + recent tables
│       ├── students.fxml                ← Student INSERT + UPDATE form
│       ├── programs.fxml                ← Program INSERT + UPDATE form
│       ├── enrollments.fxml             ← Enrollment INSERT + UPDATE + DELETE
│       ├── credentials.fxml             ← Credential INSERT + DELETE
│       ├── instructors.fxml             ← Read-only table
│       ├── categories.fxml              ← Read-only table
│       ├── units.fxml                   ← Read-only table
│       └── inquiries.fxml               ← 6 analytics query cards
│
├── src/
│   ├── db/
│   │   ├── DBConnection.java            ← Singleton JDBC connection manager
│   │   └── DAO.java                     ← All SQL: INSERT, UPDATE, DELETE, SELECT, JOINs
│   │
│   ├── controller/
│   │   ├── MainController.java          ← Sidebar navigation, swaps center pane
│   │   ├── DashboardController.java     ← Loads counts + recent data
│   │   ├── StudentsController.java      ← addStudent(), updateStudent()
│   │   ├── ProgramsController.java      ← addProgram(), updateStatus()
│   │   ├── EnrollmentsController.java   ← enroll(), updateProgress(), deleteEnrollment()
│   │   ├── CredentialsController.java   ← issue(), revoke()
│   │   ├── ReadOnlyController.java      ← Shared controller for 3 read-only screens
│   │   └── InquiriesController.java     ← runQ1() through runQ6()
│   │
│   └── ui/
│       └── MainApp.java                 ← JavaFX entry point, loads main.fxml
│
├── run.sh                               ← Build & run (Linux)
└── run.bat                              ← Build & run (Windows)
```

---

## Required Operations (Project Spec)

### INSERT — on 2 different tables
| # | Table | Triggered from |
|---|-------|---------------|
| 1 | STUDENT | Students → Add New Student |
| 2 | PROGRAM | Programs → Add New Program |
| + | ENROLLMENT | Enrollments → Enroll a Student *(bonus)* |
| + | CREDENTIAL | Credentials → Issue a Credential *(bonus)* |

### DELETE — on 2 different tables with conditions
| # | Table | Condition |
|---|-------|-----------|
| 1 | ENROLLMENT | WHERE ENROLLMENT_ID = ? |
| 2 | CREDENTIAL | WHERE CREDENTIAL_ID = ? |

### UPDATE — on 2 different tables with conditions
| # | Table | Condition |
|---|-------|-----------|
| 1 | STUDENT | WHERE STUDENT_ID = ? |
| 2 | ENROLLMENT | WHERE ENROLLMENT_ID = ? |
| + | PROGRAM | WHERE PROGRAM_ID = ? *(bonus)* |

### SELECT — single table
All 7 tables viewable via the sidebar.

### SELECT — with JOINs
All 6 inquiry queries use multi-table JOINs — see the Inquiries screen.

---

## Prerequisites

| Tool | Version | Notes |
|------|---------|-------|
| Java JDK | 17 | Required |
| JavaFX SDK | 17.0.19 | Download separately |
| Scene Builder | Any | For opening/editing FXML files |
| MS SQL Server | 2017+ | Must run on port 1433 |
| MSSQL JDBC Driver | 13.4.0 | Already bundled in `lib/` |

---

## Installation & Running

### Linux (Arch / EndeavourOS)

**1. Install Java**
```bash
sudo pacman -S jdk17-openjdk
```

**2. Download JavaFX SDK**
```bash
# Download from https://gluonhq.com/products/javafx/ → JavaFX 17 LTS → Linux → SDK
cd ~/Downloads
unzip openjfx-17*_linux-x64_bin-sdk.zip -d ~/javafx-sdk
```

**3. Start SQL Server and create the database**
```bash
sudo systemctl start mssql-server

sqlcmd -S localhost -U sa -P 'YourPassword' -No -Q "CREATE DATABASE AcademicPortalDB"
sqlcmd -S localhost -U sa -P 'YourPassword' -No -d AcademicPortalDB -i sql/Phase2.sql

# Verify — should print 10
sqlcmd -S localhost -U sa -P 'YourPassword' -No -Q "USE AcademicPortalDB; SELECT COUNT(*) FROM STUDENT"
```

**4. Set your SA password**
```bash
nvim src/db/DBConnection.java
# Change: private static final String PASSWORD = "123";
# To:     private static final String PASSWORD = "YourPassword";
```

**5. Set your JavaFX path**
```bash
nvim run.sh
# Update: JAVAFX_LIB="$HOME/javafx-sdk/javafx-sdk-17.0.19/lib"
```

**6. Run**
```bash
chmod +x run.sh && ./run.sh
```

---

### Windows

**1.** Install JDK 17 from https://adoptium.net

**2.** Download JavaFX 17 SDK from https://gluonhq.com → extract to `C:\javafx-sdk\`

**3.** Install SQL Server, then:
```cmd
sqlcmd -S localhost -U sa -P "YourPassword" -Q "CREATE DATABASE AcademicPortalDB"
sqlcmd -S localhost -U sa -P "YourPassword" -d AcademicPortalDB -i sql\Phase2.sql
```

**4.** Set password in `src\db\DBConnection.java`

**5.** Run:
```cmd
run.bat
```

---

## Opening FXML Files in Scene Builder

```bash
# Open any screen directly
scenebuilder resources/fxml/students.fxml
scenebuilder resources/fxml/dashboard.fxml
scenebuilder resources/fxml/programs.fxml

# Or open all at once
scenebuilder resources/fxml/*.fxml
```

From inside Scene Builder: **File → Open** → navigate to `resources/fxml/` → select any `.fxml` file.

---

## Troubleshooting

| Error | Cause | Fix |
|-------|-------|-----|
| `Cannot open database "AcademicPortalDB"` | DB not created | Run `CREATE DATABASE` then `Phase2.sql` |
| `Login failed for user 'sa'` | Wrong password | Update `PASSWORD` in `DBConnection.java` |
| `SSL certificate verify failed` | sqlcmd strict SSL | Add `-No` flag to all sqlcmd commands |
| `module not found: javafx.controls` | Wrong JavaFX path | Update `JAVAFX_LIB` in `run.sh` |
| `[Nav] Failed to load main.fxml` | FXML syntax error | Check for `padding="..."` — must use `<Insets>` child element |
| `Connection refused` on port 1433 | SQL Server not running | `sudo systemctl start mssql-server` |
| `permission denied: ./run.sh` | Missing execute bit | `chmod +x run.sh` |

---

## Team

**Section:** *(your section number)*
**Lab TA:** *(your TA name)*
**Program:** General

| Name | ID |
|------|----|
| *(Member 1)* | *(ID)* |
| *(Member 2)* | *(ID)* |
| *(Member 3)* | *(ID)* |
| *(Member 4)* | *(ID)* |
| *(Member 5)* | *(ID)* |

---

<div align="center">

*IS211 / SIS211 — Introduction to Database · Cairo University FCAI · Spring 2026*

</div>
