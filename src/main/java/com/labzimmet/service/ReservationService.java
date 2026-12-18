
package com.labzimmet.service;

import com.labzimmet.entity.AppUser;
import com.labzimmet.entity.Equipment;
import com.labzimmet.entity.EquipmentUnit;
import com.labzimmet.entity.Reservation;

import com.labzimmet.repository.AppUserRepository;
import com.labzimmet.repository.EquipmentRepository;
import com.labzimmet.repository.EquipmentUnitRepository;
import com.labzimmet.repository.ReservationRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReservationService {

    private final AppUserRepository userRepository;
    private final EquipmentRepository equipmentRepository;
    private final EquipmentUnitRepository unitRepository;
    private final ReservationRepository reservationRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public ReservationService(
            AppUserRepository userRepository,
            EquipmentRepository equipmentRepository,
            EquipmentUnitRepository unitRepository,
            ReservationRepository reservationRepository) {

        this.userRepository = userRepository;
        this.equipmentRepository = equipmentRepository;
        this.unitRepository = unitRepository;
        this.reservationRepository = reservationRepository;
    }

    // Öğrenci rezervasyon talebi oluşturur
    @Transactional
    public Reservation createPendingReservation(
            Long studentId,
            Long equipmentId,
            LocalDate startDate,
            LocalDate endDate) {

        if (studentId == null || equipmentId == null) {
            throw new IllegalArgumentException(
                "Öğrenci ve ekipman zorunludur."
            );
        }

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                "Rezervasyon tarihleri zorunludur."
            );
        }

        if (startDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                "Geçmiş tarih için rezervasyon yapılamaz."
            );
        }

        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException(
                "Bitiş tarihi başlangıçtan önce olamaz."
            );
        }

        AppUser student = userRepository.findById(studentId)
            .orElseThrow(() -> new IllegalArgumentException(
                "Öğrenci bulunamadı."
            ));

        if (student.getRole() != AppUser.Role.STUDENT) {
            throw new IllegalArgumentException(
                "Yalnızca öğrenciler rezervasyon yapabilir."
            );
        }

        Equipment equipment = equipmentRepository
            .findById(equipmentId)
            .orElseThrow(() -> new IllegalArgumentException(
                "Ekipman bulunamadı."
            ));

        long availableUnits = unitRepository
            .countAvailableUnitsForDateRange(
                equipmentId,
                startDate,
                endDate,
                LocalDate.now(),
                Reservation.Status.APPROVED,
                Reservation.Status.CHECKED_OUT
            );

        if (availableUnits == 0) {
            throw new IllegalStateException(
                "Seçilen tarihlerde uygun fiziksel cihaz bulunmuyor."
            );
        }

        Reservation reservation = new Reservation(
            student,
            equipment,
            startDate,
            endDate
        );

        return reservationRepository.save(reservation);
    }

    // Yönetici bekleyen rezervasyonu onaylar
    @Transactional
    public Reservation approveReservation(
            Long reservationId,
            Long equipmentUnitId) {

        if (reservationId == null || equipmentUnitId == null) {
            throw new IllegalArgumentException(
                "Rezervasyon ve cihaz seçilmelidir."
            );
        }

        // Aynı rezervasyonun eşzamanlı onayını önle
        Reservation reservation = entityManager.find(
            Reservation.class,
            reservationId,
            LockModeType.PESSIMISTIC_WRITE
        );

        if (reservation == null) {
            throw new IllegalArgumentException(
                "Rezervasyon bulunamadı."
            );
        }

        if (reservation.getStatus() != Reservation.Status.PENDING) {
            throw new IllegalStateException(
                "Yalnızca bekleyen rezervasyonlar onaylanabilir."
            );
        }

        if (reservation.getStartDate().isBefore(LocalDate.now())) {
            throw new IllegalStateException(
                "Başlangıç tarihi geçmiş rezervasyon onaylanamaz."
            );
        }

        // Serialize approvals for the same equipment, even when they
        // target different physical units. This keeps stock validation
        // consistent across all units belonging to the equipment.
        Equipment equipment = equipmentRepository
            .findByIdForUpdate(reservation.getEquipment().getId())
            .orElseThrow(() -> new IllegalArgumentException(
                "Ekipman bulunamadı."
            ));

        long availableUnits = unitRepository
            .countAvailableUnitsForDateRange(
                equipment.getId(),
                reservation.getStartDate(),
                reservation.getEndDate(),
                LocalDate.now(),
                Reservation.Status.APPROVED,
                Reservation.Status.CHECKED_OUT
            );

        if (availableUnits == 0) {
            throw new IllegalStateException(
                "Seçilen tarihlerde uygun fiziksel cihaz bulunmuyor."
            );
        }

        // Fiziksel cihazı kilitle
        EquipmentUnit unit = unitRepository
            .findByIdForUpdate(equipmentUnitId)
            .orElseThrow(() -> new IllegalArgumentException(
                "Cihaz bulunamadı."
            ));

        long unavailableReservations = unitRepository
            .countUnavailableReservationsForUnitAndDateRange(
                unit.getId(),
                reservation.getStartDate(),
                reservation.getEndDate(),
                LocalDate.now(),
                Reservation.Status.APPROVED,
                Reservation.Status.CHECKED_OUT
            );

        if (unavailableReservations > 0) {
            throw new IllegalStateException(
                "Seçilen cihaz bu tarihler için uygun değil."
            );
        }

        // Seçilen cihazın ekipman türünü kontrol et
        if (!equipment.getId().equals(unit.getEquipment().getId())) {

            throw new IllegalArgumentException(
                "Cihaz, rezervasyondaki ekipmanla eşleşmiyor."
            );
        }

        // Onaylanmış veya teslim edilmiş çakışmaları bul
        long conflicts = reservationRepository
            .countOverlappingReservations(
                unit.getId(),
                reservation.getStartDate(),
                reservation.getEndDate(),
                List.of(
                    Reservation.Status.APPROVED,
                    Reservation.Status.CHECKED_OUT
                )
            );

        if (conflicts > 0) {
            throw new IllegalStateException(
                "Bu cihaz seçilen tarihlerde rezerve edilmiş."
            );
        }

        // Cihazı ata ve rezervasyonu onayla
        reservation.approve(unit);

        // Değişiklikleri veritabanına yaz
        reservationRepository.saveAndFlush(reservation);

        return reservation;
    }



