package com.example.restaurant_management_app.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "orders")
public class Order {

        public enum Status{
            OPEN, CLOSED
        }
       // private static int counter=1;
        @Id
        private String id;

        @NotBlank(message = "Must enter the id of the customer!")
        private String customerId;

        @ManyToOne
        @JoinColumn(name = "customerId", insertable = false, updatable = false)
        @JsonIgnore
        private Customer customer;

        @NotBlank(message = "Must enter the id of the table!")
        private String tableId;
        @ManyToOne
        @JoinColumn(name = "tableId", insertable = false, updatable = false)
        @JsonIgnore
        private com.example.restaurant_management_app.model.Table table;
        //un domeniu fictiv rezervat oficial (example.com), folosit de Spring Boot ca locțiitor atunci când nu ai un
       // domeniu propriu al unei firme.

        @Enumerated(EnumType.STRING)
        private Status status; //open/closed

        @OneToMany(mappedBy = "order", fetch = FetchType.EAGER,  cascade = CascadeType.ALL, orphanRemoval = true)
        @Valid
        private List<OrderLine> orderLines;

        @OneToMany(mappedBy = "order", fetch = FetchType.EAGER,  cascade = CascadeType.ALL, orphanRemoval = true)
        private List<OrderAssignment> assignments;

        private Boolean takeAway; // daca e takeaway, atunci nu se mai ocupa masa, ! nu se face delivery, vine clientul

        public Order(String customerId, String tableId, boolean takeAway) {
          //  this.id = String.valueOf(counter);
           // counter++;
            this.id = String.valueOf(new Random().nextInt(100000) + 1);
            this.customerId = customerId;
            this.tableId = tableId;
            this.status = Status.OPEN;
            this.takeAway= takeAway;
            this.orderLines = new ArrayList<OrderLine>();
            this.assignments = new ArrayList<OrderAssignment>();

        }

        public Order(){
            this.orderLines = new ArrayList<>();
            this.assignments = new ArrayList<>();
            this.status = Status.OPEN;
        }

        public String getId() {
            return id;
        }

        public void setId(String id) {
            this.id = id;
        }

        public String getCustomerId() {
            return customerId;
        }

        public void setCustomerId(String customerId) {
            this.customerId = customerId;
        }

        public String getTableId() {
            return tableId;
        }

        public void setTableId(String tableId) {
            this.tableId = tableId;
        }

        public Status getStatus() {
            return status;
        }

        public void setStatus(Status status) {
            this.status = status;
        }

        public List<OrderLine> getOrderLines() {
            return orderLines;
        }

        public void setOrderLines(List<OrderLine> orderLines) {
            this.orderLines = orderLines;
        }

        public List<OrderAssignment> getAssignments() {
            return assignments;
        }

        public void setAssignments(List<OrderAssignment> assignments) {
            this.assignments = assignments;
        }

        public Boolean getTakeAway() {
            return takeAway;
        }

        public void setTakeAway(Boolean takeAway) {
            this.takeAway = takeAway;
        }
    }

