package com.example.restaurant_management_app.service;

import com.example.restaurant_management_app.model.*;
import com.example.restaurant_management_app.repository.IRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {
    private final StorageModeService storageModeService;
    private final IRepository<Order> mysqlRepo;
    private final IRepository<Order> fileRepo;
    private final IRepository<Order> memoryRepo;

    private final CustomerService customerService;
    private final TableService tableService;
    private final MenuItemService menuItemService;
    private final StaffService staffService;

    public OrderService(StorageModeService storageModeService,
                        @Qualifier("mysqlOrderRepo") IRepository<Order> mysqlRepo,
                        @Qualifier("fileOrderRepo") IRepository<Order> fileRepo,
                        @Qualifier("memoryOrderRepo") IRepository<Order> memoryRepo,
                        CustomerService customerService,
                        TableService tableService,
                        MenuItemService menuItemService,
                        StaffService staffService) {
        this.storageModeService = storageModeService;
        this.mysqlRepo = mysqlRepo;
        this.fileRepo = fileRepo;
        this.memoryRepo = memoryRepo;
        this.customerService = customerService;
        this.tableService = tableService;
        this.menuItemService = menuItemService;
        this.staffService = staffService;
    }

    private IRepository<Order> currentRepo() {
        String mode = storageModeService.getCurrentMode();
        if ("memory".equals(mode)) return memoryRepo;
        if ("file".equals(mode)) return fileRepo;
        if ("mysql".equals(mode)) return mysqlRepo;
        throw new IllegalStateException("Modul de stocare nu a fost selectat încă!");
    }

    public Order createOrder(String customerId, String tableId, boolean takeAway) {
        if (customerId == null || customerService.getCustomerById(customerId) == null) {
            throw new IllegalArgumentException("Invalid customer!");
        }

        if (!takeAway) {
            if (tableId == null || tableService.getTableById(tableId) == null) {
                throw new IllegalArgumentException("Invalid table!");
            }
            tableService.occupyTable(tableId);
        } else {
            tableId = null;
        }

        Order order = new Order(customerId, tableId, takeAway);

        Customer customer = customerService.getCustomerById(customerId);
        customer.addOrders(order);
        customerService.update(customer);

        if (!takeAway) {
            Table table = tableService.getTableById(tableId);
            table.addOrders(order);
            tableService.update(table);
        }
        return currentRepo().save(order);
    }

    public Order addOrderLine(String orderId, String menuItemId, double quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Invalid quantity!");
        }

        Order order = currentRepo().findById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Invalid Order!");
        }
        if (!Order.Status.OPEN.equals(order.getStatus())) {
            throw new IllegalStateException("Order not opened, cannot add Item!");
        }

        MenuItem menuItem = menuItemService.getById(menuItemId);
        if (menuItem == null) {
            throw new IllegalArgumentException("Invalid Menu Item!");
        }

        if (order.getOrderLines() == null) {
            order.setOrderLines(new ArrayList<>());
        }

        boolean itemExists = false;
        for (OrderLine line : order.getOrderLines()) {
            if (menuItemId.equals(line.getMenuItemId())) {
                line.setQuantity(quantity);
                itemExists = true;
                break;
            }
        }

        if (!itemExists) {
            OrderLine orderLine = new OrderLine(menuItemId, quantity, orderId);
            order.getOrderLines().add(orderLine);
        }

        return currentRepo().save(order);
    }

    public Order assignStaff(String orderId, String staffId) {
        Order order = currentRepo().findById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Invalid Order!");
        }

        Staff staff = staffService.findById(staffId);
        if (staff == null) {
            throw new IllegalArgumentException("Invalid staff member!");
        }

        if (order.getAssignments() == null) {
            order.setAssignments(new ArrayList<>());
        }

        OrderAssignment orderAssignment = new OrderAssignment(orderId, staffId);
        order.getAssignments().add(orderAssignment);

        staffService.changeStatus(staffId, Staff.Status.BUSY);

        return currentRepo().save(order);
    }

    public Order closeOrder(String orderId) {
        Order order = currentRepo().findById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("Invalid Order!");
        }

        if (order.getStatus() == Order.Status.CLOSED) {
            throw new IllegalStateException("Order is already closed!");
        }
        order.setStatus(Order.Status.CLOSED);

        if (!order.getTakeAway() && order.getTableId() != null) {
            tableService.releaseTable(order.getTableId());
        }

        return currentRepo().save(order);
    }

    public Order getOrderById(String orderId) {
        return currentRepo().findById(orderId);
    }

    public List<Order> getAllOrders() {
        return currentRepo().findAll();
    }

    public Order deleteOrder(String orderId) {
        if (orderId == null)
            throw new IllegalArgumentException("Id null!");

        Order order = currentRepo().findById(orderId);
        if (order == null)
            throw new IllegalArgumentException("Invalid id!");

        currentRepo().delete(order);
        return order;
    }

    public Order update(Order order) {
        currentRepo().save(order);
        return order;
    }
}