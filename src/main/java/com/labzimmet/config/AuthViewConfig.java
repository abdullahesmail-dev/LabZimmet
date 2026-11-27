
package com.labzimmet.config;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.csrf.CsrfToken;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class AuthViewConfig {

    @ModelAttribute
    public void addAuthInfo(
            Model model,
            HttpServletRequest request) {

        // Prepare CSRF token before Thymeleaf renders HTML.
        Object csrfAttribute = request.getAttribute(
            CsrfToken.class.getName()
        );

        if (csrfAttribute instanceof CsrfToken csrfToken) {
            csrfToken.getToken();
        }

        // Read the current Spring Security authentication.
        Authentication authentication =
            SecurityContextHolder.getContext()
                .getAuthentication();

        // Check whether the user is signed in.
        boolean signedIn =
            authentication != null
            && authentication.isAuthenticated()
            && !(authentication instanceof
                 AnonymousAuthenticationToken);

        // Make authentication status available to Thymeleaf.
        model.addAttribute("lzSignedIn", signedIn);

        // Safely retrieve the authenticated user's email.
        String userEmail = "";

        if (authentication != null && signedIn) {
            userEmail = authentication.getName();
        }

        model.addAttribute("lzUserEmail", userEmail);
    }
}
