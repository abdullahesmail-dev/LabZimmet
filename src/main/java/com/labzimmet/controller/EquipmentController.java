
package com.labzimmet.controller;

import com.labzimmet.repository.EquipmentRepository;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class EquipmentController {

    private final EquipmentRepository equipmentRepository;

    public EquipmentController(
            EquipmentRepository equipmentRepository) {

        this.equipmentRepository = equipmentRepository;
    }

    @GetMapping("/ekipmanlar")
    public String showEquipment(Model model) {

        // Read equipment from the H2 database.
        // Sort alphabetically by equipment name.
        var equipmentList = equipmentRepository.findAll(
            Sort.by(Sort.Direction.ASC, "name")
        );

        // Make the data available to Thymeleaf.
        model.addAttribute("equipmentList", equipmentList);

        // Keep the existing page and its design.
        return "equipment";
    }
}
