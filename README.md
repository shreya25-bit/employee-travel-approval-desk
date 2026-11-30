# Employee Travel Approval Desk (JAVA-P032)

A Java-based Employee Travel Approval Management System developed using **Java 21, MySQL 8 and JDBC**.

## About the Project

The Employee Travel Approval Desk is a console-based application designed to simplify and organise employee business travel requests.

It provides a structured process for submitting travel requests, validating company travel policies, managing approval decisions, tracking request status and maintaining approval records.

The application uses a layered architecture to separate user interaction, business logic and database operations.

## Key Features

- **Employee Management:** Maintain employee records and their department and eligibility details.
- **Travel Request Submission:** Submit travel requests with destination, purpose, travel dates and estimated expenses.
- **Automatic Validation:** Validate employee status, travel dates, expense limits and overlapping trips.
- **Approval Management:** Allow managers to approve or reject pending requests with remarks.
- **Status Tracking:** Track requests through Pending, Approved and Rejected statuses.
- **Approval History:** Maintain a record of approval decisions.
- **Reports:** View pending requests, approved departmental expenses and employee travel history.

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 21 | Application development |
| MySQL 8 | Relational database |
| JDBC | Java–database connectivity |
| Eclipse IDE | Development environment |
| MySQL Connector/J | JDBC driver |

## System Architecture

The application follows a four-layer architecture:

1. **Console UI Layer:** Handles user input and displays application output.
2. **Service Layer:** Implements business rules and validation.
3. **DAO Layer:** Handles database operations using JDBC.
4. **Database Layer:** Stores application records in MySQL.

### Application Workflow

1. Employee details are maintained in the database.
2. An employee submits a travel request.
3. The service layer validates the request.
4. A valid request is saved with Pending status.
5. A manager reviews the request and approves or rejects it.
6. The decision and approval history are recorded in the database.
7. Employees can check their request status, and reports can be generated.

## Database Design

The application uses five MySQL tables:

- `Department`
- `Eligibility_Category`
- `Employee`
- `Travel_Request`
- `Approval_History`

These tables maintain employee information, eligibility limits, travel requests and approval records.

## Project Structure

The repository is organised into the following sections:

```text
employee-travel-approval-desk/
│
├── src/
│   └── Java source files
│
├── database/
│   └── SQL setup script
│
├── documentation/
│   └── Employee_Travel_Approval_Desk_Final_v2.docx
│
├── README.md
└── .gitignore
```

## Setup and Execution

### Prerequisites

- Java Development Kit (JDK) 21
- MySQL Server 8.0 or later
- MySQL Connector/J 8.x
- Eclipse IDE or a Java-compatible development environment

### Database Setup

1. Start your MySQL server.
2. Open MySQL Workbench or your preferred MySQL client.
3. Execute the SQL setup script available in the `database` folder.
4. Confirm that the `travel_approval_desk` database has been created.

### Configure Database Connectivity

Update the database connection configuration in `DBConnection.java` to match your local MySQL setup.

**Important:** Database credentials should be stored securely and must not be committed to GitHub.

### Run the Application

1. Open the project in Eclipse.
2. Add MySQL Connector/J to the project's build path.
3. Ensure the database connection is configured correctly.
4. Locate `TravelApprovalApp.java`.
5. Run the application using the Java application option.

## Important Java Concepts Used

- Classes and Objects
- Encapsulation
- Inheritance and Exception Handling
- Abstraction
- ArrayList and HashMap
- JDBC and PreparedStatement
- BigDecimal for monetary calculations
- LocalDate for travel dates
- Database Transactions
- Try-with-resources

## Project Scope and Future Enhancements

The current implementation is a console-based application.

Possible future enhancements include:

- User authentication and role-based access.
- Desktop or web-based interface.
- Automated email notifications.
- Multi-user record locking.
- Exporting reports to PDF or spreadsheets.

## Academic Project

**Project:** Employee Travel Approval Desk  
**Project Code:** JAVA-P032  
**Subject:** Programming in Java (25CSE0202)  
**University:** Chitkara University, Punjab  
**Development:** Java 21 and MySQL 8

---

*This project was developed as part of the Programming in Java coursework.*
