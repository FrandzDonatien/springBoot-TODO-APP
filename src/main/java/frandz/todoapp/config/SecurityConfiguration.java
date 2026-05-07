package frandz.todoapp.config;


import frandz.todoapp.constant.SecurityConstant;
import frandz.todoapp.domain.JwtAccessDeniedHandler;
import frandz.todoapp.entry.JwtAuthorizationEntryPoint;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfiguration {

    private final JwtAccessDeniedHandler jwtAccessDeniedHandler;
    private final JwtAuthorizationEntryPoint jwtAuthorizationEntryPoint;
    private final AuthenticationProvider authenticationProvider;
    private final JwtAuthenticateFilter jwtAuthenticateFilter;
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(
                        AbstractHttpConfigurer::disable
                )
                .authorizeHttpRequests(
                        authorize -> authorize
                                .requestMatchers(SecurityConstant.PUBLIC_URLS)
                                .permitAll()
                                .requestMatchers(SecurityConstant.APP_BASE_URL).hasRole("USER")
                                .requestMatchers(SecurityConstant.USER_URLS).hasAnyRole("USER","ADMIN")
                                .anyRequest()
                                .authenticated()
                )
                .exceptionHandling(
                        exception -> exception.accessDeniedHandler(jwtAccessDeniedHandler)
                                .authenticationEntryPoint(jwtAuthorizationEntryPoint)
                )
                .sessionManagement(
                        session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authenticationProvider(authenticationProvider)
                .addFilterBefore(jwtAuthenticateFilter, UsernamePasswordAuthenticationFilter.class);
                return http.build();
    }
}
