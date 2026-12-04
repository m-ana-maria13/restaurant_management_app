package com.example.restaurant_management_app.config;

import com.example.restaurant_management_app.model.*;
import com.example.restaurant_management_app.repository.IRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;

@Component
public class MemoryDataInitializer implements CommandLineRunner {

    private final IRepository<Chef> chefRepository;
    private final IRepository<Server> serverRepository;
    private final IRepository<Table> tableRepository;
    private final IRepository<MenuItem> menuRepository;
    private final IRepository<Customer> customerRepository;
    private final IRepository<Order> orderRepository;
    private final IRepository<Bill> billRepository;

    public MemoryDataInitializer(
            @Qualifier("memoryChefRepo") IRepository<Chef> chefRepository,
            @Qualifier("memoryServerRepo") IRepository<Server> serverRepository,
            @Qualifier("memoryTableRepo") IRepository<Table> tableRepository,
            @Qualifier("memoryMenuRepo") IRepository<MenuItem> menuRepository,
            @Qualifier("memoryCustomerRepo") IRepository<Customer> customerRepository,
            @Qualifier("memoryOrderRepo") IRepository<Order> orderRepository,
            @Qualifier("memoryBillRepo") IRepository<Bill> billRepository) {
        this.chefRepository = chefRepository;
        this.serverRepository = serverRepository;
        this.tableRepository = tableRepository;
        this.menuRepository = menuRepository;
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
        this.billRepository = billRepository;
    }

