package com.example.restaurant_management_app.service;


import com.example.restaurant_management_app.exception.BusinessValidationException;
import com.example.restaurant_management_app.model.*;
import com.example.restaurant_management_app.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
public class BillService {
    private final StorageModeService storageModeService;
    private final IRepository<Bill> mysqlRepo;
    private final IRepository<Bill> fileRepo;
    private final IRepository<Bill> memoryRepo;

    private final OrderService orderService;
    private final MenuItemService menuItemService;
    private final CustomerService customerService;


    public BillService(StorageModeService storageModeService,
                       @Qualifier("mysqlBillRepo") IRepository<Bill> mysqlRepo,
                       @Qualifier("fileBillRepo") IRepository<Bill> fileRepo,
                       @Qualifier("memoryBillRepo") IRepository<Bill> memoryRepo,
                       OrderService orderService,
                       MenuItemService menuItemService,
                       CustomerService customerService) {
        this.storageModeService = storageModeService;
        this.mysqlRepo = mysqlRepo;
        this.fileRepo = fileRepo;
        this.memoryRepo = memoryRepo;
        this.orderService = orderService;
        this.menuItemService = menuItemService;
        this.customerService = customerService;

    }

    private IRepository<Bill> currentRepo() {
        return switch (storageModeService.getCurrentMode()) {
            case "memory" -> memoryRepo;
            case "file" -> fileRepo;
            default -> mysqlRepo;
        };
    }


    public Bill generateBill(String orderId) {
        Order order = orderService.getOrderById(orderId);
        if (order == null) {
            throw new BusinessValidationException("orderId", "Order not found!");
        }

        if (order.getStatus() == Order.Status.CLOSED) {
            throw new BusinessValidationException("orderId", "Cannot generate a bill for an already closed order!");
        }

        for (Bill existing : currentRepo().findAll()) {
            if (orderId != null && orderId.equals(existing.getOrderId())) {
                throw new BusinessValidationException("orderId", "A bill already exists for this order!");
            }
        }

        if (order.getOrderLines() == null || order.getOrderLines().isEmpty()) {
            throw new BusinessValidationException("orderId", "Cannot generate a bill for an empty order!");
        }

        double total = calculateTotal(order);
        Bill bill = new Bill(orderId, total);

        return currentRepo().save(bill);
    }


    public Order payBill(String orderId) {
        Order order = orderService.getOrderById(orderId);

        if (order == null) {
            throw new BusinessValidationException("orderId", "Order not found!");
        }

        if (order.getOrderLines() == null || order.getOrderLines().isEmpty()) {
            throw new BusinessValidationException("orderId", "Cannot pay/close an empty order!");
        }

        if (order.getStatus() == Order.Status.CLOSED) {
            throw new BusinessValidationException("orderId", "This order is already closed!");
        }

        boolean hasBill = false;
        for (Bill bill : currentRepo().findAll()) {
            if (orderId.equals(bill.getOrderId())) {
                hasBill = true;
                break;
            }
        }
        if (!hasBill) {
            throw new BusinessValidationException("orderId", "Cannot pay an order without a generated bill!");
        }

        return orderService.closeOrder(orderId);
        // cand platesc sa se inchide order
    }


    public Bill getBillById(String id) {
        return currentRepo().findById(id);
    }

    public List<Bill> getAllBills() {
        return currentRepo().findAll();
    }

    public Bill saveDirect(Bill bill) {
        return currentRepo().save(bill);
    }

    public Bill deleteBill(String billId) {
        Bill bill = currentRepo().findById(billId);
        if (bill == null) {
            throw new BusinessValidationException("Bill not found!");
        }

        Order order = orderService.getOrderById(bill.getOrderId());
        if (order != null && order.getStatus() == Order.Status.OPEN) {
            throw new BusinessValidationException("Cannot delete a bill for a open order!");
        }

        currentRepo().delete(bill);
        return bill;
    }

