package cy.ac.ucy.cs.epl425.LMS.controller;

import cy.ac.ucy.cs.epl425.LMS.model.Leave;
import cy.ac.ucy.cs.epl425.LMS.repository.EmployeeRepository;
import cy.ac.ucy.cs.epl425.LMS.repository.LeaveRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/leaves")
public class LeaveController {

    private final LeaveRepository leaveRepository;
    private final EmployeeRepository employeeRepository;

    public LeaveController(LeaveRepository leaveRepository,
                           EmployeeRepository employeeRepository) {
        this.leaveRepository = leaveRepository;
        this.employeeRepository = employeeRepository;
    }

    // GET /api/leaves
    @GetMapping
    public ResponseEntity<List<Leave>> getLeaves(
            @RequestParam(value = "startDate", required = false) String startDateStr,
            @RequestParam(value = "endDate", required = false) String endDateStr,
            @RequestParam(value = "approved", required = false) Boolean approved) {

        LocalDate startDate = (startDateStr != null && !startDateStr.isBlank())
                ? LocalDate.parse(startDateStr)
                : null;
        LocalDate endDate = (endDateStr != null && !endDateStr.isBlank())
                ? LocalDate.parse(endDateStr)
                : null;

        List<Leave> leaves;

        // 1. Base selection by dates
        if (startDate != null && endDate != null) {
            leaves = leaveRepository
                    .findByStartDateGreaterThanEqualAndEndDateLessThanEqual(startDate, endDate);
        } else if (startDate != null) {
            leaves = leaveRepository.findByStartDateGreaterThanEqual(startDate);
        } else if (endDate != null) {
            leaves = leaveRepository.findByEndDateLessThanEqual(endDate);
        } else {
            leaves = leaveRepository.findAll();
        }

        // 2. Optional filter by approved=true/false
        if (approved != null) {
            leaves = leaves.stream()
                    .filter(l -> approved.equals(l.getApproved()))
                    .toList();
        }

        // 3. HTTP codes as in homework:
        //    - 200 OK if there are leaves
        //    - 204 NO CONTENT if none
        if (leaves.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.ok(leaves);
    }

    // GET /api/leaves/employees/{employeeId}
    @GetMapping("/employees/{employeeId}")
    public ResponseEntity<List<Leave>> getLeavesByEmployee(@PathVariable Integer employeeId) { 
        if (!employeeRepository.existsById(employeeId)) {
            return ResponseEntity.notFound().build();
        }
        List<Leave> leaves = leaveRepository.findByEmployeeId(employeeId);
        return ResponseEntity.ok(leaves);
    }

    // POST /api/leaves/employees/{employeeId}
    @PreAuthorize("hasAnyRole('EMPLOYEE','MANAGER')")
    @PostMapping("/employees/{employeeId}")
    public ResponseEntity<Leave> createLeaveForEmployee(
            @PathVariable Integer employeeId,                  
            @RequestBody Leave leave) {

        if (!employeeRepository.existsById(employeeId)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        leave.setId(null);
        leave.setEmployeeId(employeeId);

        Leave saved = leaveRepository.save(leave);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
    @PreAuthorize("hasAnyRole('EMPLOYEE','MANAGER')")
    @PutMapping("/{id}")
    public ResponseEntity<Leave> updateLeave(@PathVariable Long id,
                                            @RequestBody Leave updatedLeave) {

        return leaveRepository.findById(id)
                .map(existingLeave -> {

                    if (updatedLeave.getDescription() != null) {
                        existingLeave.setDescription(updatedLeave.getDescription());
                    }

                    if (updatedLeave.getStartDate() != null) {
                        existingLeave.setStartDate(updatedLeave.getStartDate());
                    }

                    if (updatedLeave.getEndDate() != null) {
                        existingLeave.setEndDate(updatedLeave.getEndDate());
                    }

                    if (updatedLeave.getApproved() != null) {
                        existingLeave.setApproved(updatedLeave.getApproved());
                    }

                  
                    Leave saved = leaveRepository.save(existingLeave);
                    return ResponseEntity.ok(saved);
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // DELETE /api/leaves
   @PreAuthorize("hasRole('MANAGER')")
    @DeleteMapping
    public ResponseEntity<Void> deleteAllLeaves() {
        leaveRepository.deleteAll();
        return ResponseEntity.noContent().build();
    }

    // DELETE /api/leaves/{id}
    @PreAuthorize("hasRole('MANAGER')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLeave(@PathVariable Long id) {
        if (!leaveRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        leaveRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }


    @GetMapping("/{id}")
    public ResponseEntity<Leave> getLeaveById(@PathVariable Long id) {
        return leaveRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

}
