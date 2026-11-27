
package com.labzimmet.controller;

import com.labzimmet.entity.EquipmentUnit;
import com.labzimmet.entity.Reservation;
import com.labzimmet.repository.EquipmentUnitRepository;
import com.labzimmet.repository.ReservationRepository;
import com.labzimmet.service.ReservationService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;

import java.util.ArrayList;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
public class AdminPageController {

    private final ReservationRepository reservationRepository;
    private final EquipmentUnitRepository equipmentUnitRepository;
    private final ReservationService reservationService;

    public AdminPageController(
            ReservationRepository reservationRepository,
            EquipmentUnitRepository equipmentUnitRepository,
            ReservationService reservationService) {

        this.reservationRepository = reservationRepository;
        this.equipmentUnitRepository = equipmentUnitRepository;
        this.reservationService = reservationService;
    }

    @GetMapping("/yonetim")
    public String adminPage(Model model) {

        // Pending reservation requests
        var pendingReservations = reservationRepository
            .findByStatusOrderByCreatedAtAsc(
                Reservation.Status.PENDING
            );

        // Physical equipment units
        Map<Long, List<EquipmentUnit>> unitsByEquipmentId =
            new LinkedHashMap<>();

        for (Reservation reservation : pendingReservations) {

            Long equipmentId = reservation
                .getEquipment()
                .getId();

            if (!unitsByEquipmentId.containsKey(equipmentId)) {

                unitsByEquipmentId.put(
                    equipmentId,
                    equipmentUnitRepository
                        .findByEquipment_IdOrderByInventoryCodeAsc(
                            equipmentId
                        )
                );
            }
        }

        // Processed reservation history
        List<Reservation> processedReservations =
            new ArrayList<>();

        for (Reservation.Status status : List.of(
                Reservation.Status.APPROVED,
                Reservation.Status.REJECTED,
                Reservation.Status.CHECKED_OUT,
                Reservation.Status.RETURNED,
                Reservation.Status.CANCELLED)) {

            processedReservations.addAll(
                reservationRepository
                    .findByStatusOrderByCreatedAtAsc(status)
            );
        }

        // Newest reservations first
  
processedReservations.sort(
    (first, second) ->
        second.getCreatedAt().compareTo(
            first.getCreatedAt()
        )
);


        model.addAttribute(
            "pendingReservations",
            pendingReservations
        );

        model.addAttribute(
            "processedReservations",
            processedReservations
        );

        model.addAttribute(
            "equipmentUnitsByEquipmentId",
            unitsByEquipmentId
        );
// Bugünün tarihini rezervasyon ekranına gönder.
model.addAttribute("today", LocalDate.now());

// =========================================
// ACTIVE EQUIPMENT LOANS
// =========================================

// Get physical devices that are still with students.
LocalDate loanToday = LocalDate.now();

List<Reservation> activeLoans = reservationRepository
    .findByStatusOrderByCreatedAtAsc(
        Reservation.Status.CHECKED_OUT
    );

// Count devices overdue for return.
long overdueLoanCount = activeLoans.stream()
    .filter(loan -> loan.getEndDate().isBefore(loanToday))
    .count();

// Make data available to admin.html.
model.addAttribute("activeLoans", activeLoans);
model.addAttribute("loanToday", loanToday);
model.addAttribute("overdueLoanCount", overdueLoanCount);

        return "admin";
    }

    // Approve reservation
    @PostMapping(
        "/yonetim/rezervasyonlar/{reservationId}/onayla"
    )
    public String approveReservation(
            @PathVariable Long reservationId,
            @RequestParam Long equipmentUnitId,
            RedirectAttributes redirectAttributes) {

        try {

            reservationService.approveReservation(
                reservationId,
                equipmentUnitId
            );

            redirectAttributes.addFlashAttribute(
                "adminSuccess",
                "Rezervasyon talebi onaylandı."
            );

        } catch (IllegalArgumentException |
                 IllegalStateException exception) {

            redirectAttributes.addFlashAttribute(
                "adminError",
                exception.getMessage()
            );
        }

        return "redirect:/yonetim";
    }

    // Reject reservation
    @PostMapping(
        "/yonetim/rezervasyonlar/{reservationId}/reddet"
    )
    public String rejectReservation(
            @PathVariable Long reservationId,
            RedirectAttributes redirectAttributes) {

        try {

            reservationService.rejectReservation(
                reservationId
            );

            redirectAttributes.addFlashAttribute(
                "adminSuccess",
                "Rezervasyon talebi reddedildi."
            );

        } catch (IllegalArgumentException |
                 IllegalStateException exception) {

            redirectAttributes.addFlashAttribute(
                "adminError",
                exception.getMessage()
            );
        }

        return "redirect:/yonetim";
    }

    // Confirm physical equipment handover
    @PostMapping(
        "/yonetim/rezervasyonlar/{reservationId}/teslim-et"
    )
    public String checkOutReservation(
            @PathVariable Long reservationId,
            RedirectAttributes redirectAttributes) {

        try {

            reservationService.checkOutReservation(
                reservationId
            );

            redirectAttributes.addFlashAttribute(
                "adminSuccess",
                "Cihaz öğrenciye teslim edildi."
            );

        } catch (IllegalArgumentException |
                 IllegalStateException exception) {

            redirectAttributes.addFlashAttribute(
                "adminError",
                exception.getMessage()
            );
        }

        return "redirect:/yonetim";
    }

    // Confirm physical equipment return
    @PostMapping(
        "/yonetim/rezervasyonlar/{reservationId}/iade-al"
    )
    public String returnReservation(
            @PathVariable Long reservationId,
            RedirectAttributes redirectAttributes) {

        try {

            reservationService.returnReservation(
                reservationId
            );

            redirectAttributes.addFlashAttribute(
                "adminSuccess",
                "Cihaz iade alındı."
            );

        } catch (IllegalArgumentException |
                 IllegalStateException exception) {

            redirectAttributes.addFlashAttribute(
                "adminError",
                exception.getMessage()
            );
        }

        return "redirect:/yonetim";
    }
}
