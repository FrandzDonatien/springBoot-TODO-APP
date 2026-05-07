package frandz.todoapp.controller;

import frandz.todoapp.model.RoleType;
import frandz.todoapp.model.User;
import frandz.todoapp.repository.UserRepository;
import frandz.todoapp.requests.ChangeRoleRequest;
import frandz.todoapp.responses.MessageResponse;
import frandz.todoapp.service.LoginAttemptService;
import frandz.todoapp.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {
    private final LoginAttemptService loginAttemptService;
    private final UserService userService;
    private final UserRepository userRepository;

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @PostMapping("/unblock/{email}")
    public ResponseEntity<?> unblock(@PathVariable String email) {
        loginAttemptService.unblockManually(email);
        return ResponseEntity.ok(new MessageResponse("Compte " + email + " débloqué."));
    }


    @PutMapping("/users/role")
    public ResponseEntity<?> changeRole(
            @RequestBody ChangeRoleRequest request
    ) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Utilisateur introuvable : " + request.getEmail()));
        user.setRole(request.getRole());
        userRepository.save(user);

        return ResponseEntity.ok(new MessageResponse(
                "Rôle de " + request.getEmail() + " mis à jour : " + request.getRole().name()
        ));
    }
}

