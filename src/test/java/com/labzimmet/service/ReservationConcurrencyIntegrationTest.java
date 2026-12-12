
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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;

import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:labzimmet_concurrency_it;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=15000",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.sql.init.mode=never"
})
class ReservationConcurrencyIntegrationTest {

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
    private PlatformTransactionManager transactionManager;

    @Autowired
    private DataSource dataSource;

    private record Scenario(
        Long firstReservationId,
        Long secondReservationId,
        Long unitId
    ) {}

    private record ApprovalScenario(
        Long equipmentId,
        Long firstReservationId,
        Long secondReservationId,
        Long firstUnitId,
        Long secondUnitId,
        long totalUnits
    ) {}

    // =========================================
    // VERIFY DATABASE IS ISOLATED
    // =========================================

    @BeforeEach
    void verifyTestDatabase() throws Exception {

        try (Connection connection =
                 dataSource.getConnection()) {

            String url =
                connection.getMetaData().getURL();

            assertTrue(
                url.startsWith(
                    "jdbc:h2:mem:labzimmet_concurrency_it"
                ),
                "Test must use isolated H2: " + url
            );
        }
    }

    // =========================================
    // CREATE AND COMMIT TEST DATA
    // =========================================

    private Scenario createScenario(
            boolean firstAlreadyCheckedOut) {

        TransactionTemplate transaction =
            new TransactionTemplate(transactionManager);

        Scenario scenario = transaction.execute(status -> {

            String suffix = UUID.randomUUID()
                .toString()
                .substring(0, 8);

            University university = universityRepository
                .saveAndFlush(
                    new University("Concurrency University " + suffix)
                );

            Department department = departmentRepository
                .saveAndFlush(
                    new Department(
                        "Concurrency Department",
                        university
                    )
                );

            Equipment equipment = equipmentRepository
                .saveAndFlush(
                    new Equipment(
                        "Concurrency Test Device",
                        "Test Model",
                        university,
                        department
                    )
                );

            // Exactly one physical device.
            EquipmentUnit unit = unitRepository
                .saveAndFlush(
                    new EquipmentUnit(
                        "CONCURRENT-" + suffix,
                        equipment
                    )
                );

            AppUser firstStudent = userRepository
                .saveAndFlush(
                    new AppUser(
                        "First Student",
                        "first-" + suffix + "@example.test",
                        "test-only-hash",
                        AppUser.Role.STUDENT
                    )
                );

            AppUser secondStudent = userRepository
                .saveAndFlush(
                    new AppUser(
                        "Second Student",
                        "second-" + suffix + "@example.test",
                        "test-only-hash",
                        AppUser.Role.STUDENT
                    )
                );

            LocalDate today = LocalDate.now();

            // First reservation:
            // Either approved for today,
            // or already checked out and overdue.
            LocalDate firstStart =
                firstAlreadyCheckedOut
                    ? today.minusDays(3)
                    : today;

            LocalDate firstEnd =
                firstAlreadyCheckedOut
                    ? today.minusDays(1)
                    : today.plusDays(2);

            Reservation first = new Reservation(
                firstStudent,
                equipment,
                firstStart,
                firstEnd
            );

            // Direct fixture setup intentionally creates
            // reservations for the same physical unit.
            first.approve(unit);

            if (firstAlreadyCheckedOut) {
                first.checkOut();
            }

            first = reservationRepository
                .saveAndFlush(first);

            // Second reservation:
            // Same physical device, current dates.
            Reservation second = new Reservation(
                secondStudent,
                equipment,
                today,
                today.plusDays(2)
            );

            second.approve(unit);

            second = reservationRepository
                .saveAndFlush(second);

            return new Scenario(
                first.getId(),
                second.getId(),
                unit.getId()
            );
        });

        assertNotNull(scenario);

        // TransactionTemplate commits before returning.
        // Worker threads can now see these records.
        return scenario;
    }

