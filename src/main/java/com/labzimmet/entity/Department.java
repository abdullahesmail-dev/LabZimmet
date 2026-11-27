
package com.labzimmet.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Column;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;

@Entity
@Table(
    name = "departments",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_department_university_name",
            columnNames = {"university_id", "name"}
        )
    }
)
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
        nullable = false,
        length = 160
    )
    private String name;

    @ManyToOne(
        fetch = FetchType.LAZY,
        optional = false
    )
    @JoinColumn(
        name = "university_id",
        nullable = false
    )
    private University university;

    protected Department() {
    }

    public Department(String name, University university) {
        setName(name);
        setUniversity(university);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public University getUniversity() {
        return university;
    }

    public void setName(String name) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                "Bölüm adı boş olamaz."
            );
        }

        this.name = name.trim();
    }

    public void setUniversity(University university) {

        if (university == null) {
            throw new IllegalArgumentException(
                "Üniversite seçilmelidir."
            );
        }

        this.university = university;
    }
}
