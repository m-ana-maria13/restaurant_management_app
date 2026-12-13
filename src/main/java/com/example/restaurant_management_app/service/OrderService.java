package com.example.restaurant_management_app.service;

import com.example.restaurant_management_app.exception.BusinessValidationException;
import com.example.restaurant_management_app.model.*;
import com.example.restaurant_management_app.repository.IRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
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



    private void validateAtLeastOneStaff(Order order) {
        boolean hasValidStaff = false;
        if (order.getAssignments() != null) {
            for (OrderAssignment assignment : order.getAssignments()) {
                if (assignment.getStaffId() != null && !assignment.getStaffId().isBlank()) {
                    hasValidStaff = true;
                    break;
                }
            }
        }
        if (!hasValidStaff) {
            throw new BusinessValidationException("At least one staff member must be assigned to the order!");
        }
    }


    public boolean isStaffBusyOnAnotherOrder(String staffId, String currentOrderId) {
        for (Order existingOrder : currentRepo().findAll()) {
            if (existingOrder.getStatus() == Order.Status.OPEN
                    && (currentOrderId == null || !existingOrder.getId().equals(currentOrderId))
                    && existingOrder.getAssignments() != null) {
                for (OrderAssignment a : existingOrder.getAssignments()) {
                    if (staffId.equals(a.getStaffId())) {
                        return true;
                    }
                }
            }
        }
        return false;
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
            tableService.occupyTable(tableId);
        } else {
            if(tableId != null && !tableId.isBlank()){
                throw new BusinessValidationException("Can not occupy a table if it is takeaway!");
            }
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


    public Boolean hasBill(String orderId){
        if(orderId==null){
            return false;
        }
        for (Bill bill : billService.getAllBills()){
            if(orderId.equals(bill.getOrderId())){
                return true;
            }
        }
        return false;
    }



    public Order addOrderLine(String orderId, String menuItemId, double quantity) {
        Order order = currentRepo().findById(orderId);
        if (order == null) {
            throw new BusinessValidationException("Order not found!");
        }
        if (!Order.Status.OPEN.equals(order.getStatus())) {
            throw new BusinessValidationException("Order is closed, cannot add items!");
        }

        if (hasBill(orderId)) {
            throw new BusinessValidationException("Cannot add or modify items on an order that already has a generated bill!");
        }


        if (quantity <= 0) {
            throw new BusinessValidationException("Quantity must be greater than 0!");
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

        if (hasBill(orderId)) {
            throw new BusinessValidationException("Cannot add or modify items on an order that already has a generated bill!");
        }


        Staff staff = staffService.findById(staffId);
        if (staff == null) {
            throw new BusinessValidationException("staffId", "Staff member not found!");
        }

        if (order.getAssignments() == null) {
            order.setAssignments(new ArrayList<>());
        }

        for (OrderAssignment existing : order.getAssignments()) {
            if (staffId.equals(existing.getStaffId()) && order.getStatus() == Order.Status.OPEN) {
                throw new BusinessValidationException("staffId", "This staff member is already assigned to an open order!");
            }
        }

        OrderAssignment orderAssignment = new OrderAssignment(orderId, staffId);
        order.getAssignments().add(orderAssignment);

        if(staff.getStatus()==Staff.Status.FREE){
            staffService.changeStatus(staffId, Staff.Status.BUSY);
        }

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
        Order savedOrder = currentRepo().save(order);

        boolean isTakeAway = savedOrder.getTakeAway() != null && savedOrder.getTakeAway();
        if (!isTakeAway && savedOrder.getTableId() != null) {
            tableService.releaseTable(savedOrder.getTableId());
        }

        if (savedOrder.getAssignments() != null) {
            for (OrderAssignment assignment : savedOrder.getAssignments()) {
                String staffId = assignment.getStaffId();
                if (staffId != null && !isStaffBusyOnAnotherOrder(staffId, savedOrder.getId())) {
                    staffService.changeStatus(staffId, Staff.Status.FREE);
                }
            }
        }

        return savedOrder;
    }

    public Order getOrderById(String orderId) {
        return currentRepo().findById(orderId);
    }

    public List<Order> getAllOrders() {
        return currentRepo().findAll();
    }

    public Order saveDirect(Order order) {
        return currentRepo().save(order);
    }


    public Order deleteOrder(String orderId) {
        Order order = currentRepo().findById(orderId);
        if (order == null) {
            throw new BusinessValidationException("Order not found!");
        }


        if (order.getStatus() == Order.Status.OPEN){
                throw new BusinessValidationException("Cannot delete an open order! Close it first.");
        }

        List<Bill> bills= billService.getAllBills();

        for( Bill bill : bills){
            if (orderId.equals(bill.getOrderId())) {
                bill.setOrderId(null);
                billService.saveDirect(bill);
            }
        }



        currentRepo().delete(order);
        return order;
    }

    public Order update(Order order) {
        Order existingOrder = currentRepo().findById(order.getId());
        if (existingOrder == null) {
            throw new BusinessValidationException("Order not found!");
        }

        if (hasBill(order.getId())) {
            throw new BusinessValidationException("Cannot modify an order that already has a generated bill!");
        }
        validateAtLeastOneStaff(order);

        if (existingOrder.getStatus() == Order.Status.CLOSED) {
            throw new BusinessValidationException("Cannot modify a closed order!");
        }


        if (customerService.getCustomerById(order.getCustomerId()) == null) {
            throw new BusinessValidationException("customerId", "Customer not found!");
        }

        if (order.getOrderLines() != null) {
            for (OrderLine line : order.getOrderLines()) {
                if (line.getQuantity() <= 0) {
                    throw new BusinessValidationException("Quantity must be greater than 0!");
                }
                if (menuItemService.getById(line.getMenuItemId()) == null) {
                    throw new BusinessValidationException("Menu item not found!");
                }
            }
        }

        if (order.getTakeAway() == null) {
            order.setTakeAway(false);
        }

        if (!order.getTakeAway()) {
            if (order.getTableId() == null || tableService.getTableById(order.getTableId()) == null) {
                throw new BusinessValidationException("tableId", "Table not found!");
            }
        } else {
            order.setTableId(null);
        }

        if (order.getStatus() == null) {
            order.setStatus(existingOrder.getStatus());
        }

        List<String> previouslyAssignedStaffIds = new ArrayList<>();
        if (existingOrder.getAssignments() != null) {
            for (OrderAssignment oldAssign : existingOrder.getAssignments()) {
                if (oldAssign.getStaffId() != null) {
                    previouslyAssignedStaffIds.add(oldAssign.getStaffId());
                }
            }
        }

        List<String> seenStaffIds = new ArrayList<>();
        if (order.getAssignments() != null) {
            for (OrderAssignment newAssign : order.getAssignments()) {
                String staffId = newAssign.getStaffId();
                if (staffId == null || staffId.isBlank()) {
                    continue;
                }

                if (seenStaffIds.contains(staffId)) {
                    throw new BusinessValidationException("The same staff member cannot be assigned twice to the same order!");
                }
                seenStaffIds.add(staffId);

                Staff staff = staffService.findById(staffId);
                if (staff == null) {
                    throw new BusinessValidationException("Staff member not found!");
                }
            }
        }

        Order savedOrder = currentRepo().save(order);

        for (String oldStaffId : previouslyAssignedStaffIds) {
            if (!seenStaffIds.contains(oldStaffId) && !isStaffBusyOnAnotherOrder(oldStaffId, savedOrder.getId())) {
                staffService.changeStatus(oldStaffId, Staff.Status.FREE);
            }
        }

        if (savedOrder.getStatus() == Order.Status.OPEN) {
            for (String newStaffId : seenStaffIds) {
                staffService.changeStatus(newStaffId, Staff.Status.BUSY);
            }
        } else if (savedOrder.getStatus() == Order.Status.CLOSED && existingOrder.getStatus() == Order.Status.OPEN) {
            for (String staffId : seenStaffIds) {
                if (!isStaffBusyOnAnotherOrder(staffId, savedOrder.getId())) {
                    staffService.changeStatus(staffId, Staff.Status.FREE);
                }
            }
            if (!savedOrder.getTakeAway() && savedOrder.getTableId() != null) {
                tableService.releaseTable(savedOrder.getTableId());
            }
        }

        return savedOrder;
    }


    //sort and filter

    public List<Order> getFilteredAndSortedOrders(String customerId,
                                                  Order.Status status,
                                                  Boolean takeAway,
                                                  String sortBy,
                                                  String sortDir) {
        List<Order> result = new ArrayList<>();
        for (Order o : currentRepo().findAll()) {
            // 1. Filtru Customer ID (conține textul, ignorând majusculele)
            if (customerId != null && !customerId.isBlank()) {
                if (o.getCustomerId() == null ||
                        !o.getCustomerId().toLowerCase().contains(customerId.trim().toLowerCase())) {
                    continue;
                }
            }
            // 2. Filtru Status (OPEN / CLOSED)
            if (status != null && o.getStatus() != status) {
                continue;
            }
            // 3. Filtru Take Away (Yes / No)
            if (takeAway != null) {
                boolean orderTakeAway = o.getTakeAway() != null && o.getTakeAway();
                if (orderTakeAway != takeAway) {
                    continue;
                }
            }
            result.add(o);
        }

        // Sortare
        String field = (sortBy == null || sortBy.isBlank()) ? "id" : sortBy;
        boolean desc = "desc".equalsIgnoreCase(sortDir);

        Comparator<Order> comparator = switch (field) {
            case "customerId" -> Comparator.comparing(
                    o -> o.getCustomerId() != null ? o.getCustomerId() : "",
                    String.CASE_INSENSITIVE_ORDER
            );
            case "status" -> Comparator.comparing(
                    o -> o.getStatus() != null ? o.getStatus().name() : ""
            );
            case "tableId" -> Comparator.comparing(
                    o -> o.getTableId() != null ? o.getTableId() : "",
                    String.CASE_INSENSITIVE_ORDER
            );
            default -> Comparator.comparing(
                    o -> o.getId() != null ? o.getId() : "",
                    String.CASE_INSENSITIVE_ORDER
            );
        };

        if (desc) {
            comparator = comparator.reversed();
        }
        result.sort(comparator);
        return result;
    }

}