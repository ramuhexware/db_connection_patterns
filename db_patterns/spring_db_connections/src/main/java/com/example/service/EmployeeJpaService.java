package com.example.service;

import com.example.entity.Employee;
import com.example.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Pattern 3: Spring Data JPA with Hibernate (The Standard)
 * 
 * Demonstrates high-level Object-Relational Mapping (ORM) using Spring Data JPA repositories
 * backed by Hibernate. It manages SQL generation, entity lifecycles, association mapping, 
 * caching, and automatic transaction handling seamlessly.
 */
@Service
@Transactional
public class EmployeeJpaService {

    private final EmployeeRepository employeeRepository;

    public EmployeeJpaService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    /**
     * Create or Update an employee (persists or merges entity).
     */
    public Employee saveEmployee(Employee employee) {
        return employeeRepository.save(employee);
    }

    /**
     * Read: Retrieve employee by ID.
     */
    @Transactional(readOnly = true)
    public Optional<Employee> getEmployeeById(Long id) {
        return employeeRepository.findById(id);
    }

    /**
     * Read: Retrieve employee by Email.
     */
    @Transactional(readOnly = true)
    public Optional<Employee> getEmployeeByEmail(String email) {
        return employeeRepository.findByEmail(email);
    }

    /**
     * Read: Retrieve all employees.
     */
    @Transactional(readOnly = true)
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    /**
     * Update: Performs field updates inside a managed transaction.
     * Note: Hibernate dirty-checking automatically commits the changes to database.
     */
    public Employee updateEmployeeSalary(Long id, Double newSalary) {
        Optional<Employee> optionalEmp = employeeRepository.findById(id);
        if (optionalEmp.isPresent()) {
            Employee employee = optionalEmp.get();
            employee.setSalary(newSalary);
            // JPA dirty checking will update the entity upon transaction commit
            return employee;
        }
        throw new IllegalArgumentException("Employee not found with ID: " + id);
    }

    /**
     * Delete an employee by ID.
     */
    public void deleteEmployeeById(Long id) {
        employeeRepository.deleteById(id);
    }
}
