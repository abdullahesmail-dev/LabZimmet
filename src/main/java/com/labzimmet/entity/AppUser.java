
package com.labzimmet.entity;

import jakarta.persistence.*;
import java.util.Locale;

@Entity
@Table(name = "app_users")
public class AppUser {

    public enum Role {
        STUDENT,
        ADMIN
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String fullName;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(nullable = false, length = 255)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    protected AppUser() {
    }

    public AppUser(
            String fullName,
            String email,
            String passwordHash,
            Role role) {

        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException(
                "Ad soyad boş olamaz."
            );
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                "E-posta boş olamaz."
            );
        }

        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException(
                "Şifre özeti boş olamaz."
            );
        }

        if (role == null) {
            throw new IllegalArgumentException(
                "Kullanıcı rolü zorunludur."
            );
        }

        this.fullName = fullName.trim();
        this.email = email.trim()
                .toLowerCase(Locale.ROOT);
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Role getRole() {
        return role;
    }
}
