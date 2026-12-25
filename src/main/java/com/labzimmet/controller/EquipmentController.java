package com.labzimmet.controller;

import com.labzimmet.service.EquipmentCatalogService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class EquipmentController {

    private final EquipmentCatalogService catalogService;

    public EquipmentController(EquipmentCatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/ekipmanlar")
    public String showEquipment(Model model) {
        var catalog = catalogService.loadToday();
        model.addAttribute("equipmentList", catalog.equipmentList());
        model.addAttribute("availabilityByEquipmentId", catalog.availabilityByEquipmentId());
        return "equipment";
    }
}
