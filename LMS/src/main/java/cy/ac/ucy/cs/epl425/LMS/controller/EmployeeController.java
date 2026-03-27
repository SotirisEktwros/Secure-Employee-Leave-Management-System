package cy.ac.ucy.cs.epl425.LMS.controller;

import cy.ac.ucy.cs.epl425.LMS.model.Employee;
import cy.ac.ucy.cs.epl425.LMS.service.EmployeeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    
    @GetMapping
    public ResponseEntity<List<Employee>> getAllEmployees(
            @RequestParam(required = false) String department) {

        List<Employee> employees = employeeService.getAllEmployees(department);

        if (employees.isEmpty()) {
            return ResponseEntity.noContent().build();   // 204 NO CONTENT
        }

        return ResponseEntity.ok(employees);             // 200 OK
    }

    // GET /api/employees/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Employee> getEmployeeById(@PathVariable int id) {
        return employeeService.getEmployeeById(id)
                .map(ResponseEntity::ok)                 // 200 OK
                .orElseGet(() -> ResponseEntity.notFound().build()); // 404 NOT FOUND
    }

    // POST /api/employees
    @PreAuthorize("hasRole('MANAGER')")
    @PostMapping
    public ResponseEntity<Employee> createEmployee(@RequestBody Employee employee) {
        try {
            Employee created = employeeService.createEmployee(employee);
            return ResponseEntity.status(HttpStatus.CREATED).body(created); // 201 CREATED
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500
        }
    }

    // PUT /api/employees/{id}
    @PreAuthorize("hasRole('MANAGER')")
    @PutMapping("/{id}")
    public ResponseEntity<Employee> updateEmployee(
            @PathVariable int id,
            @RequestBody Employee employee) {

        try {
            return employeeService.updateEmployee(id, employee)
                    .map(ResponseEntity::ok)             // 200 OK
                    .orElseGet(() -> ResponseEntity.notFound().build()); // 404 NOT FOUND
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500
        }
    }

    // DELETE /api/employees
    @PreAuthorize("hasRole('MANAGER')")
    @DeleteMapping
    public ResponseEntity<Void> deleteAllEmployees() {
        try {
            employeeService.deleteAllEmployees();
            return ResponseEntity.noContent().build();   // 204 NO CONTENT
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500
        }
    }

    // DELETE /api/employees/{id}
    @PreAuthorize("hasRole('MANAGER')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployeeById(@PathVariable int id) {
        try {
            employeeService.deleteEmployeeById(id);
            return ResponseEntity.noContent().build();   // 204 NO CONTENT
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build(); // 500
        }
    }
}
