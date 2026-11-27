
package com.labzimmet.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "equipment")
public class Equipment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


@Column(name = "image_filename", length = 80)
private String imageFilename;


    @Column(nullable = false, length = 160)
    private String name;

    @Column(nullable = false, length = 120)
    private String model;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "university_id", nullable = false)
    private University university;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    protected Equipment() {
    }

    public Equipment(
            String name,
            String model,
            University university,
            Department department) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                "Ekipman adı boş olamaz."
            );
        }

        if (model == null || model.isBlank()) {
            throw new IllegalArgumentException(
                "Model boş olamaz."
            );
        }

        if (university == null || department == null) {
            throw new IllegalArgumentException(
                "Üniversite ve bölüm zorunludur."
            );
        }

        this.name = name.trim();
        this.model = model.trim();
        this.university = university;
        this.department = department;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getModel() {
        return model;
    }

    public University getUniversity() {
        return university;
    }

    public Department getDepartment() {
        return department;
    }


public String getImageFilename() {
    return imageFilename;
}

public void setImageFilename(String imageFilename) {
    if (imageFilename != null &&
            !imageFilename.matches(
                "[0-9a-fA-F-]{36}\\.(jpg|png|webp)"
            )) {
        throw new IllegalArgumentException(
            "Geçersiz fotoğraf dosya adı."
        );
    }

    this.imageFilename = imageFilename;
}

public void updateDetails(
        String newName,
        String newModel) {

    if (newName == null || newName.isBlank()) {
        throw new IllegalArgumentException(
            "Ekipman adı boş olamaz."
        );
    }

    if (newModel == null || newModel.isBlank()) {
        throw new IllegalArgumentException(
            "Model boş olamaz."
        );
    }

    String cleanName = newName.trim()
        .replaceAll("\\s+", " ");

    String cleanModel = newModel.trim()
        .replaceAll("\\s+", " ");

    if (cleanName.length() > 160) {
        throw new IllegalArgumentException(
            "Ekipman adı en fazla 160 karakter olabilir."
        );
    }

    if (cleanModel.length() > 120) {
        throw new IllegalArgumentException(
            "Model en fazla 120 karakter olabilir."
        );
    }

    this.name = cleanName;
    this.model = cleanModel;
}

}