    @Override
    public void run(String... args) {
        // CHEFS
        Chef c1 = new Chef("Gordon Ramsay", "Grill");
        Chef c2 = new Chef("Massimo Bottura", "Italian");
        Chef c3 = new Chef("Elena Arzak", "Gastronomy");
        Chef c4 = new Chef("Nobu Matsuhisa", "Seafood");
        Chef c5 = new Chef("Dominique Crenn", "Desserts");
        Chef c6 = new Chef("Yotam Ottolenghi", "Salads");
        Chef c7 = new Chef("Heston Blumenthal", "Molecular");
        Chef c8 = new Chef("Clare Smyth", "Fine Dining");
        Chef c9 = new Chef("Andrei Popescu", "Traditional");
        Chef c10 = new Chef("Maria Ionescu", "Soups");

        c1.setStatus(Staff.Status.BUSY);
        c2.setStatus(Staff.Status.BUSY);
        c3.setStatus(Staff.Status.BUSY);

        new ArrayList<>(Arrays.asList(c1, c2, c3, c4, c5, c6, c7, c8, c9, c10)).forEach(chefRepository::save);

        // SERVERS
        Server s1 = new Server("Alexandru Marin", "Head Waiter");
        Server s2 = new Server("Ioana Dumitru", "Senior Server");
        Server s3 = new Server("Mihai Radu", "Waiter");
        Server s4 = new Server("Bianca Stan", "Waitress");
        Server s5 = new Server("Cristian Gheorghe", "Sommelier");
        Server s6 = new Server("Daria Vasile", "Waitress");
        Server s7 = new Server("Stefan Moldovan", "Bar");
        Server s8 = new Server("Laura Munteanu", "Senior Server");
        Server s9 = new Server("Vlad Stoica", "Junior Waiter");
        Server s10 = new Server("Ana Dobre", "Hostess");

        s1.setStatus(Staff.Status.BUSY);
        s2.setStatus(Staff.Status.BUSY);
        s4.setStatus(Staff.Status.BUSY);

        new ArrayList<>(Arrays.asList(s1, s2, s3, s4, s5, s6, s7, s8, s9, s10)).forEach(serverRepository::save);

        // TABLES
        Table t1 = new Table(new ArrayList<>(), 2);
        Table t2 = new Table(new ArrayList<>(), 2);
        Table t3 = new Table(new ArrayList<>(), 4);
        Table t4 = new Table(new ArrayList<>(), 4);
        Table t5 = new Table(new ArrayList<>(), 4);
        Table t6 = new Table(new ArrayList<>(), 6);
        Table t7 = new Table(new ArrayList<>(), 6);
        Table t8 = new Table(new ArrayList<>(), 8);
        Table t9 = new Table(new ArrayList<>(), 2);
        Table t10 = new Table(new ArrayList<>(), 10);

        t1.setOccupiedStatus(Table.Status.OCCUPIED);
        t3.setOccupiedStatus(Table.Status.OCCUPIED);
        t7.setOccupiedStatus(Table.Status.OCCUPIED);

        // MENU ITEMS
        MenuItem m1 = new MenuItem("Pizza Margherita", 35.0);
        MenuItem m2 = new MenuItem("Pasta Carbonara", 40.0);
        MenuItem m3 = new MenuItem("Ribeye Steak", 100.0);
        MenuItem m4 = new MenuItem("Caesar Salad", 30.0);
        MenuItem m5 = new MenuItem("Grilled Salmon", 70.0);
        MenuItem m6 = new MenuItem("Mushroom Risotto", 45.0);
        MenuItem m7 = new MenuItem("Tomato Soup", 25.0);
        MenuItem m8 = new MenuItem("Tiramisu", 30.0);
        MenuItem m9 = new MenuItem("Cheesecake", 30.0);
        MenuItem m10 = new MenuItem("Fresh Lemonade", 15.0);

        new ArrayList<>(Arrays.asList(m1, m2, m3, m4, m5, m6, m7, m8, m9, m10)).forEach(menuRepository::save);

        // CUSTOMERS
        Customer cu1 = new Customer("George Enescu", new ArrayList<>(), 10.0);
        Customer cu2 = new Customer("Simona Halep", new ArrayList<>(), 20.0);
        Customer cu3 = new Customer("David Popovici", new ArrayList<>(), 10.0);
        Customer cu4 = new Customer("Irina Rimes", new ArrayList<>(), 0.0);
        Customer cu5 = new Customer("Tudor Chirila", new ArrayList<>(), 0.0);
        Customer cu6 = new Customer("Cristina Neagu", new ArrayList<>(), 10.0);
        Customer cu7 = new Customer("Mircea Cartarescu", new ArrayList<>(), 0.0);
        Customer cu8 = new Customer("Inna Apostoleanu", new ArrayList<>(), 20.0);
        Customer cu9 = new Customer("Horia Tecau", new ArrayList<>(), 0.0);
        Customer cu10 = new Customer("Andra Maruta", new ArrayList<>(), 25.0);

        // ORDERS
        Order o1 = new Order(cu1.getId(), t1.getId(), false);
        Order o2 = new Order(cu2.getId(), t3.getId(), false);
        Order o3 = new Order(cu3.getId(), null, true);
        Order o4 = new Order(cu4.getId(), t4.getId(), false); o4.setStatus(Order.Status.CLOSED);
        Order o5 = new Order(cu5.getId(), t6.getId(), false); o5.setStatus(Order.Status.CLOSED);
        Order o6 = new Order(cu6.getId(), t7.getId(), false);
        Order o7 = new Order(cu7.getId(), null, true); o7.setStatus(Order.Status.CLOSED);
        Order o8 = new Order(cu8.getId(), t8.getId(), false); o8.setStatus(Order.Status.CLOSED);
        Order o9 = new Order(cu9.getId(), t9.getId(), false); o9.setStatus(Order.Status.CLOSED);
        Order o10 = new Order(cu10.getId(), t10.getId(), false); o10.setStatus(Order.Status.CLOSED);

        // ORDER LINES
        o1.setOrderLines(new ArrayList<>(Arrays.asList(
                new OrderLine(m1.getId(), 2, o1.getId()),
                new OrderLine(m10.getId(), 2, o1.getId())
        )));
        o2.setOrderLines(new ArrayList<>(Arrays.asList(new OrderLine(m3.getId(), 1, o2.getId()))));
        o3.setOrderLines(new ArrayList<>(Arrays.asList(new OrderLine(m2.getId(), 2, o3.getId()))));
        o4.setOrderLines(new ArrayList<>(Arrays.asList(
                new OrderLine(m5.getId(), 1, o4.getId()),
                new OrderLine(m8.getId(), 1, o4.getId())
        )));
        o5.setOrderLines(new ArrayList<>(Arrays.asList(new OrderLine(m6.getId(), 2, o5.getId()))));
        o6.setOrderLines(new ArrayList<>(Arrays.asList(new OrderLine(m4.getId(), 2, o6.getId()))));
        o7.setOrderLines(new ArrayList<>(Arrays.asList(new OrderLine(m7.getId(), 2, o7.getId()))));
        o8.setOrderLines(new ArrayList<>(Arrays.asList(new OrderLine(m9.getId(), 3, o8.getId()))));
        o9.setOrderLines(new ArrayList<>(Arrays.asList(new OrderLine(m1.getId(), 1, o9.getId()))));
        o10.setOrderLines(new ArrayList<>(Arrays.asList(new OrderLine(m3.getId(), 2, o10.getId()))));

        // ORDER ASSIGNMENTS
        o1.setAssignments(new ArrayList<>(Arrays.asList(
                new OrderAssignment(o1.getId(), c1.getId()),
                new OrderAssignment(o1.getId(), s1.getId())
        )));
        o2.setAssignments(new ArrayList<>(Arrays.asList(
                new OrderAssignment(o2.getId(), c2.getId()),
                new OrderAssignment(o2.getId(), s2.getId())
        )));
        o3.setAssignments(new ArrayList<>(Arrays.asList(new OrderAssignment(o3.getId(), c3.getId()))));
        o4.setAssignments(new ArrayList<>(Arrays.asList(new OrderAssignment(o4.getId(), s3.getId()))));
        o5.setAssignments(new ArrayList<>(Arrays.asList(new OrderAssignment(o5.getId(), c4.getId()))));
        o6.setAssignments(new ArrayList<>(Arrays.asList(new OrderAssignment(o6.getId(), s4.getId()))));
        o7.setAssignments(new ArrayList<>(Arrays.asList(new OrderAssignment(o7.getId(), c5.getId()))));
        o8.setAssignments(new ArrayList<>(Arrays.asList(new OrderAssignment(o8.getId(), s5.getId()))));
        o9.setAssignments(new ArrayList<>(Arrays.asList(new OrderAssignment(o9.getId(), c6.getId()))));
        o10.setAssignments(new ArrayList<>(Arrays.asList(new OrderAssignment(o10.getId(), s6.getId()))));

        // Adăugăm comenzile și în listele clienților și meselor
        cu1.addOrders(o1); cu2.addOrders(o2); cu3.addOrders(o3); cu4.addOrders(o4); cu5.addOrders(o5);
        cu6.addOrders(o6); cu7.addOrders(o7); cu8.addOrders(o8); cu9.addOrders(o9); cu10.addOrders(o10);

        t1.addOrders(o1); t3.addOrders(o2); t4.addOrders(o4); t6.addOrders(o5);
        t7.addOrders(o6); t8.addOrders(o8); t9.addOrders(o9); t10.addOrders(o10);

        new ArrayList<>(Arrays.asList(cu1, cu2, cu3, cu4, cu5, cu6, cu7, cu8, cu9, cu10)).forEach(customerRepository::save);
        new ArrayList<>(Arrays.asList(t1, t2, t3, t4, t5, t6, t7, t8, t9, t10)).forEach(tableRepository::save);
        new ArrayList<>(Arrays.asList(o1, o2, o3, o4, o5, o6, o7, o8, o9, o10)).forEach(orderRepository::save);

        // BILLS
        new ArrayList<>(Arrays.asList(
                new Bill(o1.getId(), 90.0),   // 100 - 10%
                new Bill(o2.getId(), 80.0),   // 100 - 20%
                new Bill(o3.getId(), 72.0),   // 80 - 10%
                new Bill(o4.getId(), 100.0),  // 100 - 0%
                new Bill(o5.getId(), 90.0),   // 90 - 0%
                new Bill(o6.getId(), 54.0),   // 60 - 10%
                new Bill(o7.getId(), 50.0),   // 50 - 0%
                new Bill(o8.getId(), 72.0),   // 90 - 20%
                new Bill(o9.getId(), 35.0),   // 35 - 0%
                new Bill(o10.getId(), 150.0)  // 200 - 25%
        )).forEach(billRepository::save);
    }
}