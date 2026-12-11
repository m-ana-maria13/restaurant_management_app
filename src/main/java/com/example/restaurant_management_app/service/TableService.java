package com.example.restaurant_management_app.service;

import com.example.restaurant_management_app.exception.BusinessValidationException;
import com.example.restaurant_management_app.model.*;
import com.example.restaurant_management_app.repository.IRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class TableService {
    private final StorageModeService storageModeService;
    private final IRepository<Table> mysqlRepo;
    private final IRepository<Table> fileRepo;
    private final IRepository<Table> memoryRepo;
    private final OrderService orderService;

    public TableService(StorageModeService storageModeService,
                       @Qualifier("mysqlTableRepo") IRepository<Table> mysqlRepo,
                       @Qualifier("fileTableRepo") IRepository<Table> fileRepo,
                       @Qualifier("memoryTableRepo") IRepository<Table> memoryRepo,
                        OrderService orderService) {
        this.storageModeService = storageModeService;
        this.mysqlRepo = mysqlRepo;
        this.fileRepo = fileRepo;
        this.memoryRepo = memoryRepo;
        this.orderService = orderService;
    }

    private IRepository<Table> currentRepo() {
        return switch (storageModeService.getCurrentMode()) {
            case "memory" -> memoryRepo;
            case "file" -> fileRepo;
            default -> mysqlRepo;
        };
    }

    public Table occupyTable(String tableId) {
        Table table = existingTable(tableId);

        if (table.getOccupiedStatus() == Table.Status.OCCUPIED) {
            throw new BusinessValidationException("Table is already occupied!");
        }

        table.setOccupiedStatus(Table.Status.OCCUPIED);
        return currentRepo().save(table);
    }

    public Table releaseTable(String tableId) {
        Table table = existingTable(tableId);

        if (table.getOccupiedStatus() == Table.Status.FREE) {
            throw new BusinessValidationException("Table is already free!");
        }

        for (Order order : orderService.getAllOrders()) {
            if (tableId.equals(order.getTableId()) && order.getStatus() != Order.Status.CLOSED) {
                throw new BusinessValidationException("Cannot release table while it still has an open order!");
            }
        }

        table.setOccupiedStatus(Table.Status.FREE);
        return currentRepo().save(table);
    }

    public Table getTableById(String id){
        return currentRepo().findById(id);
    }

    public List<Table> getAllTables(){
        return currentRepo().findAll();
    }



    public List<Table> getAvailableTables() {
        List<Table> available = new ArrayList<>();
        for (Table table : currentRepo().findAll()) {
            if ((table.getOccupiedStatus()).equals(Table.Status.FREE)) {
                available.add(table);
            }
        }
        return available;
    }

    private Table existingTable(String id) {
        Table table = currentRepo().findById(id);
        if (table == null) {
            throw new BusinessValidationException("Table not found!");
        }
        return table;
    }

    public Table deleteTable(String tableId) {
        Table table = currentRepo().findById(tableId);
        if (table == null) {
            throw new BusinessValidationException("Table not found!");
        }

        if (table.getOccupiedStatus() == Table.Status.OCCUPIED) {
            throw new BusinessValidationException("Cannot delete table because it is currently OCCUPIED!");
        }

        List<Order> allOrders = orderService.getAllOrders();

        // 1. Blocăm ștergerea dacă există cel puțin o comandă OPEN pe această masă
        for (Order order : allOrders) {
            if (tableId.equals(order.getTableId()) && order.getStatus() == Order.Status.OPEN) {
                throw new BusinessValidationException("Cannot delete table because it has an open order!");
            }
        }

        // 2. Pentru comenzile CLOSED, punem tableId pe null înainte să ștergem masa
        for (Order order : allOrders) {
            if (tableId.equals(order.getTableId()) && order.getStatus() == Order.Status.CLOSED) {
                order.setTableId(null);
                orderService.saveDirect(order);
            }
        }

        currentRepo().delete(table);
        return table;
    }

    public Table addNewTable(List<Order> orders, int nrPeople){
        if (orders != null && !orders.isEmpty()) {
            for (Order order : orders) {
                if (orderService.getOrderById(order.getId()) == null) {
                    throw new BusinessValidationException("Referenced order does not exist!");
                }
            }
        }

        Table table = new Table(orders, nrPeople);
        currentRepo().save(table);

        return table;
    }

    public Table update(Table table){
        existingTable(table.getId());

        if (table.getOccupiedStatus() == Table.Status.FREE) {
            for (Order order : orderService.getAllOrders()) {
                if (table.getId().equals(order.getTableId()) && order.getStatus() != Order.Status.CLOSED) {
                    throw new BusinessValidationException("occupiedStatus", "Cannot set table to FREE while it has an open order!");
                }
            }
        }

        currentRepo().save(table);
        return table;
    }
}