    private ApprovalScenario createApprovalScenario() {

        TransactionTemplate transaction =
            new TransactionTemplate(transactionManager);

        ApprovalScenario scenario = transaction.execute(status -> {

            String suffix = UUID.randomUUID()
                .toString()
                .substring(0, 8);

            University university = universityRepository
                .saveAndFlush(
                    new University("Approval University " + suffix)
                );

            Department department = departmentRepository
                .saveAndFlush(
                    new Department("Approval Department", university)
                );

            Equipment equipment = equipmentRepository
                .saveAndFlush(
                    new Equipment(
                        "Approval Test Device",
                        "Test Model",
                        university,
                        department
                    )
                );

            EquipmentUnit firstUnit = unitRepository.saveAndFlush(
                new EquipmentUnit("APPROVAL-A-" + suffix, equipment)
            );
            EquipmentUnit secondUnit = unitRepository.saveAndFlush(
                new EquipmentUnit("APPROVAL-B-" + suffix, equipment)
            );

            AppUser firstStudent = userRepository.saveAndFlush(
                new AppUser(
                    "Approval Student One",
                    "approval-one-" + suffix + "@example.test",
                    "test-only-hash",
                    AppUser.Role.STUDENT
                )
            );
            AppUser secondStudent = userRepository.saveAndFlush(
                new AppUser(
                    "Approval Student Two",
                    "approval-two-" + suffix + "@example.test",
                    "test-only-hash",
                    AppUser.Role.STUDENT
                )
            );

            LocalDate startDate = LocalDate.now().plusDays(1);
            LocalDate endDate = startDate.plusDays(2);

            Reservation first = reservationRepository.saveAndFlush(
                new Reservation(
                    firstStudent,
                    equipment,
                    startDate,
                    endDate
                )
            );
            Reservation second = reservationRepository.saveAndFlush(
                new Reservation(
                    secondStudent,
                    equipment,
                    startDate,
                    endDate
                )
            );

            return new ApprovalScenario(
                equipment.getId(),
                first.getId(),
                second.getId(),
                firstUnit.getId(),
                secondUnit.getId(),
                unitRepository.countByEquipment_Id(equipment.getId())
            );
        });

        assertNotNull(scenario);
        return scenario;
    }

    // =========================================
    // START TWO OPERATIONS TOGETHER
    // =========================================

    private <T> Future<T> submitTogether(
            ExecutorService executor,
            CountDownLatch ready,
            CountDownLatch start,
            Callable<T> operation) {

        return executor.submit(() -> {

            ready.countDown();

            boolean started = start.await(
                10,
                TimeUnit.SECONDS
            );

            if (!started) {
                throw new IllegalStateException(
                    "Concurrent test start timed out."
                );
            }

            return operation.call();
        });
    }

    private void releaseWorkers(
            CountDownLatch ready,
            CountDownLatch start) throws Exception {

        assertTrue(
            ready.await(10, TimeUnit.SECONDS),
            "Both worker threads must be ready."
        );

        start.countDown();
    }

    // Return true only when checkout succeeds.
    // A business-rule rejection returns false.
    private boolean attemptCheckout(Long reservationId) {

        try {

            reservationService.checkOutReservation(
                reservationId
            );

            return true;

        } catch (IllegalStateException expected) {

            return false;
        }
    }

    private boolean attemptApproval(
            Long reservationId,
            Long unitId) {

        try {
            reservationService.approveReservation(reservationId, unitId);
            return true;
        } catch (IllegalStateException expected) {
            return false;
        }
    }

    private long countOpenCheckouts(Long unitId) {

        // -1 does not exclude either test reservation.
        return reservationRepository.countOtherOpenCheckouts(
            unitId,
            -1L,
            Reservation.Status.CHECKED_OUT
        );
    }

    // =========================================
    // TEST 1
    // TWO CONCURRENT CHECKOUTS
    // =========================================

    @Test
    void onlyOneConcurrentCheckoutCanSucceed()
            throws Exception {

        Scenario scenario = createScenario(false);

        ExecutorService executor =
            Executors.newFixedThreadPool(2);

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        try {

            Future<Boolean> first = submitTogether(
                executor,
                ready,
                start,
                () -> attemptCheckout(
                    scenario.firstReservationId()
                )
            );

            Future<Boolean> second = submitTogether(
                executor,
                ready,
                start,
                () -> attemptCheckout(
                    scenario.secondReservationId()
                )
            );

            releaseWorkers(ready, start);

            boolean firstSucceeded =
                first.get(25, TimeUnit.SECONDS);

            boolean secondSucceeded =
                second.get(25, TimeUnit.SECONDS);

            int successfulOperations =
                (firstSucceeded ? 1 : 0)
                + (secondSucceeded ? 1 : 0);

            // One checkout must succeed.
            // The other must be rejected.
            assertEquals(
                1,
                successfulOperations,
                "Exactly one checkout should succeed."
            );

            // Verify the actual stored H2 records.
            assertEquals(
                1L,
                countOpenCheckouts(scenario.unitId()),
                "A physical unit cannot have two open checkouts."
            );

            Reservation firstSaved = reservationRepository
                .findById(scenario.firstReservationId())
                .orElseThrow();

            Reservation secondSaved = reservationRepository
                .findById(scenario.secondReservationId())
                .orElseThrow();

            int checkedOutRecords = 0;

            if (firstSaved.getStatus()
                    == Reservation.Status.CHECKED_OUT) {
                checkedOutRecords++;
            }

            if (secondSaved.getStatus()
                    == Reservation.Status.CHECKED_OUT) {
                checkedOutRecords++;
            }

            assertEquals(1, checkedOutRecords);

        } finally {

            start.countDown();
            executor.shutdownNow();
        }
    }

    // =========================================
    // TEST 2
    // CONCURRENT RETURN AND CHECKOUT
    // =========================================

    @Test
    void concurrentReturnAndCheckoutKeepCustodyConsistent()
            throws Exception {

        // First student has an overdue device.
        // Second student has an approved reservation.
        Scenario scenario = createScenario(true);

        assertEquals(
            1L,
            countOpenCheckouts(scenario.unitId())
        );

        ExecutorService executor =
            Executors.newFixedThreadPool(2);

        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);

