package com.reliaquest.api.controller;

import com.reliaquest.api.model.Employee;
import com.reliaquest.api.service.EmployeeService;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.client.RestClientException;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/employee")
public class EmployeeController implements IEmployeeController<Employee, Employee> {

    private final EmployeeService employeeService;

    @Autowired
    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @Override
    public ResponseEntity<List<Employee>> getAllEmployees() {
        log.info("Fetching all employees");
        List<Employee> employees = employeeService.getAllEmployees();
        if (employees.isEmpty()) {
            log.info("No employees found");
            return ResponseEntity.noContent().build(); // 204
        }
        log.debug("Found {} employees", employees.size());
        return ResponseEntity.ok(employees); // 200
    }

    @Override
    public ResponseEntity<List<Employee>> getEmployeesByNameSearch(String searchString) {
        log.info("Searching employees by name: {}", searchString);
        List<Employee> employees = employeeService.getEmployeesByNameSearch(searchString);
        if (employees.isEmpty()) {
            log.warn("No employees found for search string: {}", searchString);
            return ResponseEntity.notFound().build(); // 404
        }
        return ResponseEntity.ok(employees);
    }

    @Override
    public ResponseEntity<Employee> getEmployeeById(String id) {
        log.info("Fetching employee by ID: {}", id);
        Employee employee = employeeService.getEmployeeById(id);
        if (employee == null) {
            log.warn("Employee not found with ID: {}", id);
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(employee);
    }

    @Override
    public ResponseEntity<Integer> getHighestSalaryOfEmployees() {
        log.info("Fetching highest salary of employees");
        Integer salary = employeeService.getHighestSalaryOfEmployees();
        if (salary == 0) {
            log.info("No salaries found");
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(salary);
    }

    @Override
    public ResponseEntity<List<String>> getTopTenHighestEarningEmployeeNames() {
        log.info("Fetching top 10 highest earning employees");
        List<String> topEmployees = employeeService.getTopTenHighestEarningEmployeeNames();
        if (topEmployees.isEmpty()) {
            log.info("No employees found for top earners");
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(topEmployees);
    }

    @Override
    public ResponseEntity<Employee> createEmployee(Employee employeeInput) {
        log.info("Creating new employee: {}", employeeInput.getName());
        Employee created = employeeService.createEmployee(employeeInput);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Override
    public ResponseEntity<String> deleteEmployeeById(String id) {
        log.info("Deleting employee with ID: {}", id);
        try {
            String deletedName = employeeService.deleteEmployeeById(id);
            log.info("Deleted employee: {}", deletedName);
            return ResponseEntity.ok(deletedName);
        } catch (RestClientException ex) {
            log.error("Failed to delete employee with ID: {}", id, ex);
            return ResponseEntity.notFound().build();
        }
    }
}
