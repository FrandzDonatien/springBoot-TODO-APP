package frandz.todoapp.config;

import frandz.todoapp.constant.SecurityConstant;
import frandz.todoapp.model.Jwt;
import frandz.todoapp.model.JwtProperties;
import frandz.todoapp.model.RefreshToken;
import frandz.todoapp.model.User;
import frandz.todoapp.repository.JwtRepository;
import frandz.todoapp.repository.RefreshTokenRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
@AllArgsConstructor
public class JwtService {

    private final JwtRepository jwtRepo;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtProperties jwtProperties;
    //private static final String SECRET_KEY = "404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970";


    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    public String generateToken(UserDetails userDetails) {
        return generateToken(new HashMap<>(), userDetails);
    }

    public String generateToken(
            Map<String, Object> extraClaims,
            UserDetails userDetails
    ) {
        return Jwts
                .builder()
                .setIssuer(SecurityConstant.GET_ARRAYS_LLC)
                .setAudience(SecurityConstant.GET_ARRAYS_ADMINISTRATION)
                .setClaims(extraClaims)
                .setSubject(userDetails.getUsername())
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + jwtProperties.getExpirationMs())) // 2min
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    public boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    private Claims extractAllClaims(String token) {
        return Jwts
                .parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtProperties.getSecret());
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public Jwt tokenByValue(String value){
        return this.jwtRepo.findByValeur(value).orElseThrow( () -> new RuntimeException("utilisateur introuvable"));
    }

    public RefreshToken findByToken(String value){
        return this.refreshTokenRepository.findByToken(value).orElseThrow(
                () -> new RuntimeException("utilisateur introuvable")
        );
    }

    public void deconnexion(User user){
        Jwt jwt = this.jwtRepo.findUserValidToken(user.getEmail(), false, false).orElseThrow(() -> new RuntimeException(" invalid Token"));
        jwt.setDesactive(true);
        jwt.setExpire(true);
        this.jwtRepo.save(jwt);
    }

    public String generateTokenFromUsernameOld(String username) {
        return Jwts.builder().setSubject(username).setIssuedAt(new Date())
                .setExpiration(new Date((new Date()).getTime() + jwtProperties.getExpirationMs())).signWith(SignatureAlgorithm.HS256, jwtProperties.getSecret())
                .compact();
    }

    public String generateTokenFromUsername(String username) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + jwtProperties.getExpirationMs())) // 86400000 => 24h, 120000=> 2 min
                .signWith(getSignInKey(), SignatureAlgorithm.HS256) // ← même clé
                .compact();
    }

    public String getUserNameFromJwtToken(String token) {
        return extractUsername(token); // ← réutilise extractAllClaims() existant
    }

    @Transactional
    public void sauvegarderToken(User user, String valeurToken) {
        // Désactiver l'ancien token
        jwtRepo.findUserValidToken(user.getEmail(), false, false)
                .ifPresent(ancienToken -> {
                    ancienToken.setExpire(true);
                    ancienToken.setDesactive(true);
                    jwtRepo.save(ancienToken);
                });

        // Insérer le nouveau
        Jwt jwt = new Jwt();
        jwt.setValeur(valeurToken);
        jwt.setDesactive(false);
        jwt.setExpire(false);
        jwt.setUser(user);
        jwtRepo.save(jwt);
    }


}
