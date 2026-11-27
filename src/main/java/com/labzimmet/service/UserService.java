
package com.labzimmet.service;

import com.labzimmet.entity.AppUser;
import com.labzimmet.repository.AppUserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import java.util.Optional;

@Service
public class UserService {

    private final AppUserRepository userRepository;
    private final PasswordService passwordService;

    public UserService(
            AppUserRepository userRepository,
            PasswordService passwordService) {

        this.userRepository = userRepository;
        this.passwordService = passwordService;
    }

    @Transactional
    public AppUser registerStudent(
            String fullName,
            String email,
            String rawPassword) {

        // Ad soyad kontrolü
        if (fullName == null || fullName.isBlank()
                || fullName.trim().length() > 160) {
            throw new IllegalArgumentException(
                "Geçerli bir ad soyad giriniz."
            );
        }

        // E-posta kontrolü
        if (email == null) {
            throw new IllegalArgumentException(
                "E-posta zorunludur."
            );
        }

        String normalizedEmail =
                email.trim().toLowerCase(Locale.ROOT);

        if (normalizedEmail.length() > 254 ||
                !normalizedEmail.matches(
                    "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"
                )) {
            throw new IllegalArgumentException(
                "Geçerli bir e-posta giriniz."
            );
        }

        // Şifre uzunluğu kontrolü
        if (rawPassword == null ||
                rawPassword.length() < 8 ||
                rawPassword.getBytes(
                    StandardCharsets.UTF_8
                ).length > 72) {
            throw new IllegalArgumentException(
                "Şifre en az 8 karakter ve en fazla 72 bayt olmalıdır."
            );
        }

        // E-posta daha önce kayıtlı mı?
        if (userRepository.findByEmail(normalizedEmail)
                .isPresent()) {
            throw new IllegalArgumentException(
                "Bu e-posta zaten kayıtlı."
            );
        }

        // Şifreyi BCrypt ile özetle
        String passwordHash =
                passwordService.hashPassword(rawPassword);

        // Yalnızca öğrenci hesabı oluştur
        AppUser student = new AppUser(
                fullName.trim(),
                normalizedEmail,
                passwordHash,
                AppUser.Role.STUDENT
        );

        // Veritabanına kaydet
        return userRepository.saveAndFlush(student);
    }


public Optional<AppUser> authenticate(
        String email,
        String rawPassword) {

    // Giriş bilgilerini kontrol et
    if (email == null || email.isBlank()
            || rawPassword == null || rawPassword.isBlank()) {
        return Optional.empty();
    }

    // BCrypt için parola uzunluğunu kontrol et
    if (rawPassword.getBytes(
            StandardCharsets.UTF_8
        ).length > 72) {
        return Optional.empty();
    }

    // E-posta adresini normalize et
    String normalizedEmail =
            email.trim().toLowerCase(Locale.ROOT);

    if (normalizedEmail.length() > 254) {
        return Optional.empty();
    }

    // Kullanıcıyı veritabanından bul
    return userRepository.findByEmail(normalizedEmail)
        .filter(user ->
            passwordService.verifyPassword(
                rawPassword,
                user.getPasswordHash()
            )
        );
}

}
