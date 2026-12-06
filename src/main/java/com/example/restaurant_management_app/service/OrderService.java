package com.example.restaurant_management_app.service;

import com.example.restaurant_management_app.exception.BusinessValidationException;
import com.example.restaurant_management_app.model.*;
import com.example.restaurant_management_app.repository.IRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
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
    private final BillService billService;

    public OrderService(StorageModeService storageModeService,
                        @Qualifier("mysqlOrderRepo") IRepository<Order> mysqlRepo,
                        @Qualifier("fileOrderRepo") IRepository<Order> fileRepo,
                        @Qualifier("memoryOrderRepo") IRepository<Order> memoryRepo,
                        @Lazy CustomerService customerService,
                        @Lazy TableService tableService,
                        @Lazy MenuItemService menuItemService,
                        @Lazy StaffService staffService,
                        @Lazy BillService billService) {
        this.storageModeService = storageModeService;
        this.mysqlRepo = mysqlRepo;
        this.fileRepo = fileRepo;
        this.memoryRepo = memoryRepo;
        this.customerService = customerService;
        this.tableService = tableService;
        this.menuItemService = menuItemService;
        this.staffService = staffService;
        this.billService = billService;
    }

    private IRepository<Order> currentRepo() {
        String mode = storageModeService.getCurrentMode();
        if ("memory".equals(mode)) return memoryRepo;
        if ("file".equals(mode)) return fileRepo;
        if ("mysql".equals(mode)) return mysqlRepo;
        throw new IllegalStateException("Modul de stocare nu a fost selectat încă!");
    }

    public Order createOrder(String customerId, String tableId, boolean takeAway) {
        Customer customer = customerService.getCustomerById(customerId);
        if (customer == null) {
            throw new BusinessValidationException("customerId", "Customer not found!");
        }

        if (!takeAway) {
            if (tableId == null || tableId.isBlank()) {
                throw new BusinessValidationException("tableId", "Table is required for dine-in orders!");
            }
            // occupyTable verifică automat dacă masa există și dacă nu este deja OCCUPIED
            tableService.occupyTable(tableId);
        } else {
            tableId = null;
        }

        Order order = new Order(customerId, tableId, takeAway);
        order = currentRepo().save(order);

        customer.addOrders(order);
        customerService.update(customer);

        if (!takeAway) {
            Table table = tableService.getTableById(tableId);
            table.addOrders(order);
            tableService.update(table);
        }
        return order;
    }

    public Order addOrderLine(String orderId, String menuItemId, double quantity) {
        Order order = currentRepo().findById(orderId);
        if (order == null) {
            throw new BusinessValidationException("Order not found!");
        }
        if (!Order.Status.OPEN.equals(order.getStatus())) {
            throw new BusinessValidationException("Order is closed, cannot add items!");
        }

        MenuItem menuItem = menuItemService.getById(menuItemId);
        if (menuItem == null) {
            throw new BusinessValidationException("menuItemId", "Menu item not found!");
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
            throw new BusinessValidationException("Order not found!");
        }
        if (order.getStatus() == Order.Status.CLOSED) {
            throw new BusinessValidationException("Cannot assign staff to a closed order!");
        }

        Staff staff = staffService.findById(staffId);
        if (staff == null) {
            throw new BusinessValidationException("staffId", "Staff member not found!");
        }

        if (order.getAssignments() == null) {
            order.setAssignments(new ArrayList<>());
        }

        // Evităm asignarea aceluiași angajat de două ori la aceeași comandă
        for (OrderAssignment existing : order.getAssignments()) {
            if (staffId.equals(existing.getStaffId())) {
                throw new BusinessValidationException("staffId", "This staff member is already assigned to this order!");
            }
        }

        OrderAssignment orderAssignment = new OrderAssignment(orderId, staffId);
        order.getAssignments().add(orderAssignment);

        staffService.changeStatus(staffId, Staff.Status.BUSY);

        return currentRepo().save(order);
    }

    public Order closeOrder(String orderId) {
        Order order = currentRepo().findById(orderId);
        if (order == null) {
            throw new BusinessValidationException("Order not found!");
        }

        if (order.getStatus() == Order.Status.CLOSED) {
            throw new BusinessValidationException("Order is already closed!");
        }

        order.setStatus(Order.Status.CLOSED);
        // Salvăm întâi comanda ca CLOSED în repo, apoi eliberăm masa!
        Order savedOrder = currentRepo().save(order);

        if (!savedOrder.getTakeAway() && savedOrder.getTableId() != null) {
            tableService.releaseTable(savedOrder.getTableId());
        }

        return savedOrder;
    }

    public Order getOrderById(String orderId) {
        return currentRepo().findById(orderId);
    }

    public List<Order> getAllOrders() {
        return currentRepo().findAll();
    }

    public Order deleteOrder(String orderId) {
        Order order = currentRepo().findById(orderId);
        if (order == null) {
            throw new BusinessValidationException("Order not found!");
        }

        if (order.getStatus() == Order.Status.OPEN) {
            throw new BusinessValidationException("Cannot delete an open order! Close it first.");
        }

        for (Bill bill : billService.getAllBills()) {
            if (orderId.equals(bill.getOrderId())) {
                throw new BusinessValidationException("Cannot delete order because it has an associated bill!");
            }
        }

        currentRepo().delete(order);
        return order;
    }

    public Order update(Order order) {
        if (currentRepo().findById(order.getId()) == null) {
            throw new BusinessValidationException("Order not found!");
        }

        if (customerService.getCustomerById(order.getCustomerId()) == null) {
            throw new BusinessValidationException("customerId", "Customer not found!");
        }

        if (!order.getTakeAway()) {
            if (order.getTableId() == null || tableService.getTableById(order.getTableId()) == null) {
                throw new BusinessValidationException("tableId", "Table not found!");
            }
        } else {
            order.setTableId(null);
        }

        currentRepo().save(order);
        return order;
    }
}