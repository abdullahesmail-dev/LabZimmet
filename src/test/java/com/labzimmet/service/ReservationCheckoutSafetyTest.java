
package com.labzimmet.service;

import com.labzimmet.entity.EquipmentUnit;
import com.labzimmet.entity.Reservation;

import com.labzimmet.repository.AppUserRepository;
import com.labzimmet.repository.EquipmentRepository;
import com.labzimmet.repository.EquipmentUnitRepository;
import com.labzimmet.repository.ReservationRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReservationCheckoutSafetyTest {

    @Mock
    private AppUserRepository userRepository;

    @Mock
    private EquipmentRepository equipmentRepository;

    @Mock
    private EquipmentUnitRepository unitRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private EntityManager entityManager;

    private ReservationService reservationService;

    private static final Long RESERVATION_ID = 88L;
    private static final Long UNIT_ID = 15L;

    @BeforeEach
    void setUp() {

        reservationService = new ReservationService(
            userRepository,
            equipmentRepository,
            unitRepository,
            reservationRepository
        );

        ReflectionTestUtils.setField(
            reservationService,
            "entityManager",
            entityManager
        );
    }

    // Prepare an approved reservation whose pickup
    // period includes today.
    private Reservation prepareApprovedReservation() {

        Reservation reservation = mock(
            Reservation.class
        );

        EquipmentUnit unit = mock(
            EquipmentUnit.class
        );

        when(entityManager.find(
            Reservation.class,
            RESERVATION_ID,
            LockModeType.PESSIMISTIC_WRITE
        )).thenReturn(reservation);

        when(reservation.getStatus())
            .thenReturn(Reservation.Status.APPROVED);

        when(reservation.getStartDate())
            .thenReturn(LocalDate.now().minusDays(1));

        when(reservation.getEndDate())
            .thenReturn(LocalDate.now().plusDays(1));

        when(reservation.getEquipmentUnit())
            .thenReturn(unit);

        when(reservation.getId())
            .thenReturn(RESERVATION_ID);

        when(unit.getId())
            .thenReturn(UNIT_ID);

        when(unitRepository.findByIdForUpdate(UNIT_ID))
            .thenReturn(Optional.of(unit));

        return reservation;
    }

    // ==========================================
    // TEST 1: BLOCK DOUBLE CHECKOUT
    // ==========================================

    @Test
    void shouldRejectCheckoutWhenUnitIsAlreadyOut() {

        Reservation reservation =
            prepareApprovedReservation();

        // The physical unit is still checked out
        // to another student.
        when(reservationRepository.countOtherOpenCheckouts(
            UNIT_ID,
            RESERVATION_ID,
            Reservation.Status.CHECKED_OUT
        )).thenReturn(1L);

        assertThrows(
            IllegalStateException.class,
            () -> reservationService.checkOutReservation(
                RESERVATION_ID
            )
        );

        // The second checkout must never happen.
        verify(reservation, never()).checkOut();

        verify(reservationRepository, never())
            .saveAndFlush(any(Reservation.class));
    }

    // ==========================================
    // TEST 2: ALLOW SAFE CHECKOUT
    // ==========================================

    @Test
    void shouldAllowCheckoutWhenNoOtherOpenLoanExists() {

        Reservation reservation =
            prepareApprovedReservation();

        when(reservationRepository.countOtherOpenCheckouts(
            UNIT_ID,
            RESERVATION_ID,
            Reservation.Status.CHECKED_OUT
        )).thenReturn(0L);

        when(reservationRepository.saveAndFlush(reservation))
            .thenReturn(reservation);

        Reservation result =
            reservationService.checkOutReservation(
                RESERVATION_ID
            );

        assertSame(reservation, result);

        verify(reservation, times(1)).checkOut();

        verify(reservationRepository, times(1))
            .saveAndFlush(reservation);
    }

    // ==========================================
    // TEST 3: REJECT UNAPPROVED RESERVATION
    // ==========================================

    @Test
    void shouldRejectCheckoutForPendingReservation() {

        Reservation reservation = mock(
            Reservation.class
        );

        when(entityManager.find(
            Reservation.class,
            RESERVATION_ID,
            LockModeType.PESSIMISTIC_WRITE
        )).thenReturn(reservation);

        when(reservation.getStatus())
            .thenReturn(Reservation.Status.PENDING);

        assertThrows(
            IllegalStateException.class,
            () -> reservationService.checkOutReservation(
                RESERVATION_ID
            )
        );

        verify(reservation, never()).checkOut();

        verifyNoInteractions(unitRepository);

        verify(reservationRepository, never())
            .saveAndFlush(any(Reservation.class));
    }
}
