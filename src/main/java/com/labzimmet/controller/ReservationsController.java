
package com.labzimmet.controller;

import com.labzimmet.entity.AppUser;
import com.labzimmet.repository.AppUserRepository;
import com.labzimmet.repository.ReservationRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class ReservationsController {

    private final ReservationRepository reservationRepository;
    private final AppUserRepository userRepository;

    public ReservationsController(
            ReservationRepository reservationRepository,
            AppUserRepository userRepository) {

        this.reservationRepository = reservationRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/rezervasyonlar")
    public String showReservations(
            Authentication authentication,
            Model model) {

        if (authentication == null ||
                !authentication.isAuthenticated()) {

            return "redirect:/ekipmanlar";
        }

        String email = authentication.getName();

        // Get the current user from H2.
        AppUser student = userRepository
            .findByEmail(email)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Kullanıcı hesabı bulunamadı."
                )
            );

        // Get only the current user's reservations.
        var reservations = reservationRepository
            .findByStudent_IdOrderByCreatedAtDesc(
                student.getId()
            );

        model.addAttribute(
            "reservations",
            reservations
        );

        // Display the student's real name in navbar.
        model.addAttribute(
            "lzUserFullName",
            student.getFullName()
        );

        return "reservations";
    }
}
