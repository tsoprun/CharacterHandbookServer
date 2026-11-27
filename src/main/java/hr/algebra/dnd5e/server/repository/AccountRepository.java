package hr.algebra.dnd5e.server.repository;

import hr.algebra.dnd5e.server.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Integer> {
    Optional<Account>findByEmail(String email);
    boolean existsByEmail(String email);
}
