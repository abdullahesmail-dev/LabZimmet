
package com.labzimmet.controller;

import com.labzimmet.entity.AppUser;
import com.labzimmet.repository.AppUserRepository;
import com.labzimmet.service.ReservationService;

import java.time.LocalDate;

import jakarta.servlet.http.HttpSession;

import org.springframework.http.HttpStatus;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ReservationRequestController {

    public static final String LOGIN_REDIRECT_SESSION_ATTRIBUTE =
        "reservationLoginRedirect";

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
            RedirectAttributes redirectAttributes,
            HttpSession session) {

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                authentication instanceof AnonymousAuthenticationToken) {

            String resumeUrl = "/ekipmanlar?resumeReservation"
                + "&equipmentId=" + equipmentId
                + "&startDate=" + startDate
                + "&endDate=" + endDate;

            session.setAttribute(
                LOGIN_REDIRECT_SESSION_ATTRIBUTE,
                resumeUrl
            );

            return "redirect:" + resumeUrl;
        }

        boolean isStudent = authentication.getAuthorities().stream()
            .anyMatch(authority ->
                "ROLE_STUDENT".equals(authority.getAuthority())
            );

        if (!isStudent) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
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

            if (student.getRole() != AppUser.Role.STUDENT) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN);
            }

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

