
package com.labzimmet.controller;

import com.labzimmet.repository.EquipmentRepository;
import com.labzimmet.repository.EquipmentUnitRepository;
import com.labzimmet.entity.Reservation;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Controller
public class EquipmentController {

    public record EquipmentAvailability(
        long availableCount,
        long totalCount
    ) {}

    private final EquipmentRepository equipmentRepository;
    private final EquipmentUnitRepository equipmentUnitRepository;

    public EquipmentController(
            EquipmentRepository equipmentRepository,
            EquipmentUnitRepository equipmentUnitRepository) {

        this.equipmentRepository = equipmentRepository;
        this.equipmentUnitRepository = equipmentUnitRepository;
    }

    @GetMapping("/ekipmanlar")
    public String showEquipment(Model model) {

        // Read equipment from the H2 database.
        // Sort alphabetically by equipment name.
        var equipmentList = equipmentRepository.findAll(
            Sort.by(Sort.Direction.ASC, "name")
        );

        Map<Long, EquipmentAvailability> availabilityByEquipmentId =
            new HashMap<>();

        if (!equipmentList.isEmpty()) {
            var equipmentIds = equipmentList.stream()
                .map(equipment -> equipment.getId())
                .toList();

            Map<Long, Long> totalUnitsByEquipmentId = new HashMap<>();
            equipmentUnitRepository.countUnitsByEquipmentIds(equipmentIds)
                .forEach(row -> totalUnitsByEquipmentId.put(
                    (Long) row[0],
                    (Long) row[1]
                ));

            equipmentUnitRepository.findAvailableUnitCounts(
                    equipmentIds,
                    LocalDate.now(),
                    Reservation.Status.APPROVED,
                    Reservation.Status.CHECKED_OUT
                )
                .forEach(row -> availabilityByEquipmentId.put(
                    (Long) row[0],
                    new EquipmentAvailability(
                        (Long) row[1],
                        totalUnitsByEquipmentId.getOrDefault((Long) row[0], 0L)
                    )
                ));

            equipmentList.forEach(equipment ->
                availabilityByEquipmentId.computeIfAbsent(
                    equipment.getId(),
                    id -> new EquipmentAvailability(
                        0,
                        totalUnitsByEquipmentId.getOrDefault(id, 0L)
                    )
                )
            );
        }

        // Make the data available to Thymeleaf.
        model.addAttribute("equipmentList", equipmentList);
        model.addAttribute(
            "availabilityByEquipmentId",
            availabilityByEquipmentId
        );

        // Keep the existing page and its design.
        return "equipment";
    }
}
