package com.enterprise.analytics;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/employees")
@CrossOrigin
public class EmployeeController {
    private final List<Employee> employees = new CopyOnWriteArrayList<>();
    private final AtomicLong ids = new AtomicLong(3);

    public EmployeeController() {
        employees.add(new Employee(1L, "Asha Kumar", "DevOps Engineer", "Platform"));
        employees.add(new Employee(2L, "Rahul Sharma", "QA Engineer", "Quality"));
        employees.add(new Employee(3L, "Priya Nair", "Cloud Engineer", "Infrastructure"));
    }

    @GetMapping
    public List<Employee> all() { return employees; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Employee add(@RequestBody Employee employee) {
        if (employee.getName() == null || employee.getName().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Employee name is required");
        }
        Employee saved = new Employee(ids.incrementAndGet(), employee.getName(),
            employee.getRole() == null ? "Not specified" : employee.getRole(),
            employee.getDepartment() == null ? "General" : employee.getDepartment());
        employees.add(saved);
        return saved;
    }
}
