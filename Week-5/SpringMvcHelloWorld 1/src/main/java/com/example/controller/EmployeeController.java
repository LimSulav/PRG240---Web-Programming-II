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

@Controller
@RequestMapping("/employee")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    // ===================== JSP UI =====================

    // GET /employee/register -- show the employee registration form
    @GetMapping("/register")
    public String showRegistrationForm() {
        return "employeeForm";
    }

    // POST /employee/register -- save employee, show single-record summary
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

    // GET /employee/summary -- protected page showing all employees (requires login)
    @GetMapping("/summary")
    public String showSummary(Model model) {
        model.addAttribute("employees", employeeService.getAllEmployees());
        return "employeeSummaryList";
    }

    // ===================== REST API (Postman) =====================

    // POST /employee/api/employees
    @PostMapping("/api/employees")
    @ResponseBody
    public ResponseEntity<?> createEmployee(
            @Valid @RequestBody Employee employee,
            BindingResult result) {

        if (result.hasErrors()) {
            return buildError(result);
        }
        Employee saved = employeeService.registerEmployee(
                employee.getName(),
                employee.getEmail(),
                employee.getContactNumber(),
                employee.getPosition()
        );
        return ResponseEntity.ok(saved);
    }

    // GET /employee/api/employees
    @GetMapping("/api/employees")
    @ResponseBody
    public List<Employee> getAll() {
        return employeeService.getAllEmployees();
    }

    // GET /employee/api/employees/{id}
    @GetMapping("/api/employees/{id}")
    @ResponseBody
    public ResponseEntity<?> getById(@PathVariable Long id) {
        Employee e = employeeService.getEmployeeById(id);
        if (e == null) return ResponseEntity.status(404).body("Not found");
        return ResponseEntity.ok(e);
    }

    // PUT /employee/api/employees/{id}
    @PutMapping("/api/employees/{id}")
    @ResponseBody
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @RequestBody Employee employee) {
        Employee updated = employeeService.updateEmployee(id, employee);
        if (updated == null) return ResponseEntity.status(404).body("Not found");
        return ResponseEntity.ok(updated);
    }

    // DELETE /employee/api/employees/{id}
    @DeleteMapping("/api/employees/{id}")
    @ResponseBody
    public ResponseEntity<?> delete(@PathVariable Long id) {
        boolean deleted = employeeService.deleteEmployee(id);
        if (!deleted) return ResponseEntity.status(404).body("Not found");
        return ResponseEntity.ok("Deleted");
    }

    // ===================== HELPER =====================

    private ResponseEntity<?> buildError(BindingResult result) {
        Map<String, String> errors = new HashMap<>();
        for (FieldError e : result.getFieldErrors()) {
            errors.put(e.getField(), e.getDefaultMessage());
        }
        return ResponseEntity.badRequest().body(errors);
    }
}
