package com.labzimmet.controller;

import com.labzimmet.service.EquipmentCatalogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final EquipmentCatalogService catalogService;

    public HomeController(EquipmentCatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/")
    public String home(Model model) {
        var catalog = catalogService.loadToday();
        catalog.featuredEquipment().ifPresent(item -> {
            model.addAttribute("featuredEquipment", item);
            model.addAttribute("featuredAvailability",
                catalog.availabilityByEquipmentId().get(item.getId()));
        });
        return "index";
    }
}
