package cy.ac.ucy.cs.epl425.LMS.repository;

import cy.ac.ucy.cs.epl425.LMS.model.Leave;
import org.springframework.data.repository.CrudRepository;

import java.time.LocalDate;
import java.util.List;

public interface LeaveRepository extends CrudRepository<Leave, Long> {

    List<Leave> findAll();

    List<Leave> findByEmployeeId(Integer employeeId);   

    List<Leave> findByStartDateGreaterThanEqual(LocalDate startDate);

    List<Leave> findByEndDateLessThanEqual(LocalDate endDate);

    List<Leave> findByApproved(Boolean approved);

    List<Leave> findByStartDateGreaterThanEqualAndEndDateLessThanEqual(
            LocalDate startDate,
            LocalDate endDate
    );
}
