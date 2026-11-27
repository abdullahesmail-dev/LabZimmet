
package com.labzimmet.controller;

import com.labzimmet.service.StudentReservationService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
public class StudentReservationActionsController {

    private final StudentReservationService reservationService;

    public StudentReservationActionsController(
            StudentReservationService reservationService) {

        this.reservationService = reservationService;
    }

    // =====================================
    // EDIT RESERVATION DATES
    // =====================================

    @PostMapping("/rezervasyonlar/{id}/duzenle")
    public String updateDates(
            @PathVariable Long id,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,

            Authentication authentication,

            RedirectAttributes redirectAttributes) {

        try {

            if (authentication == null) {
                throw new IllegalStateException(
                    "Oturum açmanız gerekiyor."
                );
            }

            reservationService.updatePendingDates(
                id,
                authentication.getName(),
                startDate,
                endDate
            );

            redirectAttributes.addFlashAttribute(
                "reservationSuccess",
                "Rezervasyon tarihleri güncellendi."
            );

        } catch (IllegalArgumentException |
                 IllegalStateException error) {

            redirectAttributes.addFlashAttribute(
                "reservationError",
                error.getMessage()
            );
        }

        return "redirect:/rezervasyonlar";
    }

    // =====================================
    // CANCEL RESERVATION
    // =====================================

    @PostMapping("/rezervasyonlar/{id}/iptal")
    public String cancelReservation(
            @PathVariable Long id,

            Authentication authentication,

            RedirectAttributes redirectAttributes) {

        try {

            if (authentication == null) {
                throw new IllegalStateException(
                    "Oturum açmanız gerekiyor."
                );
            }

            reservationService.cancelPending(
                id,
                authentication.getName()
            );

            redirectAttributes.addFlashAttribute(
                "reservationSuccess",
                "Rezervasyon talebi iptal edildi."
            );

        } catch (IllegalArgumentException |
                 IllegalStateException error) {

            redirectAttributes.addFlashAttribute(
                "reservationError",
                error.getMessage()
            );
        }

        return "redirect:/rezervasyonlar";
    }
}
