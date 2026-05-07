package frandz.todoapp.controller.authController;

import frandz.todoapp.exception.EmailExistException;
import frandz.todoapp.exception.ExpiredTokenException;
import frandz.todoapp.exception.InvalidTokenException;
import frandz.todoapp.exception.TokenRefreshException;
import frandz.todoapp.requests.CodeVerificationRequest;
import frandz.todoapp.requests.LoginRequest;
import frandz.todoapp.requests.SignupRequest;
import frandz.todoapp.requests.TokenRefreshRequest;
import frandz.todoapp.responses.AuthenticationResponse;
import frandz.todoapp.service.AuthService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@AllArgsConstructor
@RestController
@RequestMapping(value ="/api/v1/auth/")
public class AuthenticationController {

    private final AuthService authService;

    //register
    @PostMapping("register")
    public ResponseEntity<?> register(@Valid @RequestBody SignupRequest request) throws EmailExistException {
        return ResponseEntity.ok(this.authService.register(request));
    }

    //verification email
    @GetMapping("/verification-token")
    public ResponseEntity<AuthenticationResponse> verificationToken(@Valid @RequestBody CodeVerificationRequest token) throws InvalidTokenException, ExpiredTokenException
    {
        return ResponseEntity.ok(this.authService.validationToken(token.getValeur()));
    }

    //login
    @PostMapping("login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest){
        return ResponseEntity.ok(this.authService.login(loginRequest));
    }

    @PostMapping("/refreshtoken")
    public ResponseEntity<?> refreshtoken(@Valid @RequestBody TokenRefreshRequest request) throws TokenRefreshException, ExpiredTokenException {
        return ResponseEntity.ok(this.authService.refreshtoken(request));
    }

    @PostMapping("/signout")
    public ResponseEntity<?> logoutUser() {
        return ResponseEntity.ok(this.authService.logoutUser());
    }

    @PostMapping("/me")
    public ResponseEntity<?> me(){
        return ResponseEntity.ok(this.authService.me());
    }
}
