
package com.labzimmet;

import com.labzimmet.service.UserService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class DatabaseAuthenticationTests {

    @Autowired
    private UserService userService;

    @Autowired
    private AuthenticationConfiguration authenticationConfiguration;

    @Test
    void shouldAuthenticateStudentFromDatabase() throws Exception {

        // 1. Test öğrencisi oluştur
        userService.registerStudent(
            "Security Test Student",
            "security-student@example.com",
            "SecurePassword123!"
        );

        // 2. Spring Security AuthenticationManager
        AuthenticationManager manager =
            authenticationConfiguration.getAuthenticationManager();

        // 3. Doğru bilgilerle giriş yap
        Authentication authentication = manager.authenticate(
            UsernamePasswordAuthenticationToken.unauthenticated(
                "security-student@example.com",
                "SecurePassword123!"
            )
        );

        // 4. Giriş başarılı olmalı
        assertTrue(authentication.isAuthenticated());

        assertEquals(
            "security-student@example.com",
            authentication.getName()
        );

        // 5. STUDENT rolü bulunmalı
        assertTrue(
            authentication.getAuthorities().stream()
                .anyMatch(authority ->
                    authority.getAuthority().equals("ROLE_STUDENT")
                )
        );

        // 6. ADMIN rolü bulunmamalı
        assertFalse(
            authentication.getAuthorities().stream()
                .anyMatch(authority ->
                    authority.getAuthority().equals("ROLE_ADMIN")
                )
        );

        // 7. Yanlış şifre kabul edilmemeli
        assertThrows(
            AuthenticationException.class,
            () -> manager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(
                    "security-student@example.com",
                    "WrongPassword123!"
                )
            )
        );
    }
}
