# Spring Boot Oracle Database Connection Patterns

This sub-project demonstrates three connection patterns for Oracle Database within a Spring Boot application:
1. **Pattern 2: Spring JDBC (Spring JdbcTemplate)**
2. **Pattern 3: Spring Data JPA with Hibernate (The Standard)**
3. **Pattern 4: Oracle UCP with Spring Data (Enterprise)**

All three patterns utilize a custom configured Oracle Universal Connection Pool (UCP) DataSource.

## Requirements
- Java 21+
- Maven 3.x+
- An active Oracle Database instance (optional, defaults to `jdbc:oracle:thin:@localhost:1521/ORCL`)

## Configuration
The database connection parameters can be configured in `src/main/resources/application.properties` or via environment variables:
- `DB_URL`: JDBC thin connection URL (default: `jdbc:oracle:thin:@localhost:1521/ORCL`)
- `DB_USER`: Database username (default: `system`)
- `DB_PASSWORD`: Database password (default: `oracle_password`)

## Compilation
To compile the Spring Boot application:
```bash
mvn clean compile
```

## Running the Application
To run the Spring Boot application using Maven:
```bash
mvn spring-boot:run
```

When run, the application will execute a `CommandLineRunner` that showcases:
- Creating, reading, updating, and deleting records using **JdbcTemplate**.
- Creating, reading, updating, and deleting records using **Spring Data JPA & Hibernate**.
- Direct interactions with **Oracle UCP** and printing connection pool statistics (active connections, capacity, wait times, etc.).
