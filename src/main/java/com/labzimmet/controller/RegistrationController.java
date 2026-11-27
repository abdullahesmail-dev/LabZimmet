
package com.labzimmet.controller;

import com.labzimmet.service.UserService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RegistrationController {

    private final UserService userService;

    public RegistrationController(
            UserService userService) {

        this.userService = userService;
    }

    @PostMapping("/register")
    public String registerStudent(

            @RequestParam("fullName")
            String fullName,

            @RequestParam("email")
            String email,

            @RequestParam("password")
            String password,

            RedirectAttributes redirectAttributes) {

        try {

            // Register a new student in H2.
            // UserService validates the input and
            // hashes the password using BCrypt.

            userService.registerStudent(
                fullName,
                email,
                password
            );

            redirectAttributes.addFlashAttribute(
                "lzRegisterSuccess",
                "Hesabınız başarıyla oluşturuldu."
            );

            return "redirect:/ekipmanlar?registered";

        } catch (IllegalArgumentException exception) {

            redirectAttributes.addFlashAttribute(
                "lzRegisterError",
                exception.getMessage()
            );

            return "redirect:/ekipmanlar?registerError";

        } catch (DataIntegrityViolationException exception) {

            redirectAttributes.addFlashAttribute(
                "lzRegisterError",
                "Bu e-posta zaten kayıtlı."
            );

            return "redirect:/ekipmanlar?registerError";
        }
    }
}
