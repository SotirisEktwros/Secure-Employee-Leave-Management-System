package cy.ac.ucy.cs.epl425.LMS.service;

import cy.ac.ucy.cs.epl425.LMS.model.UserAccount;
import cy.ac.ucy.cs.epl425.LMS.repository.UserAccountRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserAccountService {

    private final UserAccountRepository userAccountRepository;

    public UserAccountService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    public List<UserAccount> getAllUsers() {
        return userAccountRepository.findAll();
    }

    public Optional<UserAccount> getUserById(Integer id) {
        return userAccountRepository.findById(id);
    }

    public Optional<UserAccount> getUserByUsername(String username) {
        return userAccountRepository.findByUsername(username);
    }

    public UserAccount createUser(UserAccount user) {
        return userAccountRepository.save(user);
    }

    public Optional<UserAccount> updateUser(Integer id, UserAccount updated) {
        return userAccountRepository.findById(id).map(existing -> {
            existing.setUsername(updated.getUsername());
            existing.setPassword(updated.getPassword());
            existing.setRoles(updated.getRoles());
            return userAccountRepository.save(existing);
        });
    }

    public void deleteUser(Integer id) {
        userAccountRepository.deleteById(id);
    }

    public void deleteAllUsers() {
        userAccountRepository.deleteAll();
    }
}
