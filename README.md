LabZimmet
University laboratory equipment reservations and inventory management, built with Java and Spring Boot.




LabZimmet helps universities manage shared laboratory equipment from the initial reservation request through staff approval, physical handover, and return. It connects a student-facing equipment catalog with an administrative workflow and tracks equipment types separately from individual physical units.
Project status: An academic software project under active development. It is designed for local demonstration and learning, not yet validated for production use.

Features
For students
- Browse a catalog of laboratory equipment with names, models, and photos.
- Search and inspect equipment details.
- Register, sign in, and submit requests for a selected date range.
- View their own reservations and follow their status.
For administrators
- Review reservation requests and approve or reject them.
- Assign a specific physical equipment unit to an approved reservation.
- Record equipment checkout and return.
- Browse inventory by university and department.
- Create equipment records, add physical units, and increase stock.
- Upload equipment images.
Application fundamentals
- Role-based authorization for student and administrator actions.
- Server-side validation and persistent reservation records.
- Password hashing with BCrypt and CSRF protection for form submissions.
- A relational data model linking users, universities, departments, equipment, units, and reservations.
How it works
1. Discover: A student searches the catalog and selects an equipment type.
2. Request: The student submits the intended borrowing dates. The request starts as PENDING.
3. Review: An administrator approves or rejects the request. Approval assigns an eligible physical unit.
4. Checkout: Staff record the handover of the approved unit.
5. Return: Staff record the unit's return, preserving the reservation history.
This distinction between a catalog item and a serialized physical unit makes it possible to track custody rather than only count stock.
Tech stack
Layer	Technology
Backend	Java 25, Spring Boot 4.1.2, Spring MVC
Templates	Thymeleaf
Frontend	HTML, CSS, JavaScript
Authentication	Spring Security, BCrypt
Persistence	Spring Data JPA, Hibernate, H2
Build and tests	Maven Wrapper, JUnit / Spring Boot Test


Project structure
LabZimmet/
├── .mvn/                         # Maven Wrapper configuration
├── mvnw / mvnw.cmd                # Maven Wrapper scripts
├── pom.xml                        # Dependencies and build configuration
├── src/
│   ├── main/
│   │   ├── java/com/labzimmet/
│   │   │   ├── config/           # Security and application initialization
│   │   │   ├── controller/       # Page and request handlers
│   │   │   ├── entity/           # Domain model
│   │   │   ├── repository/       # Data access
│   │   │   └── service/          # Business rules
│   │   └── resources/
│   │       ├── templates/        # Thymeleaf pages
│   │       ├── static/           # Styles, scripts, and bundled images
│   │       └── application.properties
│   └── test/                      # Unit and integration tests
└── README.md
Runtime database files, backups, and uploaded images are deliberately excluded from the structure above; they are local application data, not source code to publish.
Getting started
Prerequisites
- JDK 25 (the version targeted by the project)
- Git to clone the repository
- A terminal or IDE such as VS Code
Maven does not need to be installed separately because the project includes the Maven Wrapper.
Run locally
Clone the repository from its GitHub page and open the LabZimmet folder. Then run:

Windows (PowerShell)
.\mvnw.cmd spring-boot:run
macOS / Linux
./mvnw spring-boot:run
Open http://localhost:8080 after the application starts.

The default development setup uses a local file-backed H2 database. The working directory matters because the database and equipment photo paths are relative to it. Use the repository root when starting the application.
First-time administrator setup
The project supports an opt-in administrator bootstrap through environment variables. For local setup in PowerShell:
$env:LABZIMMET_BOOTSTRAP_ADMIN = "true"
$env:LABZIMMET_ADMIN_NAME = "Local Administrator"
$env:LABZIMMET_ADMIN_EMAIL = "admin@example.test"
$adminPassword = Read-Host "Administrator password" -AsSecureString
$env:LABZIMMET_ADMIN_PASSWORD = [System.Net.NetworkCredential]::new("", $adminPassword).Password
.\mvnw.cmd spring-boot:run
Use a unique password of at least 12 characters and no more than 72 UTF-8 bytes. Never commit real credentials. Disable the bootstrap flag after initial account creation. A new database also needs initial university/department records; the optional DemoInventorySeeder can provide sample academic data when configured for local development.
Run tests
Windows
.\mvnw.cmd test
macOS / Linux
./mvnw test
Main pages
Page	Route	Purpose
Home	/	Project overview and navigation
Equipment	/ekipmanlar	Search, equipment details, and reservation requests
My Reservations	/rezervasyonlar	Student-specific reservation history
Administration	/yonetim	Reservation decisions and equipment operations


The interface is primarily in Turkish.
Development roadmap
- Strengthen unit-level custody checks for overdue and concurrent checkout scenarios.
- Improve date-range availability before request submission.
- Complete and verify student reservation editing, cancellation, and extension workflows.
- Add equipment condition tracking and clearer handling of unavailable units.
- Improve deployment configuration, database migrations, and backup/restore procedures.
- Expand automated tests and refine responsive UI consistency.
Security and deployment notes
Do not publish or deploy a working data directory as part of the source repository. Keep the following out of Git:
- data/ — H2 database files, which may contain user records and password hashes
- backups/ — database copies
- uploads/ — user-uploaded equipment images
- .env and other files containing credentials
- target/ — generated build output
Review the existing .gitignore and git status before the first commit. An ignore rule does not remove a file already tracked by Git or erase it from commit history. Also review application.properties for local credentials and environment-specific settings.

This project is not production-ready until its security configuration, custody rules, persistence, and deployment behavior have been validated for the intended environment.
Contributing
Bug reports and focused improvement proposals are welcome. For code contributions, keep changes small, explain their effect on reservation or inventory rules, and run the test suite before opening a pull request.
License
No license has been declared for this project. Add a LICENSE file before inviting unrestricted reuse or redistribution.
