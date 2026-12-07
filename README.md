# Rainwater Harvesting & Usage Monitoring System

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![JavaFX](https://img.shields.io/badge/JavaFX-21.0.2-blue)
![MySQL](https://img.shields.io/badge/MySQL-8.0.16%2B-4479A1)
![Maven](https://img.shields.io/badge/Build-Maven-C71A36)
![Platform](https://img.shields.io/badge/Platform-Desktop-lightgrey)

A JavaFX desktop application for monitoring rainwater harvesting, water storage, consumption, and overflow across multiple buildings. The system uses MySQL to persist records and generate analytical reports, helping users understand how harvested rainwater is collected, stored, and utilized.

Developed as an academic project combining **Database Management Systems (DBMS)** and **Object-Oriented Programming (OOP)** concepts with a practical water conservation problem.

## Features

- **Building management:** Register buildings with their rooftop area and roof material.
- **Rainfall monitoring:** Enter dated rainfall measurements and estimate harvestable rainwater.
- **Tank management:** Configure one storage tank per building and monitor its capacity, current water level, and utilization.
- **Water usage tracking:** Record water consumption by date and purpose, with validation against available storage.
- **Overflow tracking:** Calculate the portion of harvested water that cannot be stored.
- **Reports and visualization:** Generate building-wise monthly summaries and annual harvested-versus-used water charts.
- **Data export:** Save monthly reports as CSV or TXT files.
- **Sample dataset:** Populate an empty database with synthetic records for demonstration.
- **Persistent storage:** Store application data in MySQL using JDBC, prepared statements, constraints, and transactions.

## Technology Stack

| Component | Technology |
| --- | --- |
| Programming language | Java 17+ |
| Frontend | JavaFX 21.0.2 |
| Backend | Java service and DAO layers |
| Relational database | MySQL 8.0.16+ (8.4 recommended) |
| Database connectivity | JDBC / MySQL Connector/J 8.4.0 |
| Build and dependency management | Apache Maven |
| Database administration (optional) | MySQL Workbench |
| Reporting | JavaFX BarChart, CSV and TXT export |

## System Architecture

```mermaid
flowchart TD
    A[JavaFX User Interface] --> B[Java Service Layer]
    A --> C[DAO Layer]
    B --> C
    B --> D[Models and Harvest Calculator]
    C --> E[JDBC / MySQL Connector/J]
    E --> F[(MySQL Database)]
    F --> G[Monthly Water Summary View]
    G --> C
```

The application separates presentation, business logic, and data access to improve maintainability. The Java service layer handles rainfall calculations, storage updates, usage validation, and reporting. Data Access Objects (DAOs) execute SQL queries through JDBC.

## Database Design

The relational database contains five tables and one analytical view.

| Table | Description |
| --- | --- |
| `building` | Building name, rooftop area, and roof material |
| `tank` | Tank capacity and current water level |
| `rainfall` | Dated rainfall measurements |
| `usage_log` | Water consumption and its purpose |
| `harvest_log` | Estimated harvested, stored, and overflow volumes |

### Entity-Relationship Diagram

```mermaid
erDiagram
    BUILDING ||--o| TANK : has
    BUILDING ||--o{ RAINFALL : records
    BUILDING ||--o{ USAGE_LOG : tracks
    BUILDING ||--o{ HARVEST_LOG : generates

    BUILDING {
        INT id PK
        VARCHAR name
        DOUBLE roof_area
        VARCHAR roof_type
    }
    TANK {
        INT id PK
        INT building_id FK, UK
        DOUBLE capacity
        DOUBLE current_level
    }
    RAINFALL {
        INT id PK
        INT building_id FK
        DATE rain_date
        DOUBLE rainfall_mm
    }
    USAGE_LOG {
        INT id PK
        INT building_id FK
        DATE use_date
        DOUBLE litres
        VARCHAR purpose
    }
    HARVEST_LOG {
        INT id PK
        INT building_id FK
        DATE log_date
        DOUBLE harvested
        DOUBLE stored
        DOUBLE overflow
    }
```

Each building can have at most one tank and multiple rainfall, usage, and harvesting records. Foreign keys maintain referential integrity; deleting a building cascades to its associated records.

### DBMS Concepts Implemented

| Concept | Implementation |
| --- | --- |
| Primary and foreign keys | Identify records and link related tables |
| Constraints | `NOT NULL`, `UNIQUE`, `CHECK`, and referential integrity |
| CRUD operations | Building management, data entry, retrieval, and tank updates |
| Joins | Combine building information with tank and report records |
| Aggregation | `SUM`, `AVG`, `COUNT`, `GROUP BY`, and `HAVING` |
| Subqueries | Identify buildings with above-average recorded water consumption in the analysis script |
| Views | `monthly_water_summary` combines and aggregates water events |
| Indexes | Date indexes on rainfall, usage, and harvesting records |
| Transactions | Commit or roll back related tank and log updates together |
| Concurrency control | Per-building row locks during tank, rainfall, and usage operations |
| Prepared statements | Parameterized SQL for database operations |

The view `monthly_water_summary` uses `UNION ALL` and aggregation to avoid double-counting records when a building has multiple rainfall or usage events in the same month.

## Rainwater Harvesting Calculation

The application estimates rainwater harvesting potential using:

**Harvested water (L) = Roof area (m²) × Rainfall (mm) × Runoff coefficient**

The runoff coefficient represents the estimated fraction of rainfall that can be collected from a roof surface. The application uses the following fixed model values:

| Roof material | Runoff coefficient |
| --- | ---: |
| Concrete | 0.85 |
| Metal | 0.90 |
| Tile | 0.65 |

For example, a concrete roof of 100 m² receiving 20 mm of rainfall has an estimated harvesting potential of **1,700 litres**.

The system adds this estimated volume to the tank up to its available capacity and records the remainder as overflow. If no tank is registered, the entire estimated volume is recorded as overflow/runoff.

## Project Structure

```text
.
├── pom.xml
├── README.md
├── .gitignore
├── sql/
│   ├── 01_create_database.sql
│   └── 02_analysis_queries.sql
└── src/
    └── main/
        ├── java/
        │   └── rwh/
        │       ├── ConsoleDemo.java
        │       ├── dao/          # SQL queries and data access
        │       ├── exception/    # Custom exceptions
        │       ├── model/        # Domain objects and records
        │       ├── service/      # Business logic and reporting
        │       ├── ui/           # JavaFX screens and application entry point
        │       └── util/         # JDBC connection, sample data and export
        └── resources/
            └── schema.sql       # MySQL tables, constraints and view
```

## Getting Started

### 1. Prerequisites

- JDK 17 or later (JDK 21 is also suitable)
- Apache Maven
- MySQL Server 8.0.16 or later, running locally
- MySQL Workbench (optional, for database administration)
- Internet access for the initial Maven dependency download

Verify that Java and Maven are available:

```bash
java -version
mvn -v
```

### 2. Obtain the source code

Download the repository using GitHub's **Code → Download ZIP** option, or clone it using the URL shown on the repository's Code menu. Open a terminal in the project folder containing `pom.xml`.

### 3. Create the MySQL database

Connect to MySQL Server using MySQL Workbench or the MySQL command-line client. Execute [`sql/01_create_database.sql`](sql/01_create_database.sql), or run:

```sql
CREATE DATABASE IF NOT EXISTS rwh_db;
USE rwh_db;
```

The application initializes its tables and view automatically at startup using [`src/main/resources/schema.sql`](src/main/resources/schema.sql). The configured account must have the required schema creation and data access privileges. The database creation script also includes optional instructions for configuring a dedicated application account.

### 4. Configure database credentials

In Windows PowerShell, run the following commands using your own MySQL username and password:

```powershell
$env:RWH_DB_USER = "root"
$secret = Read-Host "Enter MySQL password" -AsSecureString
$env:RWH_DB_PASSWORD = [System.Net.NetworkCredential]::new("", $secret).Password
```

For Linux/macOS using Bash:

```bash
export RWH_DB_USER="root"
read -r -s -p "Enter MySQL password: " RWH_DB_PASSWORD
export RWH_DB_PASSWORD
printf '\n'
```

The application supports these environment variables:

| Variable | Default value |
| --- | --- |
| `RWH_DB_URL` | `jdbc:mysql://localhost:3306/rwh_db` |
| `RWH_DB_USER` | `root` |
| `RWH_DB_PASSWORD` | Empty string |

If your server uses a different host, port, or database name, set `RWH_DB_URL` accordingly. Use a dedicated database account instead of root where possible. Do not commit real credentials to GitHub. The empty default password is for local compatibility only; use a password-protected account.

### 5. Launch the application

From the **same terminal session** used to set the environment variables, run:

```bash
mvn clean javafx:run
```

Alternatively, open `pom.xml` as a Maven project in IntelliJ IDEA and configure the environment variables in a Maven run configuration for the `javafx:run` goal.

### 6. Use the application

1. Open the **Buildings** tab and register a building with its roof details.
2. Open **Tanks** and configure a storage tank for that building.
3. Use **Rainfall** to enter a rainfall measurement and calculate harvestable water.
4. Use **Usage** to record water consumed for a particular purpose.
5. Open **Reports**, select a month and year, and generate or export the report.

For a quick demonstration, select **Load sample data** on the main screen. This works only when no buildings exist in the database. The generated records are synthetic, not actual environmental measurements.

## SQL Analysis

After launching the application and entering or loading data, run these queries in MySQL Workbench:

```sql
USE rwh_db;
SHOW TABLES;
SELECT * FROM building;
SELECT * FROM tank;
SELECT * FROM rainfall;
SELECT * FROM usage_log;
SELECT * FROM harvest_log;
SELECT * FROM monthly_water_summary;
```

The [`sql/02_analysis_queries.sql`](sql/02_analysis_queries.sql) file contains additional queries to examine tank utilization, consumption by purpose, above-average water usage, monthly storage efficiency, and repeated overflow events.

## Java Concepts Applied

- Encapsulation, inheritance, abstraction, and polymorphism in domain models and roof types.
- Interfaces (`DAO<T>`, `Calculable`, and `Reportable`).
- Method overloading in harvesting calculations and rainfall recording.
- Collections, arrays, custom exception handling, and file I/O.
- JDBC, the DAO pattern, and separation of concerns.

## Verification and Troubleshooting

The non-GUI Java source was compiled and the console demonstration executed during the MySQL conversion. Full GUI and live database integration should be verified in the local environment.

| Issue | Suggested fix |
| --- | --- |
| `Access denied` | Check database credentials and account privileges. |
| `Unknown database` | Create `rwh_db` before launching the application. |
| `Communications link failure` | Check that MySQL Server is running and the URL and port are correct. |
| `mvn` not recognized | Install Maven and configure its `bin` directory in PATH. |
| Schema initialization fails | Check the MySQL version and database privileges, including view creation and replacement. |

## Scope and Limitations

- This is a desktop application, not a hosted website.
- Rainfall is entered manually and harvested volumes are estimates, not physical sensor measurements. Groundwater recharge itself is not measured.
- Each building supports one storage tank, and utilization reflects its current level rather than historical snapshots.
- This MySQL edition replaces the original SQLite implementation. Existing SQLite records are not automatically migrated.
- Database triggers, stored procedures, and automated integration tests are not implemented in the supplied version.

## Future Enhancements

- Integrate IoT-based rainfall and tank-level sensors.
- Support multiple tanks per building and historical storage tracking.
- Track groundwater recharge, leakage, and maintenance separately.
- Introduce user authentication and role-based access control.
- Add automated database and service-layer tests.
- Explore cloud hosting and a browser-based dashboard.

## Project Acknowledgements

Academic project developed with AI-assisted coding and documentation support, including the migration from SQLite to MySQL.
