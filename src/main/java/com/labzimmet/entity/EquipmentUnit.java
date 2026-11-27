
package com.labzimmet.entity;

import jakarta.persistence.*;
import java.util.Locale;

@Entity
@Table(name = "equipment_units")
public class EquipmentUnit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
        name = "inventory_code",
        nullable = false,
        unique = true,
        length = 80
    )
    private String inventoryCode;

    @ManyToOne(
        fetch = FetchType.LAZY,
        optional = false
    )
    @JoinColumn(
        name = "equipment_id",
        nullable = false
    )
    private Equipment equipment;

    protected EquipmentUnit() {
    }

    public EquipmentUnit(
            String inventoryCode,
            Equipment equipment) {

        if (inventoryCode == null ||
                inventoryCode.isBlank()) {
            throw new IllegalArgumentException(
                "Envanter kodu boş olamaz."
            );
        }

        if (equipment == null) {
            throw new IllegalArgumentException(
                "Ekipman seçilmelidir."
            );
        }

        String normalizedCode =
            inventoryCode.trim().toUpperCase(Locale.ROOT);

        if (normalizedCode.length() > 80) {
            throw new IllegalArgumentException(
                "Envanter kodu en fazla 80 karakter olabilir."
            );
        }

        this.inventoryCode = normalizedCode;
        this.equipment = equipment;
    }

    public Long getId() {
        return id;
    }

    public String getInventoryCode() {
        return inventoryCode;
    }

    public Equipment getEquipment() {
        return equipment;
    }
}
