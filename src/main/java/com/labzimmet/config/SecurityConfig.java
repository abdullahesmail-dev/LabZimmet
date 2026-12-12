
package com.labzimmet.config;

import com.labzimmet.entity.AppUser;
import com.labzimmet.controller.ReservationRequestController;
import com.labzimmet.repository.AppUserRepository;

import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;

import java.util.Locale;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .authorizeHttpRequests(auth -> auth

                .dispatcherTypeMatchers(
                    DispatcherType.FORWARD,
                    DispatcherType.ERROR
                ).permitAll()

                // Genel sayfalar
               
.requestMatchers(
    HttpMethod.GET,
    "/",
    "/ekipmanlar",
    "/css/**",
    "/js/**",
    "/images/**",

"/uploads/equipment/**",

    "/favicon.ico"
).permitAll()

// Rezervasyonlarım yalnızca giriş yapan kullanıcıya açık
.requestMatchers(
    HttpMethod.GET,
    "/rezervasyonlar"
).authenticated()


                // Sadece yöneticiler
                .requestMatchers(
                    "/yonetim",
                    "/yonetim/**"
                ).hasRole("ADMIN")

.requestMatchers(HttpMethod.POST, "/register").permitAll()


.requestMatchers(
    HttpMethod.POST,
    "/rezervasyonlar"
).permitAll()


.requestMatchers(
    HttpMethod.POST,
    "/rezervasyonlar/*/duzenle",
    "/rezervasyonlar/*/iptal"
).hasRole("STUDENT")


                // Diğer adresler kapalı
                .anyRequest().denyAll()
            )

            // Giriş sayfası ve giriş işlemi

.formLogin(form -> form
    .loginPage("/ekipmanlar")
    .loginProcessingUrl("/login")
    .successHandler(reservationResumeSuccessHandler())
    .failureHandler(reservationLoginFailureHandler())
    .permitAll()
)
.logout(logout -> logout
    .logoutSuccessUrl("/ekipmanlar?logout")
    .permitAll()
);

        return http.build();
    }

    private AuthenticationSuccessHandler reservationResumeSuccessHandler() {
        SavedRequestAwareAuthenticationSuccessHandler savedRequestHandler =
            new SavedRequestAwareAuthenticationSuccessHandler();
        savedRequestHandler.setDefaultTargetUrl("/ekipmanlar");

        return (request, response, authentication) -> {
            var session = request.getSession(false);
            Object target = session == null
                ? null
                : session.getAttribute(
                    ReservationRequestController
                        .LOGIN_REDIRECT_SESSION_ATTRIBUTE
                );

            String redirectUrl = target instanceof String savedUrl
                ? savedUrl
                : request.getParameter("reservationRedirect");

            if (isReservationResumeUrl(redirectUrl)) {
                if (session != null) {
                    session.removeAttribute(
                    ReservationRequestController
                        .LOGIN_REDIRECT_SESSION_ATTRIBUTE
                    );
                }
                response.sendRedirect(
                    request.getContextPath() + redirectUrl
                );
                return;
            }

            savedRequestHandler.onAuthenticationSuccess(
                request,
                response,
                authentication
            );
        };
    }

    private boolean isReservationResumeUrl(String target) {
        return target != null
            && target.matches(
                "/ekipmanlar\\?resumeReservation(?:&equipmentId=[1-9]\\d*)?"
                    + "(?:&startDate=\\d{4}-\\d{2}-\\d{2})?"
                    + "(?:&endDate=\\d{4}-\\d{2}-\\d{2})?"
            );
    }

    private AuthenticationFailureHandler reservationLoginFailureHandler() {
        return (request, response, exception) -> {
            var session = request.getSession(false);
            Object target = session == null
                ? null
                : session.getAttribute(
                    ReservationRequestController
                        .LOGIN_REDIRECT_SESSION_ATTRIBUTE
                );

            if (target instanceof String redirectUrl
                    && isReservationResumeUrl(redirectUrl)) {
                response.sendRedirect(
                    request.getContextPath()
                        + redirectUrl
                        + "&loginError"
                );
                return;
            }

            response.sendRedirect(
                request.getContextPath() + "/ekipmanlar?loginError"
            );
        };
    }
    // Kullanıcıları H2 veritabanından yükle
    @Bean
    public UserDetailsService userDetailsService(
            AppUserRepository userRepository) {

        return username -> {

            if (username == null || username.isBlank()) {
                throw new UsernameNotFoundException(
                    "Geçersiz kullanıcı bilgileri."
                );
            }

            String email = username.trim()
                    .toLowerCase(Locale.ROOT);

            AppUser appUser = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                    new UsernameNotFoundException(
                        "Geçersiz kullanıcı bilgileri."
                    )
                );

            return User.withUsername(appUser.getEmail())
                .password(appUser.getPasswordHash())
                .roles(appUser.getRole().name())
                .build();
        };
    }

    // BCrypt şifre doğrulaması
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
