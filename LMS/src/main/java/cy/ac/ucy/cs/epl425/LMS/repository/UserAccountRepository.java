package cy.ac.ucy.cs.epl425.LMS.repository;

import cy.ac.ucy.cs.epl425.LMS.model.UserAccount;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.Optional;

public interface UserAccountRepository extends CrudRepository<UserAccount, Integer> {

    List<UserAccount> findAll();

    Optional<UserAccount> findByUsername(String username);
}
