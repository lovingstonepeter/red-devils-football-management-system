package com.example.thymeleaftutorial4.config;

import com.example.thymeleaftutorial4.security.CustomUserDetailsService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import java.time.Duration;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtService jwtService;
    private final JwtFilter jwtFilter;

    public SecurityConfig(
            JwtService jwtService,
            JwtFilter jwtFilter
    ) {
        this.jwtService = jwtService;
        this.jwtFilter = jwtFilter;
    }

    // Password hashing
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Authentication manager
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration
    ) throws Exception {
        return configuration.getAuthenticationManager();
    }

    // JWT cookie creation after successful login
    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {

        return (request, response, authentication) -> {

            String username = authentication.getName();

            String token = jwtService.generateToken(username);

            ResponseCookie jwtCookie = ResponseCookie
                    .from("jwt", token)
                    .httpOnly(true)
                    .secure(request.isSecure())
                    .path("/")
                    .maxAge(Duration.ofHours(24))
                    .sameSite("Lax")
                    .build();

            response.addHeader(
                    HttpHeaders.SET_COOKIE,
                    jwtCookie.toString()
            );

            response.sendRedirect("/dashboard");
        };
    }

    // Main security configuration
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthenticationSuccessHandler authenticationSuccessHandler
    ) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth

                        // Public pages and resources
                        .requestMatchers(
                                "/",
                                "/home",
                                "/login",
                                "/register",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/uploads/players/**",
                                "/uploads/coaches/**",
                                "/uploads/teamdoctors/**",
                                "/uploads/secretaries/**",
                                "/uploads/treasurers/**",
                                "/uploads/teammanagers/**",
                                "/public/**",
                                "/favicon.ico"
                        ).permitAll()

                        .requestMatchers("/auth/change-password").authenticated()
                        .requestMatchers("/uploads/**").authenticated()

                        // ADMIN-only management pages
                        .requestMatchers(
                                "/users/manage",
                                "/users/manage/**",
                                "/users/delete/**",
                                "/users/reset-password",

                                "/players/manage",
                                "/players/manage/**",
                                "/players/playersManage",
                                "/players/playersManage/**",
                                "/players/add",
                                "/players/update/**",
                                "/players/delete/**",

                                "/coaches/coachesManage",
                                "/coaches/coachesManage/**",
                                "/coaches/add",
                                "/coaches/update/**",
                                "/coaches/delete/**",

                                "/teamDoctors/teamDoctorManage",
                                "/teamDoctors/teamDoctorManage/**",
                                "/teamDoctors/add",
                                "/teamDoctors/update/**",
                                "/teamDoctors/delete/**",

                                "/treasurers/manage",
                                "/treasurers/manage/**",
                                "/treasurers/add",
                                "/treasurers/delete/**",

                                "/secretaries/manage",
                                "/secretaries/manage/**",
                                "/secretaries/add",
                                "/secretaries/delete/**",

                                "/teamManagers/manage",
                                "/teamManagers/manage/**",
                                "/teamManagers/add",
                                "/teamManagers/delete/**",

                                "/chat/admin/**"
                        ).hasRole("ADMIN")

                        // Financial management permissions
                        .requestMatchers(
                                "/contributions",
                                "/contributions/**"
                        ).hasAnyRole(
                                "ADMIN",
                                "TREASURER",
                                "SECRETARY"
                        )

                        // Authenticated users
                        .requestMatchers(
                                "/dashboard",

                                "/players",
                                "/players/**",

                                "/coaches",
                                "/coaches/**",

                                "/teamDoctors",
                                "/teamDoctors/**",

                                "/treasurers",
                                "/treasurers/**",

                                "/secretaries",
                                "/secretaries/**",

                                "/teamManagers",
                                "/teamManagers/**",

                                "/chat",
                                "/chat/**"
                        ).authenticated()

                        // Everything else requires authentication
                        .anyRequest().authenticated()
                )

                // Keep IF_REQUIRED for Thymeleaf form login.
                // Do not change this to STATELESS in your current setup.
                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.IF_REQUIRED
                        )
                )

                // JWT filter
                .addFilterBefore(
                        jwtFilter,
                        UsernamePasswordAuthenticationFilter.class
                )

                // Form-based login
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .successHandler(authenticationSuccessHandler)
                        .failureUrl("/login?error=true")
                        .permitAll()
                )

                // Logout
                .logout(logout -> logout

                        .logoutUrl("/logout")

                        .addLogoutHandler(
                                (request, response, authentication) -> {

                                    ResponseCookie expiredJwtCookie =
                                            ResponseCookie
                                                    .from("jwt", "")
                                                    .httpOnly(true)
                                                    .secure(request.isSecure())
                                                    .path("/")
                                                    .maxAge(Duration.ZERO)
                                                    .sameSite("Lax")
                                                    .build();

                                    response.addHeader(
                                            HttpHeaders.SET_COOKIE,
                                            expiredJwtCookie.toString()
                                    );
                                }
                        )

                        .invalidateHttpSession(true)
                        .clearAuthentication(true)

                        // Spring Security deletes the session cookie.
                        // The custom handler above deletes the JWT cookie.
                        .deleteCookies("JSESSIONID")

                        .logoutSuccessUrl("/login?logout=true")
                        .permitAll()
                );

        return http.build();
    }
}