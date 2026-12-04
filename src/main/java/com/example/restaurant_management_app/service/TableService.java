package com.example.restaurant_management_app.service;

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

    public TableService(StorageModeService storageModeService,
                       @Qualifier("mysqlTableRepo") IRepository<Table> mysqlRepo,
                       @Qualifier("fileTableRepo") IRepository<Table> fileRepo,
                       @Qualifier("memoryTableRepo") IRepository<Table> memoryRepo) {
        this.storageModeService = storageModeService;
        this.mysqlRepo = mysqlRepo;
        this.fileRepo = fileRepo;
        this.memoryRepo = memoryRepo;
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

        if ((table.getOccupiedStatus()).equals(Table.Status.OCCUPIED)) {
            throw new IllegalStateException("Table already occupied!");
        }

        table.setOccupiedStatus(Table.Status.OCCUPIED);
        return currentRepo().save(table);
    }

    public Table releaseTable(String tableId) {
        Table table = existingTable(tableId);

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
            throw new IllegalArgumentException("Id not valid!");
        }
        return table;
    }

    public Table deleteTable(String tableId){
        if(tableId == null)
            throw new IllegalArgumentException("Id null!");

       Table table = currentRepo().findById(tableId);
        if(table== null)
            throw new IllegalArgumentException("Invalid id!");

        currentRepo().delete(table);
        return table;
    }

    public Table addNewTable(List<Order> orders, int nrPeople){

        Table table = new Table(orders, nrPeople);
        currentRepo().save(table);

        return table;
    }

    public Table update(Table table){
        currentRepo().save(table);
        return table;
    }
}
