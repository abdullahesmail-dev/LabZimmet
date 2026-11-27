
package com.labzimmet;

import com.labzimmet.service.PasswordService;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordServiceTests {

    private final PasswordService passwordService =
            new PasswordService();

    @Test
    void shouldHashAndVerifyPassword() {

        String password = "TestPassword123!";

        // Şifreyi özetle
        String hash = passwordService.hashPassword(password);

        // Gerçek şifre veritabanına kaydedilmemeli
        assertNotNull(hash);
        assertNotEquals(password, hash);

        // Doğru şifre kabul edilmeli
        assertTrue(
            passwordService.verifyPassword(password, hash)
        );

        // Yanlış şifre reddedilmeli
        assertFalse(
            passwordService.verifyPassword(
                "WrongPassword123!",
                hash
            )
        );
    }

    @Test
    void shouldGenerateDifferentHashes() {

        String password = "TestPassword123!";

        String hash1 = passwordService.hashPassword(password);
        String hash2 = passwordService.hashPassword(password);

        // BCrypt rastgele salt kullandığı için
        // aynı şifre farklı özetler oluşturmalı
        assertNotEquals(hash1, hash2);

        assertTrue(
            passwordService.verifyPassword(password, hash1)
        );

        assertTrue(
            passwordService.verifyPassword(password, hash2)
        );
    }

    @Test
    void shouldRejectEmptyPasswords() {

        assertThrows(
            IllegalArgumentException.class,
            () -> passwordService.hashPassword("")
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> passwordService.hashPassword(null)
        );

        assertFalse(
            passwordService.verifyPassword(null, "invalid-hash")
        );
    }
}
