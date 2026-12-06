package com.example.restaurant_management_app.model;

import java.util.List;
import java.util.Random;
import java.util.UUID;

import jakarta.persistence.*;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@MappedSuperclass
public abstract class Staff {
    public enum Status{
        FREE, BUSY
    }
    //private static int counter=1;

    @NotBlank(message = "Staff must have valid name!")
    @Size(min = 2, max = 50, message = "Name must contain between 2 and 50 characters!")
    private String name;
    @Id
    private String id;

    @Enumerated(EnumType.STRING)
    private Status status; // neue Eigenschaft

    public Staff( String name) {
       // this.id = String.valueOf(counter);
      //  counter++;
        this.id = String.valueOf(new Random().nextInt(100000) + 1);
        this.name = name;
        this.status=Status.FREE;
    }

    public Staff(){
        this.status=Status.FREE;
    }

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

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}
