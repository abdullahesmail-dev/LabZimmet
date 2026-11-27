
package com.labzimmet.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.Instant;

@Entity
@Table(name = "reservations")
public class Reservation {

    public enum Status {
        PENDING,
        APPROVED,
        REJECTED,
        CANCELLED,
        CHECKED_OUT,
        RETURNED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private AppUser student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "equipment_id", nullable = false)
    private Equipment equipment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipment_unit_id")
    private EquipmentUnit equipmentUnit;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;
//هذا الحقل سيسجل الوقت الفعلي الذي جرى فيه تسليم الجهاز.
@Column(name = "checked_out_at")
private Instant checkedOutAt;

@Column(name = "returned_at")
private Instant returnedAt;

    protected Reservation() {
    }

    public Reservation(
            AppUser student,
            Equipment equipment,
            LocalDate startDate,
            LocalDate endDate) {

        if (student == null || equipment == null) {
            throw new IllegalArgumentException(
                "Öğrenci ve ekipman zorunludur."
            );
        }

        if (student.getRole() != AppUser.Role.STUDENT) {
            throw new IllegalArgumentException(
                "Rezervasyon yalnızca öğrenci için oluşturulabilir."
            );
        }

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                "Rezervasyon tarihleri zorunludur."
            );
        }

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                "Bitiş tarihi başlangıçtan önce olamaz."
            );
        }

        this.student = student;
        this.equipment = equipment;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = Status.PENDING;
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public Long getId() {
        return id;
    }

    public AppUser getStudent() {
        return student;
    }

    public Equipment getEquipment() {
        return equipment;
    }

    public EquipmentUnit getEquipmentUnit() {
        return equipmentUnit;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public Status getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }


public void approve(EquipmentUnit unit) {

    // Sadece bekleyen rezervasyon onaylanabilir
    if (status != Status.PENDING) {
        throw new IllegalStateException(
            "Yalnızca bekleyen rezervasyonlar onaylanabilir."
        );
    }

    // Fiziksel cihaz seçilmiş olmalı
    if (unit == null) {
        throw new IllegalArgumentException(
            "Onay için bir cihaz seçilmelidir."
        );
    }

    // Seçilen cihaz, istenen ekipman türüne ait olmalı
    if (equipment.getId() == null ||
            unit.getEquipment() == null ||
            !equipment.getId().equals(
                unit.getEquipment().getId()
            )) {

        throw new IllegalArgumentException(
            "Seçilen cihaz rezervasyon ekipmanıyla eşleşmiyor."
        );
    }

    // Cihazı ata ve rezervasyonu onayla
    this.equipmentUnit = unit;
    this.status = Status.APPROVED;
}



public void reject() {

    // Sadece bekleyen rezervasyonlar reddedilebilir
    if (status != Status.PENDING) {
        throw new IllegalStateException(
            "Yalnızca bekleyen rezervasyonlar reddedilebilir."
        );
    }

    // Rezervasyonu reddet
    this.status = Status.REJECTED;
    this.equipmentUnit = null;
}



public void checkOut() {

    // Sadece onaylanmış rezervasyon teslim edilebilir
    if (status != Status.APPROVED) {
        throw new IllegalStateException(
            "Yalnızca onaylanmış rezervasyonlar teslim edilebilir."
        );
    }

    // Fiziksel cihaz atanmış olmalı
    if (equipmentUnit == null) {
        throw new IllegalStateException(
            "Rezervasyona fiziksel cihaz atanmamış."
        );
    }

    // Teslim tarihini kaydet
    this.checkedOutAt = Instant.now();

    // Rezervasyon durumunu güncelle
    this.status = Status.CHECKED_OUT;
}

public Instant getCheckedOutAt() {
    return checkedOutAt;
}


public void markReturned() {

    // Yalnızca teslim edilmiş cihazlar iade edilebilir
    if (status != Status.CHECKED_OUT) {
        throw new IllegalStateException(
            "Yalnızca teslim edilmiş cihazlar iade edilebilir."
        );
    }

    // Fiziksel cihaz bilgisi bulunmalı
    if (equipmentUnit == null) {
        throw new IllegalStateException(
            "Rezervasyona atanmış cihaz bulunamadı."
        );
    }

    // Gerçek iade zamanını kaydet
    this.returnedAt = Instant.now();

    // Rezervasyon durumunu güncelle
    this.status = Status.RETURNED;
}

public Instant getReturnedAt() {
    return returnedAt;
}

    // Öğrenci, yalnızca bekleyen talebin
    // kullanım tarihlerini değiştirebilir.
    public void updatePendingDates(
            LocalDate newStartDate,
            LocalDate newEndDate) {

        if (this.status != Status.PENDING) {
            throw new IllegalStateException(
                "Yalnızca bekleyen rezervasyonlar düzenlenebilir."
            );
        }

        if (this.equipmentUnit != null) {
            throw new IllegalStateException(
                "Fiziksel cihaz atanmış rezervasyon düzenlenemez."
            );
        }

        if (newStartDate == null || newEndDate == null) {
            throw new IllegalArgumentException(
                "Başlangıç ve bitiş tarihleri zorunludur."
            );
        }

        if (newStartDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                "Geçmiş tarih seçilemez."
            );
        }

        if (newEndDate.isBefore(newStartDate)) {
            throw new IllegalArgumentException(
                "Bitiş tarihi başlangıçtan önce olamaz."
            );
        }

        this.startDate = newStartDate;
        this.endDate = newEndDate;
    }

    // Bekleyen talebi geçmişini silmeden iptal eder.
    public void cancelPending() {

        if (this.status != Status.PENDING) {
            throw new IllegalStateException(
                "Yalnızca bekleyen rezervasyonlar iptal edilebilir."
            );
        }

        if (this.equipmentUnit != null) {
            throw new IllegalStateException(
                "Cihaz atanmış rezervasyon iptal edilemez."
            );
        }

        this.status = Status.CANCELLED;
    }

}
