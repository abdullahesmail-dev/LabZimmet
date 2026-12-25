package com.labzimmet.service;

import com.labzimmet.entity.Equipment;
import com.labzimmet.entity.Reservation;
import com.labzimmet.repository.EquipmentRepository;
import com.labzimmet.repository.EquipmentUnitRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class EquipmentCatalogService {

    public record EquipmentAvailability(long availableCount, long totalCount) {}

    public record Catalog(List<Equipment> equipmentList,
                          Map<Long, EquipmentAvailability> availabilityByEquipmentId) {
        // Keep catalog order within each group: available, busy, then out of stock.
        public Optional<Equipment> featuredEquipment() {
            return equipmentList.stream()
                .filter(item -> availabilityByEquipmentId.get(item.getId()).availableCount() > 0)
                .findFirst()
                .or(() -> equipmentList.stream()
                    .filter(item -> availabilityByEquipmentId.get(item.getId()).totalCount() > 0)
                    .findFirst())
                .or(() -> equipmentList.stream().findFirst());
        }
    }

    private final EquipmentRepository equipmentRepository;
    private final EquipmentUnitRepository equipmentUnitRepository;

    public EquipmentCatalogService(EquipmentRepository equipmentRepository,
                                   EquipmentUnitRepository equipmentUnitRepository) {
        this.equipmentRepository = equipmentRepository;
        this.equipmentUnitRepository = equipmentUnitRepository;
    }

    @Transactional(readOnly = true)
    public Catalog loadToday() {
        var items = equipmentRepository.findAll(Sort.by(Sort.Direction.ASC, "name"));
        if (items.isEmpty()) {
            return new Catalog(items, Map.of());
        }

        var ids = items.stream().map(item -> item.getId()).toList();
        Map<Long, Long> totals = new HashMap<>();
        equipmentUnitRepository.countUnitsByEquipmentIds(ids)
            .forEach(row -> totals.put((Long) row[0], (Long) row[1]));

        Map<Long, EquipmentAvailability> availability = new HashMap<>();
        equipmentUnitRepository.findAvailableUnitCounts(
                ids, LocalDate.now(), Reservation.Status.APPROVED, Reservation.Status.CHECKED_OUT)
            .forEach(row -> {
                Long id = (Long) row[0];
                availability.put(id, new EquipmentAvailability(
                    (Long) row[1], totals.getOrDefault(id, 0L)));
            });

        // The availability query omits types with no free units.
        ids.forEach(id -> availability.computeIfAbsent(id,
            key -> new EquipmentAvailability(0, totals.getOrDefault(key, 0L))));
        return new Catalog(items, availability);
    }
}
