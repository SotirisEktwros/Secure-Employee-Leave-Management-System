package cy.ac.ucy.cs.epl425.LMS.repository;

import cy.ac.ucy.cs.epl425.LMS.model.Employee;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface EmployeeRepository extends CrudRepository<Employee, Integer> {

    @Query("SELECT * FROM employees WHERE LOWER(department) LIKE LOWER(CONCAT('%', :department, '%'))")
    List<Employee> findByDepartmentLike(String department);

    List<Employee> findAll();
}
