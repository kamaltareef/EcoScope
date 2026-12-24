# EcoScope

**Urban air and water quality dashboard, built with JavaFX and MySQL**

![Java](https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-25.0.1-1B6AC6)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?logo=mysql&logoColor=white)

EcoScope is a desktop application for exploring air quality and water pollution in cities around the world. It reads city records from a MySQL database, lets you search and filter them, and compares countries or regions with the global average using interactive charts.

## Contents

- [Features](#features)
- [Tech stack](#tech-stack)
- [Getting started](#getting-started)
- [Project structure](#project-structure)
- [Data](#data)
- [Team](#team)

## Features

### Main dashboard

- Browse every city record in a sortable table
- Find the highest and lowest values for air quality and water pollution
- Filter cities by a minimum and maximum value
- View the minimum and maximum records side by side, loaded by two parallel threads

### Analytics window

- Analyze a single country or region, or compare two of them
- Compare results with the global average
- Switch between bar charts, pie charts and summary cards
- Search with autocomplete suggestions

### Console tools

- `Main` analyzes the dataset directly from the CSV file
- `MySQLConnection` runs a set of SQL reports against the database

## Tech stack

| Component | Technology |
|---|---|
| Language | Java 25 |
| User interface | JavaFX 25.0.1 |
| Database | MySQL 8.0 |
| Database access | JDBC (MySQL Connector/J 9.5.0) |
| CSV parsing | OpenCSV 5.12.0 |

## Getting started

These steps are for Windows.

### Prerequisites

- JDK 25
- MySQL Server 8.0
- [JavaFX SDK 25.0.1](https://gluonhq.com/products/javafx/) for Windows
- The [dataset](#data) as a CSV file

### 1. Clone the repository

```powershell
git clone https://github.com/kamaltareef/EcoScope.git
cd EcoScope
```

### 2. Add the JavaFX SDK

The repository does not include JavaFX's native Windows libraries. Extract the SDK you downloaded and use it to replace the `lib/javafx-sdk-25.0.1` folder. The folder should then contain both `bin` and `lib`.

### 3. Create the database

1. Create an empty database:

   ```sql
   CREATE DATABASE kamaldb;
   ```

2. Copy the CSV file into MySQL's upload folder, usually `C:/ProgramData/MySQL/MySQL Server 8.0/Uploads/`.
3. Open `projectDB.sql`, check that the path in `LOAD DATA INFILE` matches your file, and run the script.

> **Note:** The script clears the `environment_data` table before importing.

### 4. Set your database credentials

Set your own MySQL user and password in these files:

| File | Fields |
|---|---|
| `src/PollutionDashboard.java` | `DB_USER`, `DB_PASS` |
| `src/AnalyticsStage.java` | `DB_USER`, `DB_PASS` |
| `src/MySQLConnection.java` | `user`, `password` |

Do not commit your real password.

### 5. Run the application

**From IntelliJ IDEA:** open the project, create a run configuration for `PollutionDashboard`, and add these VM options:

```
--module-path "lib/javafx-sdk-25.0.1/lib" --add-modules javafx.controls,javafx.fxml
```

**From the command line:**

```powershell
javac -encoding UTF-8 -d out --module-path "lib/javafx-sdk-25.0.1/lib" --add-modules javafx.controls -cp "lib/*" src/*.java
java --module-path "lib/javafx-sdk-25.0.1/lib" --add-modules javafx.controls -cp "out;lib/*" PollutionDashboard
```

To run `Main`, first set `filePath` in `src/Main.java` to the location of your CSV file.

## Project structure

```
EcoScope/
├── src/
│   ├── PollutionDashboard.java   # Application entry point and main window
│   ├── AnalyticsStage.java       # Analytics window and charts
│   ├── MySQLConnection.java      # Console SQL reports
│   ├── Main.java                 # Console analysis of the CSV file
│   ├── ReadCsvFile.java          # CSV loader
│   ├── CityQueries.java          # Minimum and maximum queries on CSV data
│   └── CityData.java             # City record model
├── lib/                          # Third-party libraries
└── projectDB.sql                 # Table creation and data import
```

## Data

EcoScope uses the [World Cities Air Quality and Water Pollution](https://www.kaggle.com/datasets/cityapiio/world-cities-air-quality-and-water-polution) dataset from Kaggle. The CSV file is not included in this repository.

Both measures use a scale from 0 to 100, but in opposite directions:

| Measure | 0 | 100 |
|---|---|---|
| Air quality | Poor | Excellent |
| Water pollution | No pollution | Extreme pollution |

## Team

- Kamal Tarif
- Maria Matar
- Ghazal Abu Shibly
- Ali Tellawi
- Adham Safadi

Developed as a course project for Introduction to Systems Programming.
