package com.example.restaurant_management_app.model;

import java.util.Random;
import java.util.UUID;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "menuItems")
public class MenuItem {

    //private static int counter=1;
    @Id
    private String id;
    @NotBlank(message = "Must enter valid name!")
    @Size(min = 2, max = 60, message = "Menu item name must be between 2 and 60 characters!")
    @Pattern(regexp = "^[a-zA-ZăâîșțĂÂÎȘȚäöüßÄÖÜ\\s-]+$", message = "Menu item name must contain only letters!")
    private String name;


    @Positive(message = "Price must be greater than 0!")
    private double price;


    public MenuItem( String name, double price) {
       // this.id = String.valueOf(counter);
       // counter++;
        this.id = String.valueOf(new Random().nextInt(100000) + 1);

        this.name = name;
        this.price = price;
    }

    public MenuItem(){}

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}
