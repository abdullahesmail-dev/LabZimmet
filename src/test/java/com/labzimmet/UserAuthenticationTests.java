
package com.labzimmet;

import com.labzimmet.entity.AppUser;
import com.labzimmet.service.UserService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class UserAuthenticationTests {

    @Autowired
    private UserService userService;

    @Test
    void shouldAuthenticateWithCorrectCredentials() {

        // 1. Test öğrencisini oluştur
        userService.registerStudent(
            "Login Test Student",
            "login-test@example.com",
            "TestPassword123!"
        );

        // 2. Doğru bilgilerle giriş yap
        Optional<AppUser> result =
            userService.authenticate(
                "LOGIN-TEST@example.com",
                "TestPassword123!"
            );

        assertTrue(result.isPresent());

        AppUser student = result.orElseThrow();

        assertEquals(
            "login-test@example.com",
            student.getEmail()
        );

        assertEquals(
            AppUser.Role.STUDENT,
            student.getRole()
        );

        // 3. Yanlış şifreyi reddet
        Optional<AppUser> wrongPassword =
            userService.authenticate(
                "login-test@example.com",
                "WrongPassword123!"
            );

        assertTrue(wrongPassword.isEmpty());

        // 4. Olmayan kullanıcıyı reddet
        Optional<AppUser> unknownUser =
            userService.authenticate(
                "unknown-login-test@example.com",
                "TestPassword123!"
            );

        assertTrue(unknownUser.isEmpty());

        // 5. Boş giriş bilgilerini reddet
        assertTrue(
            userService.authenticate("", "").isEmpty()
        );
    }
}
