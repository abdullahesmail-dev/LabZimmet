
package com.labzimmet.service;

import com.labzimmet.entity.AppUser;
import com.labzimmet.entity.Reservation;
import com.labzimmet.repository.AppUserRepository;
import com.labzimmet.repository.ReservationRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class StudentReservationService {

    private final AppUserRepository userRepository;
    private final ReservationRepository reservationRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public StudentReservationService(
            AppUserRepository userRepository,
            ReservationRepository reservationRepository) {

        this.userRepository = userRepository;
        this.reservationRepository = reservationRepository;
    }

    // Giriş yapan gerçek öğrenciyi H2 üzerinden doğrula.
    private AppUser findStudent(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                "Oturum bulunamadı. Tekrar giriş yapın."
            );
        }

        AppUser student = userRepository.findByEmail(email)
            .orElseThrow(() -> new IllegalArgumentException(
                "Öğrenci hesabı bulunamadı."
            ));

        if (student.getRole() != AppUser.Role.STUDENT) {
            throw new IllegalStateException(
                "Bu işlem yalnızca öğrenci hesaplarına açıktır."
            );
        }

        return student;
    }

    // Rezervasyonu kilitle ve sahibini kontrol et.
    private Reservation findOwnedReservation(
            Long reservationId,
            AppUser student) {

        if (reservationId == null || reservationId <= 0) {
            throw new IllegalArgumentException(
                "Geçersiz rezervasyon numarası."
            );
        }

        Reservation reservation = entityManager.find(
            Reservation.class,
            reservationId,
            LockModeType.PESSIMISTIC_WRITE
        );

        // Aynı hata mesajını kullanarak
        // diğer öğrencilerin taleplerini gizle.
        if (reservation == null ||
                !student.getId().equals(
                    reservation.getStudent().getId()
                )) {

            throw new IllegalArgumentException(
                "Rezervasyon bulunamadı."
            );
        }

        return reservation;
    }

    // =====================================
    // EDIT PENDING DATES
    // =====================================

    @Transactional
    public Reservation updatePendingDates(
            Long reservationId,
            String studentEmail,
            LocalDate startDate,
            LocalDate endDate) {

        AppUser student = findStudent(studentEmail);

        Reservation reservation = findOwnedReservation(
            reservationId,
            student
        );

        reservation.updatePendingDates(
            startDate,
            endDate
        );

        return reservationRepository.saveAndFlush(
            reservation
        );
    }

    // =====================================
    // CANCEL PENDING REQUEST
    // =====================================

    @Transactional
    public Reservation cancelPending(
            Long reservationId,
            String studentEmail) {

        AppUser student = findStudent(studentEmail);

        Reservation reservation = findOwnedReservation(
            reservationId,
            student
        );

        reservation.cancelPending();

        return reservationRepository.saveAndFlush(
            reservation
        );
    }
}
