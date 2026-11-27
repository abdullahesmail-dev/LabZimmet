
package com.labzimmet.config;

import com.labzimmet.entity.AppUser;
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
).hasRole("STUDENT")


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
    .defaultSuccessUrl("/ekipmanlar")
    .failureUrl("/ekipmanlar?loginError")
    .permitAll()
)
.logout(logout -> logout
    .logoutSuccessUrl("/ekipmanlar?logout")
    .permitAll()
);

        return http.build();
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
