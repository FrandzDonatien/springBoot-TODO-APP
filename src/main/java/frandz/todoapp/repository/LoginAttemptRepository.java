package frandz.todoapp.repository;

import frandz.todoapp.model.LoginAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface LoginAttemptRepository extends JpaRepository<LoginAttempt, Long> {
    Optional<LoginAttempt> findByEmail(String email);
    List<LoginAttempt> findAllByBlockedTrueAndBlockedAtBefore(LocalDateTime time);
}
