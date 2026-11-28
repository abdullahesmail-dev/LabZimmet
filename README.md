
# LabZimmet

**University Laboratory Equipment Reservation & Inventory Management System**

![Java](https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1.2-6DB33F?logo=springboot&logoColor=white)
![Database](https://img.shields.io/badge/Database-H2-3568A8)
![Status](https://img.shields.io/badge/Status-In_Development-orange)

## Overview

LabZimmet is a web-based system designed to manage university laboratory equipment, inventory, and reservations.

The platform allows students to browse available equipment, submit reservation requests, and track their reservation status. Laboratory administrators can manage equipment records, review requests, approve reservations, and record equipment checkout and return.

LabZimmet distinguishes between equipment types and individual physical units, making it possible to maintain inventory records and track equipment custody.

> **Project Status:** An academic software project under active development, intended for learning and local demonstration. It has not yet been validated for production use.

---

## Features

### Student Features

- Browse laboratory equipment with images and detailed information.
- Search for equipment by name or model.
- Create an account and sign in securely.
- Request equipment for selected dates.
- View personal reservation records.
- Track reservation status.

### Administrator Features

- Review incoming reservation requests.
- Approve or reject reservations.
- Assign physical equipment units to approved reservations.
- Record equipment checkout and return.
- Manage inventory by university and department.
- Register new equipment types.
- Increase equipment stock.
- Upload equipment images.

### Security

- Role-based authentication and authorization.
- Password hashing with BCrypt.
- Spring Security integration.
- CSRF protection.
- Server-side input validation.
- Student-specific reservation records.

---

## Technology Stack

| Category | Technology |
|----------|------------|
| Backend | Java 25 |
| Framework | Spring Boot 4.1.2 |
| Architecture | Spring MVC |
| Frontend | HTML5, CSS3, JavaScript |
| Template Engine | Thymeleaf |
| Security | Spring Security |
| Database | H2 Database |
| Persistence | Spring Data JPA, Hibernate |
| Build Tool | Maven |
| Testing | JUnit, Spring Boot Test |
| Development Environment | Visual Studio Code |

---

## System Workflow

The reservation process follows five main stages.

### 1. Equipment Discovery

Students browse the equipment catalog and select the equipment they need.

### 2. Reservation Request

Students choose their intended reservation dates and submit a request.

New requests are initially marked as `PENDING`.

### 3. Administrator Review

An administrator reviews the request and either approves or rejects it.

When approving a reservation, the administrator assigns a specific physical equipment unit.

### 4. Equipment Checkout

After an approved reservation is ready, laboratory staff record the physical handover of the equipment.

### 5. Equipment Return

When the equipment is returned, staff record the return and preserve the reservation history.

---

## Project Structure

```text
LabZimmet/
│
├── .mvn/
│   └── wrapper/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── labzimmet/
│   │   │           ├── config/
│   │   │           ├── controller/
│   │   │           ├── entity/
│   │   │           ├── repository/
│   │   │           ├── service/
│   │   │           └── LabzimmetApplication.java
│   │   │
│   │   └── resources/
│   │       ├── static/
│   │       │   ├── css/
│   │       │   ├── js/
│   │       │   └── images/
│   │       │
│   │       ├── templates/
│   │       │   ├── index.html
│   │       │   ├── equipment.html
│   │       │   ├── reservations.html
│   │       │   └── admin.html
│   │       │
│   │       └── application.properties
│   │
│   └── test/
│
├── .gitignore
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

Runtime database files, backups, and uploaded images should remain outside the public repository.

---

## Getting Started

### Prerequisites

Make sure the following tools are available:

- Java Development Kit (JDK) 25
- Git
- Visual Studio Code or another Java IDE

The project includes Maven Wrapper, so Maven does not need to be installed separately.

### Installation

**1. Clone the repository**

Open your GitHub repository, copy its HTTPS URL, and run:

```bash
git clone <repository-url>
```

Replace `<repository-url>` with the actual URL.

**2. Open the project directory**

```bash
cd LabZimmet
```

**3. Run the application**

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

On macOS or Linux:

```bash
./mvnw spring-boot:run
```

**4. Open the application**

After the server starts, navigate to:

http://localhost:8080

### Database Configuration

LabZimmet uses a local H2 database for development.

The database stores:

- Student and administrator accounts.
- Universities and departments.
- Equipment types and physical units.
- Reservation requests and statuses.
- Equipment assignment and return records.

The application uses file-based database storage. Database and uploaded-image paths depend on the application's working directory.

---

## Administrator Setup

For first-time local setup, an administrator account can be created using environment variables.

On Windows PowerShell:

```powershell
$env:LABZIMMET_BOOTSTRAP_ADMIN = "true"

$env:LABZIMMET_ADMIN_NAME = "Local Administrator"

$env:LABZIMMET_ADMIN_EMAIL = "admin@example.test"

$adminPassword = Read-Host "Administrator password" -AsSecureString

$env:LABZIMMET_ADMIN_PASSWORD = [System.Net.NetworkCredential]::new("", $adminPassword).Password

.\mvnw.cmd spring-boot:run
```

Use a unique password containing at least 12 characters and no more than 72 UTF-8 bytes.

After creating the administrator account, disable the bootstrap flag for subsequent launches.

A new database also requires initial university and department records. The project's optional demo inventory seeder can provide sample data when enabled for local development.

**Never commit administrator passwords or other credentials to the repository.**

---

## Main Application Pages

| Page | Route | Description |
|------|-------|-------------|
| Home | `/` | Application overview |
| Equipment | `/ekipmanlar` | Equipment catalog and reservations |
| My Reservations | `/rezervasyonlar` | Personal reservation history |
| Administration | `/yonetim` | Reservation and inventory management |

The application interface is primarily in Turkish.

---

## Running Tests

The project includes automated tests for application functionality and selected security and reservation workflows.

Run the test suite on Windows:

```powershell
.\mvnw.cmd test
```

On macOS or Linux:

```bash
./mvnw test
```

---

## Development Roadmap

Planned improvements include:

- Stronger equipment checkout and overdue custody safeguards.
- Improved availability checking for selected date ranges.
- Further validation of reservation editing and cancellation.
- Reservation extension and shortening workflows.
- Equipment condition monitoring.
- Improved administrator usability.
- Database migrations and backup procedures.
- Expanded integration testing.
- Improved responsive design.

---

## Security Considerations

Before making the repository public, ensure that the following files and directories are excluded from version control:

```gitignore
/data/
/backups/
/uploads/
/target/

.env
.env.*
!.env.example

*.log
```

These rules should be merged into the existing `.gitignore`.

Git ignore rules do not remove files that were already committed.

Review the repository history, application settings, and configuration files before publishing.

**LabZimmet is not currently intended for production deployment without additional security, persistence, and operational validation.**

---

## Contributing

Bug reports, suggestions, and improvements are welcome.

Contributions should maintain the existing project architecture, include appropriate tests, and avoid unnecessary changes to established reservation and inventory rules.

---

## License

No open-source license has been declared yet.

A `LICENSE` file should be added if the project is intended for open-source distribution.
