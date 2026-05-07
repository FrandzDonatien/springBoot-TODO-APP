package frandz.todoapp.component;

import frandz.todoapp.service.LoginAttemptService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LoginAttemptScheduler {
    private final LoginAttemptService loginAttemptService;

    // Tourne toutes les 5 minutes
    @Scheduled(fixedRate = 5 * 60 * 1000)
    public void unblockExpiredAccounts() {
        loginAttemptService.unblockExpiredAccounts();
    }
}