        try {

            // Worker 1: return the device.
            Future<Void> returnFuture = submitTogether(
                executor,
                ready,
                start,
                () -> {

                    reservationService.returnReservation(
                        scenario.firstReservationId()
                    );

                    return null;
                }
            );

            // Worker 2: attempt new checkout.
            Future<Boolean> checkoutFuture = submitTogether(
                executor,
                ready,
                start,
                () -> attemptCheckout(
                    scenario.secondReservationId()
                )
            );

            releaseWorkers(ready, start);

            // Both independent transactions finish.
            returnFuture.get(25, TimeUnit.SECONDS);

            boolean checkoutSucceeded =
                checkoutFuture.get(25, TimeUnit.SECONDS);

            Reservation returnedReservation =
                reservationRepository
                    .findById(scenario.firstReservationId())
                    .orElseThrow();

            assertEquals(
                Reservation.Status.RETURNED,
                returnedReservation.getStatus()
            );

            // At most one student may currently
            // hold the physical unit.
            assertTrue(
                countOpenCheckouts(scenario.unitId()) <= 1,
                "Duplicate physical custody is forbidden."
            );

            // If checkout lost the race, retry only
            // after the return transaction committed.
            if (!checkoutSucceeded) {

                reservationService.checkOutReservation(
                    scenario.secondReservationId()
                );
            }

            Reservation secondSaved =
                reservationRepository
                    .findById(scenario.secondReservationId())
                    .orElseThrow();

            assertEquals(
                Reservation.Status.CHECKED_OUT,
                secondSaved.getStatus()
            );

            assertEquals(
                1L,
                countOpenCheckouts(scenario.unitId())
            );

        } finally {

            start.countDown();
            executor.shutdownNow();
        }
    }

    @Test
    void concurrentApprovalsForDifferentUnitsRespectEquipmentStock()
            throws Exception {

        ApprovalScenario scenario = createApprovalScenario();
        ExecutorService executor = Executors.newFixedThreadPool(3);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch equipmentLockAcquired = new CountDownLatch(1);
        CountDownLatch releaseEquipmentLock = new CountDownLatch(1);

        try {
            Future<Void> lockHolder = executor.submit(() ->
                new TransactionTemplate(transactionManager).execute(status -> {
                    equipmentRepository.findByIdForUpdate(
                        scenario.equipmentId()
                    ).orElseThrow();
                    equipmentLockAcquired.countDown();

                    try {
                        if (!releaseEquipmentLock.await(
                                10,
                                TimeUnit.SECONDS)) {
                            throw new IllegalStateException(
                                "Equipment lock release timed out."
                            );
                        }
                    } catch (InterruptedException exception) {
                        Thread.currentThread().interrupt();
                        throw new IllegalStateException(exception);
                    }

                    return null;
                })
            );

            assertTrue(
                equipmentLockAcquired.await(10, TimeUnit.SECONDS),
                "The equipment row must be locked before approvals start."
            );

            Future<Boolean> first = submitTogether(
                executor,
                ready,
                start,
                () -> attemptApproval(
                    scenario.firstReservationId(),
                    scenario.firstUnitId()
                )
            );
            Future<Boolean> second = submitTogether(
                executor,
                ready,
                start,
                () -> attemptApproval(
                    scenario.secondReservationId(),
                    scenario.secondUnitId()
                )
            );

            releaseWorkers(ready, start);

            Thread.sleep(250);
            assertFalse(
                first.isDone() || second.isDone(),
                "Approvals must wait for the equipment-level lock."
            );

            releaseEquipmentLock.countDown();
            lockHolder.get(10, TimeUnit.SECONDS);

            assertTrue(first.get(25, TimeUnit.SECONDS));
            assertTrue(second.get(25, TimeUnit.SECONDS));

            Reservation firstSaved = reservationRepository
                .findById(scenario.firstReservationId())
                .orElseThrow();
            Reservation secondSaved = reservationRepository
                .findById(scenario.secondReservationId())
                .orElseThrow();

            long approvedReservations = List.of(firstSaved, secondSaved)
                .stream()
                .filter(reservation -> reservation.getStatus()
                    == Reservation.Status.APPROVED)
                .count();

            assertEquals(2L, approvedReservations);
            assertTrue(
                approvedReservations <= scenario.totalUnits(),
                "Approved reservations must not exceed equipment stock."
            );

            assertEquals(Reservation.Status.APPROVED, firstSaved.getStatus());
            assertEquals(Reservation.Status.APPROVED, secondSaved.getStatus());
            assertNotEquals(
                firstSaved.getEquipmentUnit().getId(),
                secondSaved.getEquipmentUnit().getId()
            );
        } finally {
            releaseEquipmentLock.countDown();
            start.countDown();
            executor.shutdownNow();
        }
    }
}
