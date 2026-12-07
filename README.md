# Rainwater Harvesting & Usage Monitoring System

A JavaFX desktop application that uses MySQL to monitor rainwater harvesting, storage, consumption and overflow across multiple buildings.

## Problem Statement

Rainwater collected from rooftops is often underutilized due to inadequate monitoring of water collection, storage and consumption. Without proper records, it becomes difficult to estimate harvesting potential, track water usage and identify water wastage.

This project provides a centralized system to manage and analyse these records, supporting better rainwater utilization and conservation.

## Objectives Achieved

- Manage building details, rooftop areas and roof materials.
- Record rainfall and estimate the amount of harvestable rainwater.
- Monitor storage tank capacity, water levels and overflow.
- Track water consumption by date and purpose.
- Generate monthly reports and annual charts to analyse water collection and usage.
- Export reports in CSV and TXT formats.
- Store and manage records using a relational database with primary keys, foreign keys, constraints, joins, views and transactions.

Rainfall is entered manually, and harvested water volumes are calculated estimates rather than sensor measurements.

## Technology Stack

| Component | Technology |
| --- | --- |
| Frontend | JavaFX |
| Backend | Java |
| Database | MySQL |
| Database connectivity | JDBC |
| Build tool | Maven |

## How to Run

### 1. Prerequisites

- Java JDK 17 or above
- Apache Maven
- MySQL Server 8.0.16 or above
- MySQL Workbench (optional)

### 2. Download the Project

Clone the repository or download and extract it using **Code → Download ZIP** on GitHub. Open a terminal in the project directory containing `pom.xml`.

### 3. Set Up MySQL

Start MySQL Server and execute the following query in MySQL Workbench or the MySQL command-line client:

```sql
CREATE DATABASE IF NOT EXISTS rwh_db;
```

The required tables and view are automatically created when the application starts, provided the database account has the required permissions.

### 4. Configure Database Credentials

In Windows PowerShell, execute:

```powershell
$env:RWH_DB_USER = "root"
$secret = Read-Host "Enter MySQL password" -AsSecureString
$env:RWH_DB_PASSWORD = [System.Net.NetworkCredential]::new("", $secret).Password
```

Replace `root` with your MySQL username if different. The default connection URL is `jdbc:mysql://localhost:3306/rwh_db`. Set `RWH_DB_URL` if your connection URL differs.

Do not hardcode or upload database passwords to GitHub.

### 5. Launch the Application

Run the following command in the same terminal:

```bash
mvn clean javafx:run
```

Once the application opens, register a building, configure a tank, enter rainfall and water usage records, and explore the Reports tab. Alternatively, click **Load sample data** to populate an empty database with demonstration records.

## Acknowledgements

Academic DBMS and OOP project developed with AI-assisted coding and documentation support.
