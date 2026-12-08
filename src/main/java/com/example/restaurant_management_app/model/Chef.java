package com.example.restaurant_management_app.model;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "chefs")
public class Chef extends Staff {
    @NotBlank(message = "Chef must have specialization!")
    @Size(min = 3, max = 50, message = "Specialization must contain between 3 and 50 characters!")
    @Pattern(regexp = "^[a-zA-ZăâîșțĂÂÎȘȚäöüßÄÖÜ\\s-]+$", message = "Specialization cannot contain numbers or special characters!")
    private String specialization;

    public Chef( String name, String specialization) {
        super(name);
        this.specialization = specialization;
    }

    public Chef() {}

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }
}
