
package com.labzimmet.controller;

import com.labzimmet.service.ReservationService;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminActiveLoansController {

    private final ReservationService reservationService;

    public AdminActiveLoansController(
            ReservationService reservationService) {

        this.reservationService = reservationService;
    }

    // Record the return of a physical device.
    @PostMapping("/yonetim/zimmet/{reservationId}/iade-al")
    public String receiveEquipment(
            @PathVariable Long reservationId,
            RedirectAttributes redirectAttributes) {

        try {

            // Reuse the existing return workflow.
            reservationService.returnReservation(
                reservationId
            );

            redirectAttributes.addFlashAttribute(
                "adminSuccess",
                "Cihazın iadesi başarıyla kaydedildi."
            );

        } catch (IllegalArgumentException |
                 IllegalStateException error) {

            redirectAttributes.addFlashAttribute(
                "adminError",
                error.getMessage()
            );
        }

        return "redirect:/yonetim";
    }
}