@Transactional
public Reservation rejectReservation(Long reservationId) {

    // Rezervasyon numarasını kontrol et
    if (reservationId == null) {
        throw new IllegalArgumentException(
            "Rezervasyon numarası zorunludur."
        );
    }

    // Rezervasyonu kilitleyerek veritabanından getir
    Reservation reservation = entityManager.find(
        Reservation.class,
        reservationId,
        LockModeType.PESSIMISTIC_WRITE
    );

    if (reservation == null) {
        throw new IllegalArgumentException(
            "Rezervasyon bulunamadı."
        );
    }

    // Bekleyen rezervasyonu reddet
    reservation.reject();

    // Değişikliği veritabanına kaydet
    reservationRepository.saveAndFlush(reservation);

    return reservation;
}




@Transactional
public Reservation checkOutReservation(Long reservationId) {

    if (reservationId == null) {
        throw new IllegalArgumentException(
            "Rezervasyon numarası zorunludur."
        );
    }

    // Rezervasyonu yazma kilidiyle getir.
    Reservation reservation = entityManager.find(
        Reservation.class,
        reservationId,
        LockModeType.PESSIMISTIC_WRITE
    );

    if (reservation == null) {
        throw new IllegalArgumentException(
            "Rezervasyon bulunamadı."
        );
    }

    // Yalnızca onaylanmış rezervasyon teslim edilebilir.
    if (reservation.getStatus() != Reservation.Status.APPROVED) {
        throw new IllegalStateException(
            "Yalnızca onaylanmış rezervasyonlar teslim edilebilir."
        );
    }

    LocalDate today = LocalDate.now();

    if (today.isBefore(reservation.getStartDate())
            || today.isAfter(reservation.getEndDate())) {
        throw new IllegalStateException(
            "Cihaz yalnızca rezervasyon tarihleri içinde teslim edilebilir."
        );
    }

    EquipmentUnit assignedUnit = reservation.getEquipmentUnit();

    if (assignedUnit == null || assignedUnit.getId() == null) {
        throw new IllegalStateException(
            "Rezervasyona fiziksel cihaz atanmamış."
        );
    }

    // Fiziksel cihazı da kilitle.
    // Böylece aynı cihaz için eşzamanlı teslim ve iade
    // işlemleri sırayla değerlendirilir.
    EquipmentUnit lockedUnit = unitRepository
        .findByIdForUpdate(assignedUnit.getId())
        .orElseThrow(() -> new IllegalArgumentException(
            "Fiziksel cihaz bulunamadı."
        ));

    // Gerçek teslim durumunu kontrol et.
    // Tarih aralığına bakılmaz; cihazın halen
    // başka bir öğrencide olması yeterlidir.
    long openCheckouts = reservationRepository
        .countOtherOpenCheckouts(
            lockedUnit.getId(),
            reservation.getId(),
            Reservation.Status.CHECKED_OUT
        );

    if (openCheckouts > 0) {
        throw new IllegalStateException(
            "Bu cihaz henüz iade edilmemiş. " +
            "Başka bir öğrenciye teslim edilemez."
        );
    }

    // Kontroller başarılıysa cihazı teslim et.
    reservation.checkOut();

    return reservationRepository.saveAndFlush(reservation);
}



@Transactional
public Reservation returnReservation(Long reservationId) {

    if (reservationId == null) {
        throw new IllegalArgumentException(
            "Rezervasyon numarası zorunludur."
        );
    }

    Reservation reservation = entityManager.find(
        Reservation.class,
        reservationId,
        LockModeType.PESSIMISTIC_WRITE
    );

    if (reservation == null) {
        throw new IllegalArgumentException(
            "Rezervasyon bulunamadı."
        );
    }

    if (reservation.getStatus() != Reservation.Status.CHECKED_OUT) {
        throw new IllegalStateException(
            "Yalnızca teslim edilmiş cihazlar iade alınabilir."
        );
    }

    EquipmentUnit assignedUnit = reservation.getEquipmentUnit();

    if (assignedUnit == null || assignedUnit.getId() == null) {
        throw new IllegalStateException(
            "Rezervasyona fiziksel cihaz atanmamış."
        );
    }

    // Teslim ve iade aynı fiziksel cihaz kilidini kullanır.
    unitRepository.findByIdForUpdate(assignedUnit.getId())
        .orElseThrow(() -> new IllegalArgumentException(
            "Fiziksel cihaz bulunamadı."
        ));

    reservation.markReturned();

    return reservationRepository.saveAndFlush(reservation);
}

}
