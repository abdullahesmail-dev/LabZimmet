
package com.labzimmet.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class PasswordService {

    private final BCryptPasswordEncoder encoder =
            new BCryptPasswordEncoder(12);

    // Şifreyi güvenli şekilde özetle
    public String hashPassword(String rawPassword) {

        if (rawPassword == null || rawPassword.isBlank()) {
            throw new IllegalArgumentException(
                "Şifre boş olamaz."
            );
        }

        return encoder.encode(rawPassword);
    }

    // Girilen şifreyi kayıtlı özet ile karşılaştır
    public boolean verifyPassword(
            String rawPassword,
            String storedHash) {

        if (rawPassword == null || storedHash == null
                || rawPassword.isBlank()
                || storedHash.isBlank()) {
            return false;
        }

        return encoder.matches(rawPassword, storedHash);
    }
}
