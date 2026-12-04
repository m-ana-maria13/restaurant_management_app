package com.example.restaurant_management_app.service;

import com.example.restaurant_management_app.model.MenuItem;
import com.example.restaurant_management_app.model.Table;
import com.example.restaurant_management_app.repository.IRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;


import java.util.List;

@Service
public class MenuItemService {
    private final StorageModeService storageModeService;
    private final IRepository<MenuItem> mysqlRepo;
    private final IRepository<MenuItem> fileRepo;
    private final IRepository<MenuItem> memoryRepo;

    public MenuItemService(StorageModeService storageModeService,
                        @Qualifier("mysqlMenuRepo") IRepository<MenuItem> mysqlRepo,
                        @Qualifier("fileMenuRepo") IRepository<MenuItem> fileRepo,
                        @Qualifier("memoryMenuRepo") IRepository<MenuItem> memoryRepo) {
        this.storageModeService = storageModeService;
        this.mysqlRepo = mysqlRepo;
        this.fileRepo = fileRepo;
        this.memoryRepo = memoryRepo;
    }

    private IRepository<MenuItem> currentRepo() {
        return switch (storageModeService.getCurrentMode()) {
            case "memory" -> memoryRepo;
            case "file" -> fileRepo;
            default -> mysqlRepo;
        };
    }
    
    public List<MenuItem> getAll(){
        return currentRepo().findAll();
    }

    public MenuItem getById(String id) {
        return currentRepo().findById(id);
    }

    public MenuItem changePrice(String id, double newPrice) {

        validatePrice(newPrice);
        MenuItem item = currentRepo().findById(id);
        if (item == null) {
            throw new IllegalArgumentException("Item not found: " + id);
        }

        item.setPrice(newPrice);

        return currentRepo().save(item);
    }


    public MenuItem addNewMenuItem( String name, double price) {

        validateName(name);
        validatePrice(price);

        MenuItem item = new MenuItem(name, price);

        return currentRepo().save(item);
    }

    private void validateName(String name) {
        if ( name == null ) {
            throw new IllegalArgumentException("The item needs a name!");
        }
    }

    private void validatePrice(double price) {
        if (price <= 0) {
            throw new IllegalArgumentException("Invalid price!");
        }
    }

    public MenuItem deleteMenuItem(String menuItmeId){
        if(menuItmeId == null)
            throw new IllegalArgumentException("Id null!");

       MenuItem menuItem = currentRepo().findById(menuItmeId);
        if(menuItem == null)
            throw new IllegalArgumentException("Invalid id!");

       currentRepo().delete(menuItem);
        return menuItem;
    }

    public MenuItem update(MenuItem menuItem){
        currentRepo().save(menuItem);
        return menuItem;
    }

}
