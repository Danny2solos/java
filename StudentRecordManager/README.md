# Student Record Manager

A Java desktop application built with **JavaFX**, **JDBC**, and **Microsoft SQL Server** for managing student personal data and simple academic records.

## Features

- Add, edit, delete, and view student details
- Manage subject scores for each student
- Automatic average score calculation
- Automatic Pass/Fail status
- Search by name or class
- Filter by class and performance status
- Modern dashboard-style JavaFX interface
- SQL Server database integration
- Input validation and user alerts

## Project Structure

```text
StudentRecordManager/
├── pom.xml
├── README.md
├── sql/
│   └── student_record_manager.sql
└── src/
    └── main/
        ├── java/
        │   └── com/studentrecordmanager/
        │       ├── MainApp.java
        │       ├── controller/
        │       ├── database/
        │       ├── model/
        │       └── util/
        └── resources/
            ├── application.properties
            ├── css/
            └── fxml/
```

## Tools Required

- JDK 17 or newer
- IntelliJ IDEA
- SQL Server
- SQL Server Management Studio (SSMS) or another SQL tool
- Internet connection once for Maven to download dependencies

## Database Setup

1. Open **SQL Server Management Studio**.
2. Run the script inside:

```text
sql/student_record_manager.sql
```

This creates:
- `StudentRecordManagerDB`
- `students` table
- `academic_records` table
- sample dummy data

## Configure Database Connection

Open this file:

```text
src/main/resources/application.properties
```

Update these values to match your SQL Server settings:

```properties
db.url=jdbc:sqlserver://localhost:1433;databaseName=StudentRecordManagerDB;encrypt=true;trustServerCertificate=true;
db.username=sa
db.password=YourStrongPasswordHere
```

> Change the username and password before running the project.

## How to Run in IntelliJ IDEA

### Option 1: Open as Maven Project

1. Open IntelliJ IDEA.
2. Click **Open**.
3. Select the `StudentRecordManager` folder.
4. Let IntelliJ detect the `pom.xml` file.
5. Wait for dependencies to download.
6. Open `MainApp.java`.
7. Run `MainApp`.

### Option 2: Run with Maven panel

1. Open the Maven tool window in IntelliJ.
2. Go to:

```text
Plugins > javafx > javafx:run
```

3. Run the app.

## Notes About JavaFX

This project uses JavaFX dependencies from Maven, so you do **not** need to manually add the JavaFX SDK if IntelliJ imports the Maven project correctly.

## Main Screens Included

- **Dashboard/Home screen**
- **Student table view**
- **Student form dialog**
- **Academic record form dialog**

## Validation Included

- Full name is required
- Class is required
- Date of birth cannot be in the future
- Subject is required
- Score must be a whole number from 0 to 100

## Performance Logic

- Average score is calculated from all subject scores for a student
- **Pass** when average is **50 or above**
- **Fail** when average is **below 50**
- **No Record** when the student has no subject score yet

## Important Development Notes

- The project is designed to be beginner-friendly
- Code is separated into controller, model, database, and utility packages
- All database credential changes should be made in `application.properties`
- If SQL Server uses a different port or instance, update the JDBC URL accordingly

## Common Fixes

### Login failed for user `sa`
- Make sure SQL Server authentication is enabled
- Confirm the `sa` password is correct

### Certificate trust error
- Keep `trustServerCertificate=true` in the JDBC URL for local development

### Port issue
- Confirm SQL Server is listening on port `1433`
- If your port is different, update `db.url`

## What Is Included in This ZIP

- Full Java source code
- JavaFX FXML files
- CSS styling file
- JDBC database connection code
- SQL setup script
- Dummy/sample data
- README setup guide
- IntelliJ-ready Maven project structure

