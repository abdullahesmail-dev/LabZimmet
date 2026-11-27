
package com.labzimmet;

import com.labzimmet.entity.AppUser;
import com.labzimmet.repository.AppUserRepository;
import com.labzimmet.service.PasswordService;
import com.labzimmet.service.UserService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class UserServiceTests {

    @Autowired
    private UserService userService;

    @Autowired
    private AppUserRepository userRepository;

    @Autowired
    private PasswordService passwordService;

    @Test
    void shouldRegisterStudentWithHashedPassword() {

        // 1. Test öğrencisini kaydet
        String password = "TestPassword123!";

        AppUser student = userService.registerStudent(
            "Test Öğrencisi",
            "  STUDENT-REG@example.com  ",
            password
        );

        // 2. Kullanıcı ID kontrolü
        assertNotNull(student.getId());

        // 3. Veritabanından tekrar getir
        AppUser saved = userRepository
            .findById(student.getId())
            .orElseThrow();

        // 4. Öğrenci bilgilerini kontrol et
        assertEquals(
            "Test Öğrencisi",
            saved.getFullName()
        );

        assertEquals(
            "student-reg@example.com",
            saved.getEmail()
        );

        assertEquals(
            AppUser.Role.STUDENT,
            saved.getRole()
        );

        // 5. Şifre düz metin olarak saklanmamalı
        assertNotEquals(
            password,
            saved.getPasswordHash()
        );

        // 6. BCrypt doğrulaması
        assertTrue(
            passwordService.verifyPassword(
                password,
                saved.getPasswordHash()
            )
        );

        // 7. Yanlış şifre reddedilmeli
        assertFalse(
            passwordService.verifyPassword(
                "WrongPassword123!",
                saved.getPasswordHash()
            )
        );
    }

    @Test
    void shouldRejectDuplicateEmail() {

        // 1. İlk öğrenciyi kaydet
        userService.registerStudent(
            "Student One",
            "duplicate@example.com",
            "Password123!"
        );

        // 2. Aynı e-posta ile ikinci kayıt engellenmeli
        assertThrows(
            IllegalArgumentException.class,
            () -> userService.registerStudent(
                "Student Two",
                "DUPLICATE@example.com",
                "AnotherPassword123!"
            )
        );
    }
}
