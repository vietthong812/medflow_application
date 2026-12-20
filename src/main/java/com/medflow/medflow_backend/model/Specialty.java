package com.medflow.medflow_backend.model;

import com.medflow.medflow_backend.exception.BusinessValidationException;

import java.util.Objects;

public class Specialty implements Identifiable<Long> {
    private Long id;
    private String code;
    private String name;
    private String description;
    private boolean active;

    public Specialty(Long id, String code, String name, String description, boolean active) {
        this.id = id;
        setCode(code);
        setName(name);
        setDescription(description);
        setActive(active);
    }

    public Long getId() {
        return id;
    }


    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        if (validateCode(code)) {
            this.code = code.trim().toUpperCase();
        }
        else {
            throw new BusinessValidationException("Invalid code.");
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (validateName(name)) {
            this.name = name.trim();
        }
        else {
            throw new BusinessValidationException("Invalid name.");
        }
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    private boolean validateCode(String code) {
        return code != null && !code.isEmpty();
    }
    private boolean validateName(String name) {
        return name != null && !name.isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Specialty specialty)) return false;
        return Objects.equals(id, specialty.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Specialty{" +
                "id=" + id +
                ", code='" + code + '\'' +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", active=" + active +
                '}';
    }
}
