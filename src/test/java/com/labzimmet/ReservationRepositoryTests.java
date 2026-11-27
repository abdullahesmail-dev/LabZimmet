
package com.labzimmet;

import com.labzimmet.entity.*;
import com.labzimmet.repository.*;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ReservationRepositoryTests {

    @Autowired
    private UniversityRepository universityRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void shouldSaveAndRetrieveStudentReservation() {

        // 1. Üniversite oluştur
        University university = universityRepository.save(
            new University("Reservation Test University")
        );

        // 2. Bölüm oluştur
        Department department = departmentRepository.save(
            new Department("Bilgisayar Mühendisliği", university)
        );

        // 3. Ekipman oluştur
        Equipment equipment = equipmentRepository.save(
            new Equipment(
                "Arduino Uno",
                "R3",
                university,
                department
            )
        );

        // 4. Test öğrencisi oluştur
        // Gerçek girişte kullanılmayan test verisi
        AppUser student = new AppUser(
            "Test Öğrencisi",
            "student-reservation@example.com",
            "TEST_ONLY_NOT_A_PASSWORD_HASH",
            AppUser.Role.STUDENT
        );

        entityManager.persist(student);

        // 5. Rezervasyon oluştur
        Reservation reservation = new Reservation(
            student,
            equipment,
            LocalDate.of(2027, 1, 15),
            LocalDate.of(2027, 1, 17)
        );

        reservationRepository.save(reservation);

        // 6. Veritabanına yaz ve belleği temizle
        entityManager.flush();
        entityManager.clear();

        // 7. Öğrencinin rezervasyonlarını getir
        List<Reservation> results =
            reservationRepository
                .findByStudent_IdOrderByCreatedAtDesc(
                    student.getId()
                );

        assertEquals(1, results.size());

        Reservation saved = results.get(0);

        // 8. Kaydedilen bilgileri kontrol et
        assertEquals(
            equipment.getId(),
            saved.getEquipment().getId()
        );

        assertEquals(
            Reservation.Status.PENDING,
            saved.getStatus()
        );

        assertEquals(
            LocalDate.of(2027, 1, 15),
            saved.getStartDate()
        );

        assertEquals(
            LocalDate.of(2027, 1, 17),
            saved.getEndDate()
        );

        assertNotNull(saved.getCreatedAt());

        assertNull(saved.getEquipmentUnit());
    }
}
