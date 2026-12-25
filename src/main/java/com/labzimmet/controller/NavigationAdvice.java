package com.labzimmet.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Controls navigation visibility only. URL permissions stay in Spring Security. */
@ControllerAdvice(assignableTypes = {HomeController.class, EquipmentController.class})
public class NavigationAdvice {

    @ModelAttribute("lzAdminMenuVisible")
    public boolean showAdminMenu(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        return authentication.getAuthorities().stream().anyMatch(granted ->
            "ROLE_ADMIN".equals(granted.getAuthority()) || "ADMIN".equals(granted.getAuthority()));
    }
}
