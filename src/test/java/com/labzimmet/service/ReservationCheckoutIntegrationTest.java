
package com.labzimmet.service;

import com.labzimmet.entity.AppUser;
import com.labzimmet.entity.Department;
import com.labzimmet.entity.Equipment;
import com.labzimmet.entity.EquipmentUnit;
import com.labzimmet.entity.Reservation;
import com.labzimmet.entity.University;

import com.labzimmet.repository.AppUserRepository;
import com.labzimmet.repository.DepartmentRepository;
import com.labzimmet.repository.EquipmentRepository;
import com.labzimmet.repository.EquipmentUnitRepository;
import com.labzimmet.repository.ReservationRepository;
import com.labzimmet.repository.UniversityRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:checkout_safety_it;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.sql.init.mode=never"
})
@Transactional
class ReservationCheckoutIntegrationTest {

    @Autowired
    private UniversityRepository universityRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private EquipmentUnitRepository unitRepository;

    @Autowired
    private AppUserRepository userRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private DataSource dataSource;

    @PersistenceContext
    private EntityManager entityManager;

    // Test data identifiers.
    private record Scenario(
        Long firstId,
        Long secondId,
        Long unitId
    ) {}

    // =========================================
    // CREATE AN ISOLATED TEST SCENARIO
    // =========================================

    private Scenario createScenario() throws Exception {

        // Safety: Never run this fixture against
        // the real file-backed H2 database.
        try (Connection connection =
                 dataSource.getConnection()) {

            String url = connection.getMetaData().getURL();

            assertTrue(
                url.startsWith(
                    "jdbc:h2:mem:checkout_safety_it"
                ),
                "Test must use the isolated H2 database: "
                    + url
            );
        }

        String suffix = UUID.randomUUID()
            .toString()
            .substring(0, 8);

        // University.
        University university = universityRepository
            .saveAndFlush(
                new University("Test University " + suffix)
            );

        // Department.
        Department department = departmentRepository
            .saveAndFlush(
                new Department(
                    "Test Department",
                    university
                )
            );

        // Equipment type.
        Equipment equipment = equipmentRepository
            .saveAndFlush(
                new Equipment(
                    "Test Arduino",
                    "Test Model",
                    university,
                    department
                )
            );

        // Exactly one physical unit.
        EquipmentUnit unit = unitRepository
            .saveAndFlush(
                new EquipmentUnit(
                    "TEST-UNIT-" + suffix,
                    equipment
                )
            );

        // Two different students.
        AppUser firstStudent = userRepository
            .saveAndFlush(
                new AppUser(
                    "First Test Student",
                    "first-" + suffix + "@example.test",
                    "test-only-hash",
                    AppUser.Role.STUDENT
                )
            );

        AppUser secondStudent = userRepository
            .saveAndFlush(
                new AppUser(
                    "Second Test Student",
                    "second-" + suffix + "@example.test",
                    "test-only-hash",
                    AppUser.Role.STUDENT
                )
            );

        LocalDate today = LocalDate.now();

        // FIRST RESERVATION:
        // Its scheduled period is over,
        // but the device has not been returned.
        Reservation first = new Reservation(
            firstStudent,
            equipment,
            today.minusDays(2),
            today.minusDays(1)
        );

        first.approve(unit);

        // Direct fixture setup:
        // simulate a physical checkout in the past.
        first.checkOut();

        first = reservationRepository
            .saveAndFlush(first);

        // SECOND RESERVATION:
        // Approved for today using the same unit.
        Reservation second = new Reservation(
            secondStudent,
            equipment,
            today,
            today.plusDays(1)
        );

        second.approve(unit);

        second = reservationRepository
            .saveAndFlush(second);

        // Force writes to the real test database.
        entityManager.flush();
        entityManager.clear();

        return new Scenario(
            first.getId(),
            second.getId(),
            unit.getId()
        );
    }

    // =========================================
    // TEST 1: BLOCK DUPLICATE CHECKOUT
    // =========================================

    @Test
    void shouldBlockCheckoutWhenUnitIsStillWithAnotherStudent()
            throws Exception {

        Scenario scenario = createScenario();

        // H2 must find the existing open checkout.
        long openCheckouts = reservationRepository
            .countOtherOpenCheckouts(
                scenario.unitId(),
                scenario.secondId(),
                Reservation.Status.CHECKED_OUT
            );

        assertEquals(1L, openCheckouts);

        // Second student must not receive the unit.
        assertThrows(
            IllegalStateException.class,
            () -> reservationService
                .checkOutReservation(
                    scenario.secondId()
                )
        );
    }

    // =========================================
    // TEST 2: ALLOW CHECKOUT AFTER RETURN
    // =========================================

    @Test
    void shouldAllowCheckoutAfterFirstStudentReturnsUnit()
            throws Exception {

        Scenario scenario = createScenario();

        // Record the real return transition.
        Reservation returned = reservationService
            .returnReservation(
                scenario.firstId()
            );

        assertEquals(
            Reservation.Status.RETURNED,
            returned.getStatus()
        );

        // The previous student no longer
        // has an open checkout.
        long openCheckouts = reservationRepository
            .countOtherOpenCheckouts(
                scenario.unitId(),
                scenario.secondId(),
                Reservation.Status.CHECKED_OUT
            );

        assertEquals(0L, openCheckouts);

        // The approved second reservation
        // can now be checked out.
        Reservation checkedOut = reservationService
            .checkOutReservation(
                scenario.secondId()
            );

        assertEquals(
            Reservation.Status.CHECKED_OUT,
            checkedOut.getStatus()
        );
    }
}
