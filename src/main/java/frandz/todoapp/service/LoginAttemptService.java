package frandz.todoapp.service;

import frandz.todoapp.exception.AccountBlockedException;
import frandz.todoapp.model.LoginAttempt;
import frandz.todoapp.repository.LoginAttemptRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LoginAttemptService {

    private static final int MAX_ATTEMPTS = 5;
    private static final int BLOCK_DURATION_MINUTES = 2;

    private final LoginAttemptRepository loginAttemptRepository;

    // Appelé après un échec de login
    public void loginFailed(String email) {
        LoginAttempt attempt = loginAttemptRepository.findByEmail(email)
                .orElseGet(() -> {
                    LoginAttempt a = new LoginAttempt();
                    a.setEmail(email);
                    return a;
                });

        attempt.setAttempts(attempt.getAttempts() + 1);
        attempt.setLastAttemptAt(LocalDateTime.now());

        if (attempt.getAttempts() >= MAX_ATTEMPTS) {
            attempt.setBlocked(true);
            attempt.setBlockedAt(LocalDateTime.now());
        }

        loginAttemptRepository.save(attempt);
    }

    // Appelé après un login réussi
    public void loginSucceeded(String email) {
        loginAttemptRepository.findByEmail(email)
                .ifPresent(attempt -> {
                    attempt.setAttempts(0);
                    attempt.setBlocked(false);
                    attempt.setBlockedAt(null);
                    loginAttemptRepository.save(attempt);
                });
    }

    // Vérifie si le compte est bloqué
    public void checkBlocked(String email) {
        loginAttemptRepository.findByEmail(email).ifPresent(attempt -> {
            if (attempt.isBlocked()) {
                throw new AccountBlockedException(
                        "Compte bloqué après " + MAX_ATTEMPTS + " tentatives. " +
                                "Déblocage automatique dans " + BLOCK_DURATION_MINUTES + " minutes."
                );
            }
        });
    }

    // Déblocage manuel (admin)
    public void unblockManually(String email) {
        LoginAttempt attempt = loginAttemptRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Aucune tentative trouvée pour : " + email));
        attempt.setAttempts(0);
        attempt.setBlocked(false);
        attempt.setBlockedAt(null);
        loginAttemptRepository.save(attempt);
    }

    // Déblocage automatique (appelé par le scheduler)
    @Transactional
    public void unblockExpiredAccounts() {
        LocalDateTime cutoff = LocalDateTime.now().minusMinutes(BLOCK_DURATION_MINUTES);
        List<LoginAttempt> expired = loginAttemptRepository
                .findAllByBlockedTrueAndBlockedAtBefore(cutoff);

        expired.forEach(attempt -> {
            attempt.setAttempts(0);
            attempt.setBlocked(false);
            attempt.setBlockedAt(null);
        });

        loginAttemptRepository.saveAll(expired);
    }
}
