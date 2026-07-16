package com.example.service;

import com.example.entity.Employee;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Pattern 2: Spring JDBC (Spring JdbcTemplate)
 * 
 * Demonstrates using Spring's JdbcTemplate for executing SQL statements.
 * JdbcTemplate handles connection acquisition, resource cleanup, exception translation (to Spring's 
 * DataAccessException hierarchy), and simplifies row mapping.
 */
@Service
public class EmployeeJdbcService {

    private final JdbcTemplate jdbcTemplate;

    // RowMapper definition to map database rows to Employee domain objects
    private final RowMapper<Employee> employeeRowMapper = new RowMapper<>() {
        @Override
        public Employee mapRow(ResultSet rs, int rowNum) throws SQLException {
            return new Employee(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getDouble("salary")
            );
        }
    };

    public EmployeeJdbcService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Create/Insert a new Employee record.
     */
    public int createEmployee(Employee employee) {
        String sql = "INSERT INTO employees (id, name, email, salary) VALUES (?, ?, ?, ?)";
        return jdbcTemplate.update(sql, employee.getId(), employee.getName(), employee.getEmail(), employee.getSalary());
    }

    /**
     * Read/Query a single Employee by ID.
     */
    public Employee getEmployeeById(Long id) {
        String sql = "SELECT id, name, email, salary FROM employees WHERE id = ?";
        return jdbcTemplate.queryForObject(sql, employeeRowMapper, id);
    }

    /**
     * Read/Query all Employees.
     */
    public List<Employee> getAllEmployees() {
        String sql = "SELECT id, name, email, salary FROM employees";
        return jdbcTemplate.query(sql, employeeRowMapper);
    }

    /**
     * Update an existing Employee.
     */
    public int updateEmployee(Employee employee) {
        String sql = "UPDATE employees SET name = ?, email = ?, salary = ? WHERE id = ?";
        return jdbcTemplate.update(sql, employee.getName(), employee.getEmail(), employee.getSalary(), employee.getId());
    }

    /**
     * Delete an Employee by ID.
     */
    public int deleteEmployee(Long id) {
        String sql = "DELETE FROM employees WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }
}
