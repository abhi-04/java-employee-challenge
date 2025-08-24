package com.reliaquest.api.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.service.EmployeeService;
import com.reliaquest.api.wrapper.ApiResponse;
import java.util.*;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final RestTemplate restTemplate = new RestTemplate();
    private static final String BASE_URL = "http://localhost:8112/api/v1/employee";

    @Override
    public List<Employee> getAllEmployees() {
        log.info("Fetching all employees from API: {}", BASE_URL);
        try {
            ResponseEntity<Employee[]> response = restTemplate.getForEntity(BASE_URL, Employee[].class);
            Employee[] employees = response.getBody();

            if (employees == null) {
                log.warn("No employees returned from API");
                return Collections.emptyList();
            }
            
            log.debug("Retrieved {} employees", employees.length);
            return Arrays.asList(employees);

        } catch (RestClientException ex) {
            log.error("Error fetching all employees", ex);
            throw ex;
        }
    }

    @Override
    public List<Employee> getEmployeesByNameSearch(String name) {
        log.info("Searching employees by name fragment: {}", name);
        return getAllEmployees().stream()
                .filter(e -> e.getName() != null && e.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }

    @Override
    public Employee getEmployeeById(String id) {
        log.info("Fetching employee by ID: {}", id);
        try {
            ResponseEntity<ApiResponse> response = restTemplate.getForEntity(BASE_URL + "/" + id, ApiResponse.class);
            ApiResponse apiResponse = response.getBody();

            if (apiResponse == null || apiResponse.getData() == null) {
                log.warn("Employee not found for ID: {}", id);
                return null;
            }

            // Convert LinkedHashMap -> Employee
            Employee employee = new ObjectMapper().convertValue(apiResponse.getData(), Employee.class);
            log.debug("Found employee: {}", employee.getName());
            return employee;

        } catch (RestClientException ex) {
            log.error("Error fetching employee by ID {}", id, ex);
            throw ex;
        }
    }

    @Override
    public Integer getHighestSalaryOfEmployees() {
        log.info("Finding highest salary among employees");
        return getAllEmployees().stream()
                .map(Employee::getSalary)
                .filter(Objects::nonNull)
                .max(Integer::compareTo)
                .orElse(0);
    }

    @Override
    public List<String> getTopTenHighestEarningEmployeeNames() {
        log.info("Fetching top 10 highest earning employees");
        return getAllEmployees().stream()
                .filter(e -> e.getSalary() != null)
                .sorted((e1, e2) -> e2.getSalary().compareTo(e1.getSalary()))
                .limit(10)
                .map(Employee::getName)
                .collect(Collectors.toList());
    }

    @Override
    public Employee createEmployee(Employee employee) {
        log.info("Creating new employee: {}", employee.getName());
        try {
            ResponseEntity<ApiResponse> response = restTemplate.postForEntity(BASE_URL, employee, ApiResponse.class);
            ApiResponse apiResponse = response.getBody();

            if (apiResponse == null || apiResponse.getData() == null) {
                log.error("Employee creation failed: {}", employee);
                return null;
            }

            Employee created = new ObjectMapper().convertValue(apiResponse.getData(), Employee.class);
            log.debug("Employee created successfully: {}", created.getName());
            return created;

        } catch (RestClientException ex) {
            log.error("Error creating employee: {}", employee, ex);
            throw ex;
        }
    }

    public String deleteEmployeeByName(String name) {
        log.info("Deleting employee with name: {}", name);
        try {
            restTemplate.delete(BASE_URL + "/" + name);
            log.debug("Deleted employee with name: {}", name);
            return name;
        } catch (RestClientException ex) {
            log.error("Error deleting employee with name {}", name, ex);
            throw ex;
        }
    }

    @Override
    public String deleteEmployeeById(String id) {
        log.info("Deleting employee with ID: {}", id);
        try {
            // First get the employee to get their name
            Employee employee = getEmployeeById(id);
            if (employee == null || employee.getName() == null) {
                log.error("Could not find employee with ID: {}", id);
                throw new RestClientException("Employee not found");
            }

            // Create request body with employee name
            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("name", employee.getName());

            // Send DELETE request with the name in body
            restTemplate.delete(BASE_URL, requestBody);
            log.debug("Deleted employee with name: {}", employee.getName());
            return employee.getName();
        } catch (RestClientException ex) {
            log.error("Error deleting employee with ID {}", id, ex);
            throw ex;
        }
    }
}
