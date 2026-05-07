package frandz.todoapp.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name= "login_attempt")
@Getter @Setter @NoArgsConstructor
public class LoginAttempt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private int attempts = 0;

    @Column(nullable = false)
    private boolean blocked = false;

    @Column
    private LocalDateTime blockedAt;

    @Column
    private LocalDateTime lastAttemptAt;
}
