
package com.labzimmet.config;

import com.labzimmet.entity.AppUser;
import com.labzimmet.repository.AppUserRepository;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
    name = "labzimmet.bootstrap-admin",
    havingValue = "true"
)
public class AdminBootstrap implements ApplicationRunner {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminBootstrap(
            AppUserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {

        String fullName =
            requiredEnvironment("LABZIMMET_ADMIN_NAME").trim();

        String email =
            requiredEnvironment("LABZIMMET_ADMIN_EMAIL")
                .trim()
                .toLowerCase(Locale.ROOT);

        String password =
            requiredEnvironment("LABZIMMET_ADMIN_PASSWORD");

        if (password.length() < 12 ||
                password.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new IllegalArgumentException(
                "Admin password must have at least 12 characters " +
                "and at most 72 UTF-8 bytes."
            );
        }

        var existing = userRepository.findByEmail(email);

        if (existing.isPresent()) {

            if (existing.get().getRole() != AppUser.Role.ADMIN) {
                throw new IllegalStateException(
                    "This email belongs to a student account."
                );
            }

            System.out.println(
                "LabZimmet: ADMIN account already exists."
            );

            return;
        }

        AppUser admin = new AppUser(
            fullName,
            email,
            passwordEncoder.encode(password),
            AppUser.Role.ADMIN
        );

        userRepository.saveAndFlush(admin);

        System.out.println(
            "LabZimmet: ADMIN account created successfully."
        );
    }

    private String requiredEnvironment(String name) {

        String value = System.getenv(name);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                "Missing environment variable: " + name
            );
        }

        return value;
    }
}
