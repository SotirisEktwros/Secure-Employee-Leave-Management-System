package cy.ac.ucy.cs.epl425.LMS.controller;

import cy.ac.ucy.cs.epl425.LMS.model.UserAccount;
import cy.ac.ucy.cs.epl425.LMS.service.UserAccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
public class UserAccountController {

    private final UserAccountService service;

    public UserAccountController(UserAccountService service) {
        this.service = service;
    }

    // GET /api/users
    @GetMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<List<UserAccount>> getAllUsers() {
        List<UserAccount> users = service.getAllUsers();
        if (users.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        }
        return new ResponseEntity<>(users, HttpStatus.OK);
    }

    // GET /api/users/{id}
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<UserAccount> getUserById(@PathVariable Integer id) {
        Optional<UserAccount> user = service.getUserById(id);
        return user
                .map(u -> new ResponseEntity<>(u, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    // POST /api/users
    @PostMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<UserAccount> createUser(@RequestBody UserAccount user) {
        if (service.getUserByUsername(user.getUsername()).isPresent()) {
            // username already exists
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        UserAccount created = service.createUser(user);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    // PUT /api/users/{id}
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<UserAccount> updateUser(@PathVariable Integer id,
                                                  @RequestBody UserAccount user) {
        Optional<UserAccount> updated = service.updateUser(id, user);
        return updated
                .map(u -> new ResponseEntity<>(u, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    // DELETE /api/users
    @DeleteMapping
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Void> deleteAllUsers() {
        service.deleteAllUsers();
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // DELETE /api/users/{id}
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Void> deleteUser(@PathVariable Integer id) {
        if (service.getUserById(id).isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        service.deleteUser(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
