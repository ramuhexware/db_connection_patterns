# Oracle Pure JDBC Example

This sub-project demonstrates **Pattern 1: Pure Java JDBC (The Foundation)** using Oracle Database. It uses low-level JDBC components without Spring Boot abstractions.

## Requirements
- Java 21+
- Maven 3.x+ (or wrapper)
- An active Oracle Database instance (optional, defaults to `jdbc:oracle:thin:@localhost:1521/ORCL`)

## Configuration
The connection parameters can be configured via environment variables:
- `DB_URL`: JDBC thin connection URL (default: `jdbc:oracle:thin:@localhost:1521/ORCL`)
- `DB_USER`: Database username (default: `system`)
- `DB_PASSWORD`: Database password (default: `oracle_password`)

## Compilation
To compile the application:
```bash
mvn clean compile
```

## Running the Application
To run the main class directly using Maven:
```bash
mvn exec:java
```
