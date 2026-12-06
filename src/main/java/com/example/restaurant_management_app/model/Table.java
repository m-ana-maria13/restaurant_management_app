package com.example.restaurant_management_app.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;


@Entity
@jakarta.persistence.Table(name = "restaurant_tables")
public class Table {


    public enum Status{
        FREE, OCCUPIED
    }
   // private static int counter=1;
    @Id
    private String id;

    @OneToMany(mappedBy = "table", fetch = FetchType.EAGER)
    @JsonIgnore // Oprește bucla infinită când Jackson scrie în tables.json
    private List<Order> orders;

    @Enumerated(EnumType.STRING)
    private Status occupiedStatus;

    @Positive(message = "Must enter a valid number of places!")
    private int numberPeople;

    public Table( List<Order> orders, int numberPeople) {
     //   this.id = String.valueOf(counter);
     //   counter++;
        this.id = String.valueOf(new Random().nextInt(100000) + 1);
        this.orders = orders;
        this.occupiedStatus = Status.FREE;
        this.numberPeople = numberPeople;
    }


    public Table(){
        this.orders=new ArrayList<>();
        this.occupiedStatus = Status.FREE;
    }



    public void addOrders(Order order) {
        if(order==null){
            throw new IllegalArgumentException("Cannot find order!");
        }

        if(this.orders==null){
            this.orders=new ArrayList<>();
        }

        this.orders.add(order);
    }



    public int getNumberPeople() {
        return numberPeople;
    }



    public void setNumberPeople(int numberPeople) {
        this.numberPeople = numberPeople;
    }


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public List<Order> getOrders() {
        return orders;
    }

    public void setOrders(List<Order> orders) {
        this.orders = orders;
    }

    public Status getOccupiedStatus() {
        return occupiedStatus;
    }

    public void setOccupiedStatus(Status occupiedStatus) {
        this.occupiedStatus = occupiedStatus;
    }
}
