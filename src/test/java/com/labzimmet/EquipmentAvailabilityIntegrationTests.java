package com.labzimmet;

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
import com.labzimmet.service.ReservationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EquipmentAvailabilityIntegrationTests {

    @Autowired
    private MockMvc mvc;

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

    @Test
    void catalogMarksEquipmentBookableEvenWhenAllUnitsAreBusyToday()
            throws Exception {

        Equipment equipment = createEquipment("Future Availability Device");
        AppUser student = createStudent();
        EquipmentUnit unit = createUnit(equipment, "FUTURE-AVAILABLE-001");
        LocalDate today = LocalDate.now();

        approve(student, equipment, unit,
            today.minusDays(1), today);

        mvc.perform(get("/ekipmanlar"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Bugün uygun değil: 0 / 1")))
            .andExpect(content().string(containsString("data-status=\"busy\"")))
            .andExpect(content().string(containsString("data-bookable=\"true\"")));

        mvc.perform(post("/rezervasyonlar")
                .with(SecurityMockMvcRequestPostProcessors.user(student.getEmail())
                    .roles("STUDENT"))
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .param("equipmentId", equipment.getId().toString())
                .param("startDate", today.plusDays(1).toString())
                .param("endDate", today.plusDays(3).toString()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/rezervasyonlar?created"));

        var reservations = reservationRepository
            .findByStudent_IdOrderByCreatedAtDesc(student.getId());
        org.junit.jupiter.api.Assertions.assertEquals(2, reservations.size());
        org.junit.jupiter.api.Assertions.assertEquals(
            Reservation.Status.PENDING,
            reservations.get(0).getStatus()
        );
    }

    @Test
    void reservationRequestRejectsDateRangeWithNoAvailablePhysicalUnits()
            throws Exception {

        Equipment equipment = createEquipment("Date Conflict Device");
        AppUser student = createStudent();
        AppUser otherStudent = createStudent();
        EquipmentUnit unit = createUnit(equipment, "DATE-CONFLICT-001");
        LocalDate today = LocalDate.now();

        approve(otherStudent, equipment, unit,
            today.plusDays(2), today.plusDays(4));

        mvc.perform(post("/rezervasyonlar")
                .with(SecurityMockMvcRequestPostProcessors.user(student.getEmail())
                    .roles("STUDENT"))
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .param("equipmentId", equipment.getId().toString())
                .param("startDate", today.plusDays(3).toString())
                .param("endDate", today.plusDays(5).toString()))
            .andExpect(status().is3xxRedirection())
            .andExpect(redirectedUrl("/ekipmanlar?bookingError"))
            .andExpect(flash().attribute(
                "lzReservationError",
                "Seçilen tarihlerde uygun fiziksel cihaz bulunmuyor."
            ));

        org.junit.jupiter.api.Assertions.assertTrue(
            reservationRepository
                .findByStudent_IdOrderByCreatedAtDesc(student.getId())
                .isEmpty()
        );
    }

    @Test
    void catalogShowsUnitsAvailableTodayExcludingApprovedAndOpenCheckouts()
            throws Exception {

        Equipment equipment = createEquipment("Availability Device");
        AppUser student = createStudent();
        LocalDate today = LocalDate.now();

        EquipmentUnit approvedToday = createUnit(equipment, "AVAILABLE-001");
        EquipmentUnit approvedLater = createUnit(equipment, "AVAILABLE-002");
        EquipmentUnit checkedOut = createUnit(equipment, "AVAILABLE-003");
        EquipmentUnit returned = createUnit(equipment, "AVAILABLE-004");
        createUnit(equipment, "AVAILABLE-005");

        approve(student, equipment, approvedToday,
            today.minusDays(1), today.plusDays(1));
        approve(student, equipment, approvedLater,
            today.plusDays(4), today.plusDays(6));

        Reservation openCheckout = new Reservation(
            student,
            equipment,
            today.minusDays(4),
            today.minusDays(2)
        );
        openCheckout.approve(checkedOut);
        openCheckout.checkOut();
        reservationRepository.saveAndFlush(openCheckout);

        Reservation returnedReservation = new Reservation(
            student,
            equipment,
            today.minusDays(8),
            today.minusDays(6)
        );
        returnedReservation.approve(returned);
        returnedReservation.checkOut();
        returnedReservation.markReturned();
        reservationRepository.saveAndFlush(returnedReservation);

        mvc.perform(get("/ekipmanlar"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Bugün uygun: 3 / 5")))
            .andExpect(content().string(containsString("data-status=\"requestable\"")))
            .andExpect(content().string(containsString("data-available-count=\"3\"")))
            .andExpect(content().string(containsString("data-total-count=\"5\"")));
    }

    @Test
    void catalogShowsUnavailableWhenAllUnitsAreCheckedOut()
            throws Exception {

        Equipment equipment = createEquipment("Checked Out Device");
        AppUser student = createStudent();
        EquipmentUnit unit = createUnit(equipment, "CHECKED-OUT-001");

        Reservation reservation = new Reservation(
            student,
            equipment,
            LocalDate.now().minusDays(5),
            LocalDate.now().minusDays(2)
        );
        reservation.approve(unit);
        reservation.checkOut();
        reservationRepository.saveAndFlush(reservation);

        mvc.perform(get("/ekipmanlar"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Bugün uygun değil: 0 / 1")))
            .andExpect(content().string(containsString("data-status=\"busy\"")))
            .andExpect(content().string(containsString("data-available-count=\"0\"")));
    }

    @Test
    void catalogShowsOutOfStockWhenEquipmentHasNoPhysicalUnits()
            throws Exception {

        createEquipment("No Stock Device");

        mvc.perform(get("/ekipmanlar"))
            .andExpect(status().isOk())
            .andExpect(content().string(containsString("Stokta yok")))
            .andExpect(content().string(containsString("data-total-count=\"0\"")));
    }

    private Equipment createEquipment(String name) {
        String suffix = UUID.randomUUID().toString();
        University university = universityRepository.saveAndFlush(
            new University("Availability University " + suffix)
        );
        Department department = departmentRepository.saveAndFlush(
            new Department("Availability Department " + suffix, university)
        );
        return equipmentRepository.saveAndFlush(
            new Equipment(name, "Model-" + suffix, university, department)
        );
    }

    private AppUser createStudent() {
        return userRepository.saveAndFlush(new AppUser(
            "Availability Test Student",
            "availability-" + UUID.randomUUID() + "@example.test",
            "test-only-hash",
            AppUser.Role.STUDENT
        ));
    }

    private EquipmentUnit createUnit(Equipment equipment, String code) {
        return unitRepository.saveAndFlush(
            new EquipmentUnit(code, equipment)
        );
    }

    private void approve(
            AppUser student,
            Equipment equipment,
            EquipmentUnit unit,
            LocalDate startDate,
            LocalDate endDate) {

        Reservation reservation = new Reservation(
            student,
            equipment,
            startDate,
            endDate
        );
        reservation.approve(unit);
        reservationRepository.saveAndFlush(reservation);
    }

    @org.junit.jupiter.api.BeforeEach
    void verifyAvailabilityTestsUseIsolatedH2() throws Exception {
        try (Connection connection = dataSource.getConnection()) {
            org.junit.jupiter.api.Assertions.assertTrue(
                connection.getMetaData().getURL()
                    .startsWith("jdbc:h2:mem:labzimmet_test"),
                "Availability tests must not access the local file database."
            );
        }
    }
}
