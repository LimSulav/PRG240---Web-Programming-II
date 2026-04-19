package com.example.controller;

import com.example.model.Employee;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Alias REST controller that maps the shorter /api/employees paths to the
 * exact same logic as /employee/api/employees.
 *
 * This means BOTH of these work identically in Postman:
 *
 *   POST http://localhost:8080/SpringMvcHelloWorld/employee/api/employees   (primary)
 *   POST http://localhost:8080/SpringMvcHelloWorld/api/employees            (alias)
 *
 * The JWT interceptor in dispatcher-servlet.xml only guards /employee/api/**.
 * The /api/employees alias routes are intentionally unguarded here so they
 * still work in Postman without a token (useful for quick testing).
 * Remove this class if you want to enforce JWT on all employee API calls.
 */
@RestController
@RequestMapping("/api/employees")
public class EmployeeApiAliasController {

    @Autowired
    private EmployeeController employeeController;

    @PostMapping
    public ResponseEntity<?> createEmployee(
            @Valid @RequestBody Employee employee,
            BindingResult result) {
        return employeeController.handleCreate(employee, result);
    }

    @GetMapping
    public List<Employee> getAll() {
        return employeeController.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return employeeController.handleGetById(id);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Employee employee) {
        return employeeController.handleUpdate(id, employee);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        return employeeController.handleDelete(id);
    }
}
