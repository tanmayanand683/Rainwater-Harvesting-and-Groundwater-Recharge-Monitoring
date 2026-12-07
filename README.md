# Rainwater Harvesting & Groundwater Recharge Monitoring System

Java 17+ | JavaFX 21 | MySQL 8.0.16+ (8.4 recommended) | JDBC | Maven

This is the existing JavaFX desktop application converted to MySQL. Its five tabs, harvesting calculations, sample data generator, and CSV/TXT export are retained. The monthly report and annual charts now use SQL joins, aggregates and a view instead of aggregating raw rows in Java.

## 1. Prerequisites

- JDK 17 or later (JDK 21 is also suitable).
- Apache Maven; verify with `mvn -v`.
- MySQL Server running locally (port 3306 by default), with a working account. MySQL Workbench is optional but convenient. Workbench alone is not a database server.
- Internet access for Maven's first dependency download.

## 2. Create the database

Connect to the server in MySQL Workbench and execute `sql/01_create_database.sql`, or execute:

```sql
CREATE DATABASE IF NOT EXISTS rwh_db;
```

The application creates its five tables and `monthly_water_summary` view on first launch from `src/main/resources/schema.sql`. You can also execute that file manually after `USE rwh_db;`. The account must have the permissions necessary to create tables/views and read/write data in this schema. The setup script contains optional instructions for creating a dedicated local app user. Use a separate account rather than root for deployment.

## 3. Configure credentials and run (Windows PowerShell)

Open the extracted `rwh-project` directory (the one containing `pom.xml`) in a terminal:

```powershell
$env:RWH_DB_USER = "root"
$env:RWH_DB_PASSWORD = Read-Host "Enter your MySQL password"
mvn clean javafx:run
```

The password prompt above is plain text; the value is not written into source code. For masked input, use:

```powershell
$secret = Read-Host "Enter your MySQL password" -AsSecureString
$env:RWH_DB_PASSWORD = [System.Net.NetworkCredential]::new("", $secret).Password
```

These variables are local to that terminal session and inherited by Maven. For IntelliJ IDEA, open `pom.xml` as a Maven project and add the same environment variables to a Maven run configuration with goal `javafx:run`. Do not commit credentials or IDE settings to GitHub.

Defaults: `RWH_DB_URL=jdbc:mysql://localhost:3306/rwh_db`, `RWH_DB_USER=root`, `RWH_DB_PASSWORD` empty. Set `RWH_DB_URL` only if the host, port, or database name differs. Keep normal TLS settings; use a trusted server for remote connections.

Click **Load sample data** (top right) for a synthetic demo, or register buildings yourself. The button only loads records into a database with no buildings. MySQL persists the records after the app closes.

## 4. Check the database and analytical queries

```sql
USE rwh_db;
SHOW TABLES;
SELECT * FROM building;
SELECT * FROM monthly_water_summary;
```

Run `sql/02_analysis_queries.sql` in Workbench for examples of joins, grouping, aggregation, a nested subquery, views and HAVING. The application itself uses the view and joins in `ReportDAO`.

## 5. Migration details and scope

- SQLite JDBC replaced with MySQL Connector/J 8.4.0.
- MySQL native `DATE` columns and parameterized date-range filters replace text dates and `LIKE` patterns.
- InnoDB, `AUTO_INCREMENT`, explicit foreign keys, uniqueness, indexes and CHECK constraints replace SQLite-specific schema syntax.
- `ON DUPLICATE KEY UPDATE` maintains one tank per building.
- Tank/rainfall/usage operations now share a JDBC transaction, with a per-building row lock and rollback on failure.
- The original five-table data model remains. The added monthly view uses `UNION ALL` before grouping so multiple rainfall and usage rows do not multiply one another in joins.
- No historical data transfer is performed: the supplied ZIP contains source code but no `rwh.db` file. Existing records on your computer remain untouched. If you have an old SQLite database, it needs a separate import.
- The original app estimates harvested volume from manually entered rainfall; it does not measure actual water collection or groundwater recharge with sensors. Tank utilization is current, not historical. Reducing tank capacity still caps the recorded level, as in the original design.
- The conversion preserves the original JavaFX UI; it is not a website. There is no web server to start.

### Troubleshooting

- `Access denied`: verify the username/password and grants for the MySQL account.
- `Unknown database`: execute the database creation script.
- `Communications link failure`: verify the MySQL service is running and the host/port match.
- `mvn` not recognized: install Maven and add its `bin` directory to PATH, or use IntelliJ's Maven tool window.
- Schema initialization failure: ensure MySQL is 8.0.16 or later and the account has CREATE, CREATE VIEW, DROP (for replacing a view), REFERENCES and data access privileges in the database.

## 6. Verification

The non-JavaFX source was compiled with `javac --release 17`, and the original console demo ran successfully. The full Maven/JavaFX application and live MySQL integration must be verified on a computer with Maven, JavaFX dependencies and a running MySQL server.

Console check (does not need a database):

```powershell
mvn compile
java -cp target/classes rwh.ConsoleDemo
```

Suggested integration checks after running the app: create a building, create a tank and edit its capacity (there should still be one tank row), record rainfall, record valid usage, try usage greater than available storage (no change should be committed), generate a monthly report, export CSV, and delete a test building (its related rows should be removed by cascade). Use the sample data for demonstration, not as real measurements.

## How it maps to the requirements
| # | Requirement | Where |
|---|---|---|
| 1 | Register buildings and roof areas | `BuildingTab`, `BuildingDAO`, `Building`, `RoofSurface` subclasses |
| 2 | Record rainfall | `RainfallTab`, `RainfallDAO`, `TankService.recordRainfall` |
| 3 | Estimate harvest potential | `HarvestCalculator` (area x rainfall x coefficient), live estimate in `RainfallTab` |
| 4 | Tank capacity and levels | `StorageTank`, `TankTab`, `TankDAO` |
| 5 | Record usage | `UsageTab`, `TankService.recordUsage`, `UsageDAO` |
| 6 | Overflow and utilization | `StorageTank.addWater` returns overflow; `HarvestLog`; `TankTab` |
| 7 | Monthly reports | `ReportDAO`, `ReportService`, `ReportTab`, `FileExporter` (CSV/TXT) |

## Java concepts used
- **Constructors / this**: `Building`, `StorageTank` (chained constructors with `this(...)`)
- **static / final**: `DBConnection`, `HarvestCalculator` constants, final fields in models
- **Method overloading**: `HarvestCalculator.calculate(...)` (3 forms), `TankService.recordRainfall(...)` (2 forms)
- **Inheritance**: `RoofSurface` -> `ConcreteRoof`, `MetalRoof`, `TileRoof`
- **Interfaces**: `Calculable`, `Reportable`, generic `DAO<T>`
- **Arrays**: `double[12]` yearly totals, readings array in the calculator
- **Collections**: `List`, row mapping in DAOs, and observable JavaFX collections
- **Exceptions**: `InvalidInputException`, `InsufficientWaterException`, `DataAccessException`
- **File handling**: `FileExporter` (try-with-resources, `PrintWriter`)
- **JDBC**: `DBConnection`, `JdbcHelper`, six DAOs, MySQL schema, transactions and prepared statements
- **JavaFX**: `TabPane` with five tabs, `TableView`, `BarChart`, `ProgressBar`, `FileChooser`

## Package layout
```
rwh/model  rwh/service  rwh/dao  rwh/util  rwh/exception  rwh/ui
```
