package frandz.todoapp.service;

import frandz.todoapp.config.JwtService;
import frandz.todoapp.dto.CurrentUserResponse;
import frandz.todoapp.dto.UserResponse;
import frandz.todoapp.exception.*;
import frandz.todoapp.model.RefreshToken;
import frandz.todoapp.model.RoleType;
import frandz.todoapp.model.User;
import frandz.todoapp.model.VerificationToken;
import frandz.todoapp.repository.UserRepository;
import frandz.todoapp.repository.VerificationTokenRepository;
import frandz.todoapp.requests.LoginRequest;
import frandz.todoapp.requests.SignupRequest;
import frandz.todoapp.requests.TokenRefreshRequest;
import frandz.todoapp.responses.AuthenticationResponse;
import frandz.todoapp.responses.JwtResponse;
import frandz.todoapp.responses.MessageResponse;
import frandz.todoapp.responses.TokenRefreshResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Calendar;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
public class AuthService extends ExceptionHandling {

    @Autowired
    private final UserRepository userRepository;
    @Autowired
    private final PasswordEncoder passwordEncoder;
    @Autowired
    private final VerificationTokenRepository verificationTokenRepository;
    @Autowired
    private final JwtService jwtService;
    @Autowired
    private final AuthenticationManager authenticationManager;
    @Autowired
    private final RefreshTokenService refreshTokenService;

    private final LoginAttemptService loginAttemptService;

    //register
    public ResponseEntity<?> register(SignupRequest request) throws EmailExistException {
        if (userRepository.existsByUsername(request.getUsername())) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Username is already taken!"));
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Email is already in use!"));
        }
        var newUser = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(this.passwordEncoder.encode(request.getPassword()))
                .accountNonExpired(true)
                .enable(false)
                .accountNonLocked(true)
                .credentialsNonExpired(true)
                .role(RoleType.ROLE_USER)
                .build();
        this.userRepository.save(newUser);

        //generation de token pour la connexion
        var jwtToken = this.jwtService.generateToken(newUser);
        //generation random code
        String code = this.generateCode();
        //verification token
        VerificationToken verificationToken = new VerificationToken(code,newUser);
        this.verificationTokenRepository.save(verificationToken);
        //after save, send code to user
        return ResponseEntity.ok(new MessageResponse("User registered successfully!"));
    }

    private UserResponse toUserResponse(User user) {
        UserResponse dto = new UserResponse();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setAvatar(user.getAvatar());
        dto.setEnabled(user.isEnabled());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());
        // password → jamais mappé
        return dto;
    }

    //validation token
    public AuthenticationResponse validationToken(String code) throws InvalidTokenException, ExpiredTokenException {
        //get token
        VerificationToken token = this.verificationTokenRepository.findByToken(code);
        if(token ==null)
            throw new InvalidTokenException("invalid token");
        //get user via token
        User user = token.getUser();
        //verification de la validation du token
        Calendar calendar = Calendar.getInstance();
        if( (token.getExpirationTime().getTime() - calendar.getTime().getTime()) <= 0 ){
            this.verificationTokenRepository.delete(token);
            throw new ExpiredTokenException("token expired");
        }
        //set user
        user.setEnable(true);
        this.userRepository.save(user);


        return AuthenticationResponse.builder()
                .message("email verifier")
                .user(toUserResponse(user))
                .build();
    }

    public String generateCode() {
        Random random = new Random();
        Integer code = 100000 + random.nextInt(900000);
        return code.toString();
    }

    public ResponseEntity<?> login(LoginRequest loginRequest) {

        // Vérifier si le compte est bloqué avant toute tentative
        loginAttemptService.checkBlocked(loginRequest.getUsername());
        try {
            Authentication authentication = authenticationManager
                    .authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword()));
            SecurityContextHolder.getContext().setAuthentication(authentication);

            User userDetails = (User) authentication.getPrincipal();
            var token = jwtService.generateToken(userDetails);
            jwtService.sauvegarderToken(userDetails, token);
            RefreshToken refreshToken =refreshTokenService.createRefreshToken(userDetails.getId());

            List<String> roles = userDetails.getAuthorities().stream().map(item -> item.getAuthority())
                    .collect(Collectors.toList());
            // Succès → réinitialiser le compteur
            loginAttemptService.loginSucceeded(loginRequest.getUsername());
            return ResponseEntity.ok(new JwtResponse(token, refreshToken.getToken(), userDetails.getId(),
                    userDetails.getUsername(), userDetails.getEmail(), roles));
        } catch (BadCredentialsException e) {
            loginAttemptService.loginFailed(loginRequest.getUsername());
            throw e;
        }

    }

    public ResponseEntity<?> refreshtoken(TokenRefreshRequest request) {
        String requestRefreshToken = request.getRefreshToken();

        return refreshTokenService.findByToken(requestRefreshToken)
                .map(refreshTokenService::verifyExpiration)
                .map(RefreshToken::getUser)
                .map(user -> {
                    String token = jwtService.generateTokenFromUsername(user.getUsername());
                    this.jwtService.sauvegarderToken(user, token);
                    return ResponseEntity.ok(new TokenRefreshResponse(token, requestRefreshToken));
                })
                .orElseThrow(() -> new TokenRefreshException(
                        "Refresh token is not in database!"));
    }

    public ResponseEntity<?> logoutUser() {
        User userDetails = (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Long userId = userDetails.getId();
        refreshTokenService.deleteByUserId(userId);
        return ResponseEntity.ok(new MessageResponse("Log out successful!"));
    }

    public ResponseEntity<CurrentUserResponse> me() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof User user) {
            List<String> roles = user.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .toList();
            CurrentUserResponse response = new CurrentUserResponse(
                    user.getId(),
                    user.getEmail(),
                    user.getUsername(),
                    roles,
                    user.getAvatar(),
                    user.getCreatedAt(),
                    user.getUpdatedAt(),
                    user.getEnable()
            );
            return ResponseEntity.ok(response);
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
}
