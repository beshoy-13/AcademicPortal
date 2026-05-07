<div align="center">

# Academic Course & Certification Portal

**A university database management desktop app built in Java with JavaFX**

![Java](https://img.shields.io/badge/Java-11%2B-orange?style=flat-square&logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-17.0.19-blue?style=flat-square&logo=java&logoColor=white)
![SQL Server](https://img.shields.io/badge/MS%20SQL%20Server-2017%2B-red?style=flat-square&logo=microsoftsqlserver&logoColor=white)
![JDBC](https://img.shields.io/badge/MSSQL%20JDBC-13.4.0-lightblue?style=flat-square)
![Platform](https://img.shields.io/badge/Platform-Linux%20%7C%20Windows-informational?style=flat-square&logo=linux)
![Course](https://img.shields.io/badge/IS211%2FSIS211-Introduction%20to%20Database-purple?style=flat-square)
![University](https://img.shields.io/badge/Cairo%20University-FCAI-darkred?style=flat-square)

A full-featured desktop portal for managing an **academic e-learning platform** — students, programs, enrollments, credentials, and 6 analytical inquiries — built on JavaFX connected to a live MS SQL Server database via raw JDBC (no ORM).

</div>

---

## About

This application was built as part of **IS211/SIS211 — Introduction to Database** at Cairo University FCAI (Spring 2026). It implements Phase 2 & 3 of the course project, covering a full database application with a graphical user interface.

The system manages an online academic certification platform. Every INSERT, UPDATE, DELETE, and SELECT statement is written manually in raw SQL — no ORM framework is used anywhere. The application connects directly to a Microsoft SQL Server instance via the official MSSQL JDBC driver.

---

## Features

### Dashboard

- Live stat cards — total students, programs, enrollments, credentials, instructors pulled directly from the DB on every load
- Recent enrollments table showing the last 8 sign-ups with student name, program, date, and progress
- Recently issued credentials table

### Students

- View all registered students in a sortable table
- Add a new student with name and email (INSERT on STUDENT table)
- Update any student's name and email by ID (UPDATE on STUDENT table)

### Programs

- View all programs with their category, instructor, difficulty, fee, and status
- Add a new program by selecting category and instructor from live dropdowns (INSERT on PROGRAM table)
- Toggle any program's status between Active and Inactive (UPDATE on PROGRAM table)

### Enrollments

- View all enrollments with student name, program title, signup date, and progress
- Enroll a student in a program — both selected from live dropdowns (INSERT on ENROLLMENT table)
- Update a student's progress — units completed and percentage (UPDATE on ENROLLMENT table)
- Remove any enrollment (DELETE on ENROLLMENT table)

### Credentials

- View all issued credentials with student, program, verification code, and issue date
- Issue a new credential with an auto-generated unique verification code (INSERT on CREDENTIAL table)
- Revoke any credential (DELETE on CREDENTIAL table)

### Read-only Views

- Instructors, Categories, Learning Units — all backed by live SELECT queries

### Analytics — 6 Inquiry Queries

| #   | Question                                    | SQL Technique               |
| --- | ------------------------------------------- | --------------------------- |
| 1   | Most popular program by signups             | JOIN + GROUP BY + TOP 1     |
| 2   | Programs with zero signups last month       | NOT IN subquery + DATEADD   |
| 3   | Top instructor by signups last month        | 3-table JOIN + GROUP BY     |
| 4   | Students who signed up but made no progress | 3-table JOIN + WHERE        |
| 5   | Active programs grouped by category         | 3-table JOIN + WHERE STATUS |
| 6   | Each student's total credentials earned     | LEFT JOIN + COUNT           |

---

## How the Database Connection Works

### The Full Chain

```
JavaFX UI  →  DAO.java  →  DBConnection.java  →  JDBC Driver (.jar)  →  SQL Server
```

Every button click in the app follows this exact path:

**Step 1 — UI calls DAO**

```java
// User clicks "Add Student" in StudentsView.java
boolean ok = DAO.insertStudent(nextId, name, email);
```

**Step 2 — DAO builds the SQL using PreparedStatement**

```java
// Inside DAO.java
String sql = "INSERT INTO STUDENT (STUDENT_ID, FULL_NAME, EMAIL, ACCOUNT_CREATED)"
           + " VALUES (?, ?, ?, GETDATE())";
Connection con = DBConnection.getConnection();
PreparedStatement ps = con.prepareStatement(sql);
ps.setInt(1, id);
ps.setString(2, fullName);
ps.setString(3, email);
ps.executeUpdate();
```

**Step 3 — DBConnection opens the connection via JDBC**

```java
// Inside DBConnection.java
String URL = "jdbc:sqlserver://localhost:1433;"
           + "databaseName=AcademicPortalDB;"
           + "encrypt=false;trustServerCertificate=true;";
Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver"); // load the .jar driver
connection = DriverManager.getConnection(URL, "sa", "yourpassword");
```

**Step 4 — The JDBC driver in `lib/mssql-jdbc-13.4.0.jre11.jar` translates Java into SQL Server's network protocol (TDS) and sends it over TCP port 1433**

**Step 5 — SQL Server executes and returns the result**

**Step 6 — ResultSet flows back up to the UI and renders in a TableView**

---

### Why PreparedStatement?

```java
// UNSAFE — SQL injection possible
String sql = "INSERT INTO STUDENT VALUES (" + id + ", '" + name + "')";

// SAFE — placeholders filled securely by the driver
String sql = "INSERT INTO STUDENT VALUES (?, ?)";
ps.setInt(1, id);
ps.setString(2, name);
```

The `?` placeholders mean user input can never become executable SQL.

---

### Why Singleton for DBConnection?

Opening a new connection on every query is slow and wastes server resources. The Singleton pattern opens the connection once and reuses it:

```java
private static Connection connection = null; // one shared instance

public static Connection getConnection() throws SQLException {
    if (connection == null || connection.isClosed()) {
        // only creates a NEW connection if none exists
        connection = DriverManager.getConnection(URL, USER, PASSWORD);
    }
    return connection; // returns the existing open connection
}
```

---

### Why the JDBC JAR must be on the classpath

The file `lib/mssql-jdbc-13.4.0.jre11.jar` is Microsoft's official Java driver — it is not part of the JDK. You must tell `javac` and `java` where to find it:

```bash
# Without -cp → ClassNotFoundException: SQLServerDriver
# With -cp    → driver loads, connection succeeds
javac -cp "lib/mssql-jdbc-13.4.0.jre11.jar" src/db/DBConnection.java
java  -cp "out:lib/mssql-jdbc-13.4.0.jre11.jar" ui.MainApp
```

---

## Architecture

```
┌─────────────────────────────────────────────────────┐
│                   UI LAYER (JavaFX)                 │
│  MainApp · UIHelper                                 │
│  DashboardView · StudentsView · ProgramsView        │
│  EnrollmentsView · CredentialsView · InquiriesView  │
│  InstructorsView · CategoriesView · LearningUnitsView│
└──────────────────────┬──────────────────────────────┘
                       │  static method calls
┌──────────────────────▼──────────────────────────────┐
│                  DATA LAYER (JDBC)                  │
│  DBConnection  ←  Singleton connection manager      │
│  DAO           ←  All raw SQL statements            │
└──────────────────────┬──────────────────────────────┘
                       │  TCP port 1433
┌──────────────────────▼──────────────────────────────┐
│             MS SQL SERVER (localhost)               │
│  AcademicPortalDB                                   │
│  CATEGORY · INSTRUCTOR · PROGRAM · LEARNING_UNIT   │
│  STUDENT · ENROLLMENT · CREDENTIAL                 │
└─────────────────────────────────────────────────────┘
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

### Relationships

```
CATEGORY ──(1:N)──► PROGRAM ◄──(N:M via ENROLLMENT)──► STUDENT
                       │                                     │
                       ▼                                     ▼
                 LEARNING_UNIT                          CREDENTIAL
```

---

## Project Structure

```
AcademicPortal/
├── lib/
│   └── mssql-jdbc-13.4.0.jre11.jar   ← Microsoft JDBC driver (bundled, no download needed)
│
├── sql/
│   └── Phase2.sql                     ← Full DDL + seed data (run this first)
│
├── src/
│   ├── db/
│   │   ├── DBConnection.java          ← Singleton JDBC connection manager
│   │   └── DAO.java                   ← All SQL: INSERT, UPDATE, DELETE, SELECT, JOINs
│   │
│   └── ui/
│       ├── MainApp.java               ← JavaFX entry point, sidebar, navigation
│       ├── UIHelper.java              ← Reusable styled components (cards, buttons, tables)
│       ├── DashboardView.java         ← Live stat cards + recent data
│       ├── StudentsView.java          ← Student INSERT + UPDATE
│       ├── ProgramsView.java          ← Program INSERT + UPDATE
│       ├── EnrollmentsView.java       ← Enrollment INSERT + UPDATE + DELETE
│       ├── CredentialsView.java       ← Credential INSERT + DELETE
│       ├── InstructorsView.java       ← Read-only
│       ├── CategoriesView.java        ← Read-only
│       ├── LearningUnitsView.java     ← Read-only
│       └── InquiriesView.java         ← 6 analytics JOIN queries
│
├── run.sh                             ← Build & run (Linux)
├── run.bat                            ← Build & run (Windows)
└── README.md
```

---

## Prerequisites

| Tool              | Version  | Notes                                          |
| ----------------- | -------- | ---------------------------------------------- |
| Java JDK          | 11 or 17 | Must match JavaFX version                      |
| JavaFX SDK        | 17.0.19  | Download separately — not bundled              |
| MS SQL Server     | 2017+    | Must be running on port 1433                   |
| MSSQL JDBC Driver | 13.4.0   | Already bundled in `lib/` — no download needed |

---

## Installation & Running

### Linux (Arch / EndeavourOS)

**1. Install Java**

```bash
sudo pacman -S jdk17-openjdk
```

**2. Download JavaFX SDK**

```bash
cd ~/Downloads
# Download from https://gluonhq.com/products/javafx/ → JavaFX 17 LTS → Linux → SDK
unzip openjfx-17*_linux-x64_bin-sdk.zip -d ~/javafx-sdk
```

**3. Install and start MS SQL Server**

```bash
yay -S mssql-server
sudo /opt/mssql/bin/mssql-conf setup   # set your SA password here
sudo systemctl start mssql-server
sudo systemctl enable mssql-server     # auto-start on boot
```

**4. Create the database**

```bash
sqlcmd -S localhost -U sa -P 'YourPassword' -No -Q "CREATE DATABASE AcademicPortalDB"
sqlcmd -S localhost -U sa -P 'YourPassword' -No -d AcademicPortalDB -i sql/Phase2.sql

# Verify — should print 10
sqlcmd -S localhost -U sa -P 'YourPassword' -No -Q "USE AcademicPortalDB; SELECT COUNT(*) FROM STUDENT"
```

**5. Set your password**

```bash
# Open src/db/DBConnection.java and change:
private static final String PASSWORD = "123";
# to your actual SA password
```

**6. Set the JavaFX path**

```bash
# Open run.sh and update the version number to match what you extracted:
JAVAFX_LIB="$HOME/javafx-sdk/javafx-sdk-17.0.19/lib"
```

**7. Run**

```bash
cd ~/path/to/AcademicPortal
chmod +x run.sh
./run.sh
```

---

### Windows

**1. Install Java JDK 17**
Download from https://adoptium.net — check "Add to PATH" during install.

**2. Download JavaFX SDK 17**
Download from https://gluonhq.com/products/javafx/ → Windows → SDK → zip.
Extract to `C:\javafx-sdk\` so `C:\javafx-sdk\lib\` exists.

**3. Install MS SQL Server**
Download SQL Server 2022 Developer (free) from Microsoft's website. Note your SA password during setup.

**4. Create the database**

```cmd
sqlcmd -S localhost -U sa -P "YourPassword" -Q "CREATE DATABASE AcademicPortalDB"
sqlcmd -S localhost -U sa -P "YourPassword" -d AcademicPortalDB -i sql\Phase2.sql
```

**5. Set your password in `src\db\DBConnection.java`**

**6. Run**

```cmd
run.bat
```

---

## Troubleshooting

| Error                                     | Cause                                 | Fix                                                      |
| ----------------------------------------- | ------------------------------------- | -------------------------------------------------------- |
| `Cannot open database "AcademicPortalDB"` | DB not created yet                    | Run `CREATE DATABASE` then `Phase2.sql`                  |
| `Login failed for user 'sa'`              | Wrong password in `DBConnection.java` | Update the `PASSWORD` field                              |
| `SSL certificate verify failed`           | sqlcmd strict SSL on Linux            | Add `-No` flag to all sqlcmd commands                    |
| `module not found: javafx.controls`       | Wrong JavaFX path in `run.sh`         | Update `JAVAFX_LIB` to your exact extracted version      |
| `ClassNotFoundException: SQLServerDriver` | JDBC jar not on classpath             | Ensure `run.sh` includes `-cp "$JDBC_JAR"`               |
| `Connection refused` on port 1433         | SQL Server not running                | `sudo systemctl start mssql-server`                      |
| `Compilation failed`                      | Wrong directory                       | Must run `./run.sh` from inside `AcademicPortal/` folder |

---

## Team

| Name            | ID         |
| --------------- | ---------- |
| _Beshoy Fomail_ | _20240124_ |
| _Mohamed Tamer_ | _20240485_ |

---

<div align="center">

_IS211 / SIS211 — Introduction to Database · Cairo University FCAI · Spring 2026_

</div>
