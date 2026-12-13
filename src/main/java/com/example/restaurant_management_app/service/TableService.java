package com.example.restaurant_management_app.service;

import com.example.restaurant_management_app.exception.BusinessValidationException;
import com.example.restaurant_management_app.model.*;
import com.example.restaurant_management_app.repository.IRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Comparator;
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
    public List<Table> getFilteredAndSortedTables(String id,
                                                  Integer minPeople,
                                                  Integer maxPeople,
                                                  String status,
                                                  String sortBy,
                                                  String sortDir) {
        List<Table> result = new ArrayList<>();
        for (Table t : currentRepo().findAll()) {
            // 1. Filtru Table ID
            if (id != null && !id.isBlank()) {
                if (t.getId() == null ||
                        !t.getId().toLowerCase().contains(id.trim().toLowerCase())) {
                    continue;
                }
            }

            // 2. Filtru număr minim / maxim de oameni așezați (numberPeople)
            if (minPeople != null && t.getNumberPeople() < minPeople) {
                continue;
            }
            if (maxPeople != null && t.getNumberPeople() > maxPeople) {
                continue;
            }

            // 3. Filtru Status (FREE / OCCUPIED)
            if (status != null && !status.isBlank()) {
                String currentStatus = (t.getOccupiedStatus() != null) ? t.getOccupiedStatus().name() : "FREE";
                if (!status.equalsIgnoreCase(currentStatus)) {
                    continue;
                }
            }

            result.add(t);
        }

        // Sortare
        String field = (sortBy == null || sortBy.isBlank()) ? "id" : sortBy;
        boolean desc = "desc".equalsIgnoreCase(sortDir);

        Comparator<Table> comparator = switch (field) {
            case "numberPeople" -> Comparator.comparingInt(Table::getNumberPeople);
            case "occupiedStatus" -> Comparator.comparing(
                    t -> t.getOccupiedStatus() != null ? t.getOccupiedStatus().name() : "",
                    String.CASE_INSENSITIVE_ORDER
            );
            case "ordersCount" -> Comparator.comparingInt(
                    t -> t.getOrders() != null ? t.getOrders().size() : 0
            );
            default -> Comparator.comparing(
                    t -> t.getId() != null ? t.getId() : "",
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
