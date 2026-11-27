
package com.labzimmet.service;

import com.labzimmet.entity.Equipment;
import com.labzimmet.repository.EquipmentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;

@Service
public class EquipmentPhotoService {

    private final EquipmentRepository equipmentRepository;
    private final ImageStorageService storage;

    public EquipmentPhotoService(
            EquipmentRepository equipmentRepository,
            ImageStorageService storage) {

        this.equipmentRepository = equipmentRepository;
        this.storage = storage;
    }

    @Transactional
    public String updatePhoto(
            Long equipmentId,
            MultipartFile file) {

        if (equipmentId == null) {
            throw new IllegalArgumentException(
                "Ekipman numarası zorunludur."
            );
        }

        Equipment equipment = equipmentRepository
            .findByIdForUpdate(equipmentId)
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "Ekipman bulunamadı."
                )
            );

        String oldFilename =
            equipment.getImageFilename();

        String newFilename =
            storage.save(file);

        // Clean files according to transaction result.
        TransactionSynchronizationManager
            .registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCompletion(int status) {

                        if (status ==
                                TransactionSynchronization
                                    .STATUS_COMMITTED) {

                            storage.deleteQuietly(oldFilename);

                        } else {

                            storage.deleteQuietly(newFilename);
                        }
                    }
                }
            );

        equipment.setImageFilename(newFilename);

        equipmentRepository.saveAndFlush(equipment);

        return newFilename;
    }
}
