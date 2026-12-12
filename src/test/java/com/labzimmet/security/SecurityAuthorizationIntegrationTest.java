
package com.labzimmet.security;

import com.labzimmet.entity.AppUser;
import com.labzimmet.entity.Department;
import com.labzimmet.entity.Equipment;
import com.labzimmet.entity.Reservation;
import com.labzimmet.entity.University;

import com.labzimmet.repository.AppUserRepository;
import com.labzimmet.repository.DepartmentRepository;
import com.labzimmet.repository.EquipmentRepository;
import com.labzimmet.repository.ReservationRepository;
import com.labzimmet.repository.UniversityRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:labzimmet_security_it;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.sql.init.mode=never"
})
@AutoConfigureMockMvc
@Transactional
class SecurityAuthorizationIntegrationTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private DataSource dataSource;

    @Autowired
    private UniversityRepository universityRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private EquipmentRepository equipmentRepository;

    @Autowired
    private AppUserRepository userRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    // =========================================
    // DATABASE SAFETY
    // =========================================

    @BeforeEach
    void verifyIsolatedDatabase() throws Exception {

        try (Connection connection =
                 dataSource.getConnection()) {

            String url =
                connection.getMetaData().getURL();

            assertTrue(
                url.startsWith(
                    "jdbc:h2:mem:labzimmet_security_it"
                ),
                "Security tests must not use the real database: "
                    + url
            );
        }
    }

    // =========================================
    // TEST 1: STUDENT CANNOT OPEN ADMIN
    // =========================================

    @Test
    void studentCannotOpenAdminPanel()
            throws Exception {

        mvc.perform(
            get("/yonetim")
                .with(user("student@example.test")
                    .roles("STUDENT"))
        )
        .andExpect(status().isForbidden());
    }

    // =========================================
    // TEST 2: STUDENT CANNOT APPROVE
    // =========================================

    @Test
    void studentCannotApproveReservation()
            throws Exception {

        mvc.perform(
            post("/yonetim/rezervasyonlar/999/onayla")
                .with(user("student@example.test")
                    .roles("STUDENT"))
                .with(csrf())
                .param("equipmentUnitId", "1")
        )
        .andExpect(status().isForbidden());
    }

    // =========================================
    // TEST 3: STUDENT CANNOT RETURN DEVICES
    // =========================================

    @Test
    void studentCannotUseAdminReturnAction()
            throws Exception {

        mvc.perform(
            post("/yonetim/zimmet/999/iade-al")
                .with(user("student@example.test")
                    .roles("STUDENT"))
                .with(csrf())
        )
        .andExpect(status().isForbidden());
    }

    // =========================================
    // TEST 4: GUEST CANNOT CREATE RESERVATION
    // =========================================

    @Test
    void anonymousUserCannotCreateReservation()
            throws Exception {

        String startDate = LocalDate.now().plusDays(2).toString();
        String endDate = LocalDate.now().plusDays(3).toString();

        mvc.perform(
            post("/rezervasyonlar")
                .with(csrf())
                .param("equipmentId", "1")
                .param("startDate", startDate)
                .param("endDate", endDate)
        )
        .andExpect(status().is3xxRedirection())
        .andExpect(
            redirectedUrl(
                "/ekipmanlar?resumeReservation&equipmentId=1"
                    + "&startDate=" + startDate
                    + "&endDate=" + endDate
            )
        );
    }

    // =========================================
    // TEST 5: ADMIN CANNOT USE STUDENT ACTION
    // =========================================

    @Test
    void adminCannotCreateStudentReservation()
            throws Exception {

        mvc.perform(
            post("/rezervasyonlar")
                .with(user("admin@example.test")
                    .roles("ADMIN"))
                .with(csrf())
                .param("equipmentId", "1")
                .param("startDate",
                    LocalDate.now().plusDays(2).toString())
                .param("endDate",
                    LocalDate.now().plusDays(3).toString())
        )
        .andExpect(status().isForbidden());
    }

    // =========================================
    // TEST 6: STUDENT CANNOT EDIT OTHER'S BOOKING
    // =========================================

    @Test
    void studentCannotEditAnotherStudentsReservation()
            throws Exception {

        Long reservationId =
            createReservationOwnedByAnotherStudent();

        Reservation before = reservationRepository
            .findById(reservationId)
            .orElseThrow();

        LocalDate originalStart =
            before.getStartDate();

        LocalDate originalEnd =
            before.getEndDate();

        mvc.perform(
            post(
                "/rezervasyonlar/{id}/duzenle",
                reservationId
            )
                .with(user("other@example.test")
                    .roles("STUDENT"))
                .with(csrf())
                .param("startDate",
                    LocalDate.now().plusDays(10).toString())
                .param("endDate",
                    LocalDate.now().plusDays(12).toString())
        )
        .andExpect(status().is3xxRedirection())
        .andExpect(
            redirectedUrl("/rezervasyonlar")
        )
        .andExpect(
            flash().attributeExists("reservationError")
        );

        Reservation after = reservationRepository
            .findById(reservationId)
            .orElseThrow();

        assertEquals(
            originalStart,
            after.getStartDate()
        );

        assertEquals(
            originalEnd,
            after.getEndDate()
        );

        assertEquals(
            Reservation.Status.PENDING,
            after.getStatus()
        );
    }

    // =========================================
    // TEST 7: STUDENT CANNOT CANCEL OTHER'S BOOKING
    // =========================================

    @Test
    void studentCannotCancelAnotherStudentsReservation()
            throws Exception {

        Long reservationId =
            createReservationOwnedByAnotherStudent();

        mvc.perform(
            post(
                "/rezervasyonlar/{id}/iptal",
                reservationId
            )
                .with(user("other@example.test")
                    .roles("STUDENT"))
                .with(csrf())
        )
        .andExpect(status().is3xxRedirection())
        .andExpect(
            redirectedUrl("/rezervasyonlar")
        )
        .andExpect(
            flash().attributeExists("reservationError")
        );

        Reservation reservation =
            reservationRepository
                .findById(reservationId)
                .orElseThrow();

        assertEquals(
            Reservation.Status.PENDING,
            reservation.getStatus()
        );
    }

    // =========================================
    // TEST 8: CSRF PROTECTION
    // =========================================

    @Test
    void studentCannotSubmitChangesWithoutCsrf()
            throws Exception {

        mvc.perform(
            post("/rezervasyonlar/999/iptal")
                .with(user("student@example.test")
                    .roles("STUDENT"))
        )
        .andExpect(status().isForbidden());
    }

    // =========================================
    // TEST FIXTURE: REAL H2 DATA
    // =========================================

    private Long createReservationOwnedByAnotherStudent() {

        String suffix = UUID.randomUUID()
            .toString()
            .substring(0, 8);

        University university = universityRepository
            .saveAndFlush(
                new University(
                    "Security Test University " + suffix
                )
            );

        Department department = departmentRepository
            .saveAndFlush(
                new Department(
                    "Computer Engineering",
                    university
                )
            );

        Equipment equipment = equipmentRepository
            .saveAndFlush(
                new Equipment(
                    "Test Oscilloscope",
                    "Model-Security",
                    university,
                    department
                )
            );

        // Reservation owner.
        AppUser owner = userRepository
            .saveAndFlush(
                new AppUser(
                    "Reservation Owner",
                    "owner-" + suffix + "@example.test",
                    "test-only-hash",
                    AppUser.Role.STUDENT
                )
            );

        // Another student, who must not change it.
        userRepository.saveAndFlush(
            new AppUser(
                "Other Student",
                "other@example.test",
                "test-only-hash",
                AppUser.Role.STUDENT
            )
        );

        Reservation reservation = new Reservation(
            owner,
            equipment,
            LocalDate.now().plusDays(5),
            LocalDate.now().plusDays(7)
        );

        return reservationRepository
            .saveAndFlush(reservation)
            .getId();
    }
}