    public Bill update(Bill bill) {

        Bill existingBill = currentRepo().findById(bill.getId());
        if (existingBill == null) {
            throw new BusinessValidationException("Bill not found!");
        }

        Order currentOrder = orderService.getOrderById(existingBill.getOrderId());

        boolean isBillClosed = (currentOrder == null)
                || (currentOrder.getStatus() == Order.Status.CLOSED);

        if (isBillClosed) {
            throw new BusinessValidationException("orderId", "This bill is already paid/closed and cannot be assigned to another order!");
        }

        Order orderVerify = orderService.getOrderById(bill.getOrderId());

        if (orderVerify == null) {
            throw new BusinessValidationException("orderId", "Order not found!");
        }

        if (orderVerify.getOrderLines() == null || orderVerify.getOrderLines().isEmpty()) {
            throw new BusinessValidationException("orderId", "Cannot assign bill to an empty order!");
        }

        if (orderVerify.getStatus() == Order.Status.CLOSED) {
            throw new BusinessValidationException("orderId", "Cannot assign bill to a closed order!");
        }

        for (Bill oneBill : currentRepo().findAll()) {
            if (!oneBill.getId().equals(bill.getId()) && oneBill.getOrderId().equals(bill.getOrderId())) {
                throw new BusinessValidationException("orderId", "This order is already assigned to another bill!");
            }
        }

        bill.setTotalAmount(calculateTotal(orderVerify));

        currentRepo().save(bill);
        return bill;
    }


    private double calculateTotal (Order order){
        double subtotal = 0.0;
        if (order.getOrderLines() != null) {
            for (OrderLine line : order.getOrderLines()) {
                MenuItem item = menuItemService.getById(line.getMenuItemId());
                if (item != null) {
                    subtotal += (item.getPrice() * line.getQuantity());
                }
            }
        }
        double discount = 0.0;
        if (order.getCustomerId() != null) {
            Customer customer = customerService.getCustomerById(order.getCustomerId());
            if (customer != null && customer.getDiscount() > 0) {
                discount = customer.getDiscount();
            }
        }

        return subtotal - ((discount / 100) * subtotal);
    }
    public List<Bill> getFilteredAndSortedBills(String orderId,
                                                Double minAmount,
                                                Double maxAmount,
                                                String status,
                                                String sortBy,
                                                String sortDir) {
        List<Bill> result = new ArrayList<>();
        for (Bill b : currentRepo().findAll()) {
            // 1. Filtru Order ID
            if (orderId != null && !orderId.isBlank()) {
                if (b.getOrderId() == null ||
                        !b.getOrderId().toLowerCase().contains(orderId.trim().toLowerCase())) {
                    continue;
                }
            }

            // 2. Filtru sumă minimă / maximă
            if (minAmount != null && b.getTotalAmount() < minAmount) {
                continue;
            }
            if (maxAmount != null && b.getTotalAmount() > maxAmount) {
                continue;
            }

            // 3. Filtru Status (OPEN / CLOSED)
            if (status != null && !status.isBlank()) {
                Order order = orderService.getOrderById(b.getOrderId());
                String currentStatus = (order != null) ? order.getStatus().name() : "CLOSED";
                if (!status.equalsIgnoreCase(currentStatus)) {
                    continue;
                }
            }

            result.add(b);
        }

        // Sortare
        String field = (sortBy == null || sortBy.isBlank()) ? "id" : sortBy;
        boolean desc = "desc".equalsIgnoreCase(sortDir);

        Comparator<Bill> comparator = switch (field) {
            case "orderId" -> Comparator.comparing(
                    b -> b.getOrderId() != null ? b.getOrderId() : "",
                    String.CASE_INSENSITIVE_ORDER
            );
            case "totalAmount" -> Comparator.comparingDouble(Bill::getTotalAmount);
            default -> Comparator.comparing(
                    b -> b.getId() != null ? b.getId() : "",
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
