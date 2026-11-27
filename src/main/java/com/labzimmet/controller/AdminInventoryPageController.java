
package com.labzimmet.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminInventoryPageController {

    // Equipment inventory page
    @GetMapping("/yonetim/ekipmanlar")
    public String inventoryPage(Model model) {

        model.addAttribute("adminSection", "inventory");
        model.addAttribute("inventoryView", "list");

        return "admin";
    }

    // Create new equipment page
    @GetMapping("/yonetim/ekipmanlar/yeni")
    public String createEquipmentPage(Model model) {

        model.addAttribute("adminSection", "inventory");
        model.addAttribute("inventoryView", "create");

        return "admin";
    }
}
