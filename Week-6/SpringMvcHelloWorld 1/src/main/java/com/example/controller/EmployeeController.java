package com.example.controller;

import com.example.model.Employee;
import com.example.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles all Employee-related web pages and REST API endpoints.
 *
 * ─── JSP UI routes (browser) ───────────────────────────────────────────────
 *   GET  /employee/register        Show employee registration form
 *   POST /employee/register        Save employee, show summary page
 *   GET  /employee/summary         Protected page listing all employees (requires login)
 *
 * ─── REST API routes (Postman) ─────────────────────────────────────────────
 *   Both /employee/api/... and the shorter /api/employees/... aliases work.
 *   All REST routes under /employee/api/** require a valid JWT token.
 *   Send:  Authorization: Bearer <token>
 *   Get a token first from: POST /api/auth/login
 *
 *   POST   /employee/api/employees          Create employee
 *   GET    /employee/api/employees          List all employees
 *   GET    /employee/api/employees/{id}     Get one employee by ID
 *   PUT    /employee/api/employees/{id}     Update employee
 *   DELETE /employee/api/employees/{id}     Delete employee
 *
 *   Alias routes (same behaviour, shorter URL):
 *   POST   /api/employees
 *   GET    /api/employees
 *   GET    /api/employees/{id}
 *   PUT    /api/employees/{id}
 *   DELETE /api/employees/{id}
 *
 * ─── REST response format ──────────────────────────────────────────────────
 *   Success (HTTP 200):
 *     { "status": "success", "employee": { "id": 1, "name": "...", ... } }
 *
 *   Validation error (HTTP 400):
 *     { "status": "error", "errors": { "name": "Name is required", ... } }
 *
 *   Not found (HTTP 404):
 *     { "status": "error", "message": "Employee not found" }
 */
@Controller
@RequestMapping("/employee")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    // =========================================================================
    // JSP UI routes
    // =========================================================================

    @GetMapping("/register")
    public String showRegistrationForm() {
        return "employeeForm";
    }

    @PostMapping("/register")
    public String registerEmployee(
            @RequestParam("name") String name,
            @RequestParam("email") String email,
            @RequestParam("contactNumber") String contactNumber,
            @RequestParam("position") String position,
            Model model) {

        Employee employee = employeeService.registerEmployee(name, email, contactNumber, position);
        model.addAttribute("employee", employee);
        return "employeeSummary";
    }

    @GetMapping("/summary")
    public String showSummary(Model model) {
        model.addAttribute("employees", employeeService.getAllEmployees());
        return "employeeSummaryList";
    }

    // =========================================================================
    // REST API — primary paths: /employee/api/employees (protected by JWT interceptor)
    // =========================================================================

    @PostMapping("/api/employees")
    @ResponseBody
    public ResponseEntity<?> createEmployee(
            @Valid @RequestBody Employee employee,
            BindingResult result) {
        return handleCreate(employee, result);
    }

    @GetMapping("/api/employees")
    @ResponseBody
    public List<Employee> getAll() {
        return employeeService.getAllEmployees();
    }

    @GetMapping("/api/employees/{id}")
    @ResponseBody
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return handleGetById(id);
    }

    @PutMapping("/api/employees/{id}")
    @ResponseBody
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Employee employee) {
        return handleUpdate(id, employee);
    }

    @DeleteMapping("/api/employees/{id}")
    @ResponseBody
    public ResponseEntity<?> delete(@PathVariable Long id) {
        return handleDelete(id);
    }

    // =========================================================================
    // REST API — alias paths: /api/employees (also works, for Postman convenience)
    // These are mapped on a separate controller class so Spring does not complain
    // about ambiguous mappings. See EmployeeApiAliasController below.
    // =========================================================================

    // =========================================================================
    // Shared logic extracted so alias controller can reuse it without duplication
    // =========================================================================

    ResponseEntity<?> handleCreate(Employee employee, BindingResult result) {
        if (result.hasErrors()) {
            Map<String, String> fieldErrors = new HashMap<>();
            for (FieldError e : result.getFieldErrors()) {
                fieldErrors.put(e.getField(), e.getDefaultMessage());
            }
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("status", "error");
            errorResponse.put("errors", fieldErrors);
            return ResponseEntity.badRequest().body(errorResponse);
        }

        Employee saved = employeeService.registerEmployee(
                employee.getName(),
                employee.getEmail(),
                employee.getContactNumber(),
                employee.getPosition()
        );

        Map<String, Object> successResponse = new HashMap<>();
        successResponse.put("status", "success");
        successResponse.put("employee", saved);
        return ResponseEntity.ok(successResponse);
    }

    ResponseEntity<?> handleGetById(Long id) {
        Employee e = employeeService.getEmployeeById(id);
        if (e == null) {
            Map<String, Object> notFound = new HashMap<>();
            notFound.put("status", "error");
            notFound.put("message", "Employee not found");
            return ResponseEntity.status(404).body(notFound);
        }
        return ResponseEntity.ok(e);
    }

    ResponseEntity<?> handleUpdate(Long id, Employee employee) {
        Employee updated = employeeService.updateEmployee(id, employee);
        if (updated == null) {
            Map<String, Object> notFound = new HashMap<>();
            notFound.put("status", "error");
            notFound.put("message", "Employee not found");
            return ResponseEntity.status(404).body(notFound);
        }
        return ResponseEntity.ok(updated);
    }

    ResponseEntity<?> handleDelete(Long id) {
        boolean deleted = employeeService.deleteEmployee(id);
        if (!deleted) {
            Map<String, Object> notFound = new HashMap<>();
            notFound.put("status", "error");
            notFound.put("message", "Employee not found");
            return ResponseEntity.status(404).body(notFound);
        }
        Map<String, Object> ok = new HashMap<>();
        ok.put("status", "success");
        ok.put("message", "Employee deleted");
        return ResponseEntity.ok(ok);
    }
}
