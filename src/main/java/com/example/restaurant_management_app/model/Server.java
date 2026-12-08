package com.example.restaurant_management_app.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "servers")
public class Server extends Staff {
    @NotBlank(message = "Must enter a valid designation of server!")
    @Size(min = 3, max = 50, message = "Designation must contain between 3 and 50 characters!")
    @Pattern(regexp = "^[a-zA-ZăâîșțĂÂÎȘȚäöüßÄÖÜ\\s-]+$", message = "Name cannot contain numbers or special characters!")
    private String designation;

    public Server( String name, String designation) {
        super( name);
        this.designation=designation;
    }

    public Server(){}

    public String getDesignation() {
        return designation;
    }

    public void setDesignation(String designation) {
        this.designation = designation;
    }
}
