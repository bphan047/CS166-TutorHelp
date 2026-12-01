# TutorHelp 📚

A Java application that connects students with tutors for academic assistance. Students can post tutoring requests, find available tutors, and manage tutoring sessions.

**Group Members:** Brandon Phan, Jacob

---

## What It Does

- **Students** can post tutoring requests and apply to available tutor postings.
- **Tutors** can browse student requests, post tutoring opportunities, and apply to sessions.
- **Both users** have dashboards for managing tutoring sessions, applications, and reviews.
- **Admins** have a dashboard for managing users, sessions, and reviews.

---

## Feature List

The following features have been implemented in the Java interface:

- Student and Tutor registration and login menus
- Password hashing and verification using jBCrypt
- Role-based Student, Tutor, and Admin dashboard menus
- Tutoring session creation and browsing forms
- Session application and applicant acceptance menus
- Session updating and cancellation forms
- Review submission forms
- Admin account and review management menus
- PostgreSQL database connection using JDBC

---

## Application Menus

| Menu | Description |
|---|---|
| Main Menu | Register, Login, Exit |
| Student Dashboard | Browse sessions, post requests, apply, manage sessions, write reviews |
| Tutor Dashboard | Browse requests, post opportunities, apply, manage sessions, write reviews |
| Admin Dashboard | View users, sessions, reviews, ban users, remove reviews |

---

## Tools, Libraries, and Technologies

### Java Application

- **Java:** Main programming language
- **JDBC:** Connects the Java application to PostgreSQL
- **jBCrypt:** Used for password hashing and verification

### Database

- **PostgreSQL:** Relational database for TutorHelp
- **SQL:** Used for database operations

---

## How to Run

**Requirements:**
- Java JDK
- PostgreSQL
- PostgreSQL JDBC driver
- jBCrypt

### Compile and Run

```bash
cd TutorHelp
source compile.sh
```

The application connects to the CS166 PostgreSQL database and displays the main menu.

*TBF: Database recreation/setup instructions will be added when done*

---

## Project Structure

```text
TutorHelp/
|-- EmbeddedSQL.java
|-- compile.sh
|-- pg73jdbc3.jar
|-- jbcrypt-0.4.jar
|-- README.md
```

*TBF: More project files will be added as development continues.*

---

## Team Member Contribution

### Brandon — Java Application Development

- Created the TutorHelp Java application using the CS166 Lab 6 `EmbeddedSQL.java` template.
- Implemented the Java terminal interface and menu navigation.
- Created Student, Tutor, and Admin dashboard menus.
- Developed registration and login interface workflows.
- Integrated jBCrypt for password hashing and verification.
- Implemented Java input handling for tutoring sessions, applications, reviews, and admin operations.
- Configured and successfully tested the PostgreSQL JDBC connection.

### Jacob — Database Development

*To be updated as database functionality, SQL queries, indexing, and security are implemented.*

---

## Project Documentation

*To be added as the SQL queries, indexing analysis, testing, and final report are completed.*
