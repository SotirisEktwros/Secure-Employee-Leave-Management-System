package cy.ac.ucy.cs.epl425.LMS.service;

import cy.ac.ucy.cs.epl425.LMS.model.Employee;
import cy.ac.ucy.cs.epl425.LMS.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    public List<Employee> getAllEmployees(String department) {
        if (department == null || department.isBlank()) {
            return employeeRepository.findAll();
        }
        return employeeRepository.findByDepartmentLike(department);
    }

    public Optional<Employee> getEmployeeById(int id) {
        return employeeRepository.findById(id);
    }

    public Employee createEmployee(Employee employee) {

        employee.setId(null);
        return employeeRepository.save(employee);
    }

    public Optional<Employee> updateEmployee(int id, Employee updated) {
        return employeeRepository.findById(id)
                .map(existing -> {
                    existing.setFirstname(updated.getFirstname());
                    existing.setLastname(updated.getLastname());
                    existing.setDepartment(updated.getDepartment());
                    existing.setDateOfBirth(updated.getDateOfBirth());
                    return employeeRepository.save(existing);
                });
    }

    public void deleteAllEmployees() {
        employeeRepository.deleteAll();
    }

    public void deleteEmployeeById(int id) {
        employeeRepository.deleteById(id);
    }
}
