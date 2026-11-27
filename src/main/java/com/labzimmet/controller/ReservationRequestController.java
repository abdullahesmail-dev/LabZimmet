
package com.labzimmet.controller;

import com.labzimmet.entity.AppUser;
import com.labzimmet.repository.AppUserRepository;
import com.labzimmet.service.ReservationService;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ReservationRequestController {

    private final ReservationService reservationService;
    private final AppUserRepository userRepository;

    public ReservationRequestController(
            ReservationService reservationService,
            AppUserRepository userRepository) {

        this.reservationService = reservationService;
        this.userRepository = userRepository;
    }

    @PostMapping("/rezervasyonlar")
    public String createReservation(

            @RequestParam("equipmentId")
            Long equipmentId,

            @RequestParam("startDate")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam("endDate")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,

            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        if (authentication == null ||
                !authentication.isAuthenticated()) {

            return "redirect:/ekipmanlar";
        }

        try {

            // Get the authenticated user.
            String email = authentication.getName();

            AppUser student = userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "Öğrenci hesabı bulunamadı."
                    )
                );

            // Save a real reservation in H2.
            reservationService.createPendingReservation(
                student.getId(),
                equipmentId,
                startDate,
                endDate
            );

            redirectAttributes.addFlashAttribute(
                "lzReservationSuccess",
                "Rezervasyon talebiniz oluşturuldu."
            );

            return "redirect:/rezervasyonlar?created";

        } catch (IllegalArgumentException |
                 IllegalStateException exception) {

            redirectAttributes.addFlashAttribute(
                "lzReservationError",
                exception.getMessage()
            );

            return "redirect:/ekipmanlar?bookingError";
        }
    }
}

