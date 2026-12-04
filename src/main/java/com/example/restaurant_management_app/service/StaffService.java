package com.example.restaurant_management_app.service;

import com.example.restaurant_management_app.model.*;
import com.example.restaurant_management_app.repository.IRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class StaffService {
    private final StorageModeService storageModeService;

    private final IRepository<Chef> mysqlChefRepo;
    private final IRepository<Chef> fileChefRepo;
    private final IRepository<Chef> memoryChefRepo;

    private final IRepository<Server> mysqlServerRepo;
    private final IRepository<Server> fileServerRepo;
    private final IRepository<Server> memoryServerRepo;

    public StaffService(StorageModeService storageModeService,
                        @Qualifier("mysqlChefRepo") IRepository<Chef> mysqlChefRepo,
                        @Qualifier("fileChefRepo") IRepository<Chef> fileChefRepo,
                        @Qualifier("memoryChefRepo") IRepository<Chef> memoryChefRepo,
                        @Qualifier("mysqlServerRepo") IRepository<Server> mysqlServerRepo,
                        @Qualifier("fileServerRepo") IRepository<Server> fileServerRepo,
                        @Qualifier("memoryServerRepo") IRepository<Server> memoryServerRepo) {
        this.storageModeService = storageModeService;
        this.mysqlChefRepo = mysqlChefRepo;
        this.fileChefRepo = fileChefRepo;
        this.memoryChefRepo = memoryChefRepo;
        this.mysqlServerRepo = mysqlServerRepo;
        this.fileServerRepo = fileServerRepo;
        this.memoryServerRepo = memoryServerRepo;
    }

    private IRepository<Chef> currentChefRepo() {
        return switch (storageModeService.getCurrentMode()) {
            case "memory" -> memoryChefRepo;
            case "file" -> fileChefRepo;
            default -> mysqlChefRepo;
        };
    }
    
    private IRepository<Server> currentServerRepo() {
        return switch (storageModeService.getCurrentMode()) {
            case "memory" -> memoryServerRepo;
            case "file" -> fileServerRepo;
            default -> mysqlServerRepo;
        };
    }

    public List<Staff> getAllStaff() {
        List<Staff> allStaff = new ArrayList<>();
        allStaff.addAll(currentChefRepo().findAll());
        allStaff.addAll(currentServerRepo().findAll());
        return allStaff;
    }

    public Staff findById(String id) {
        Staff chef = currentChefRepo().findById(id);
        if (chef != null) {
            return chef;
        }
        return currentServerRepo().findById(id);
    }

    public Staff save(Staff staff) {
        if (staff instanceof Chef) {
            return currentChefRepo().save((Chef) staff);
        } else if (staff instanceof Server) {
            return currentServerRepo().save((Server) staff);
        }
        return null;
    }

    public boolean delete(Staff staff) {
        if (staff instanceof Chef) {
            return currentChefRepo().delete((Chef) staff);
        } else if (staff instanceof Server) {
            return currentServerRepo().delete((Server) staff);
        }
        return false;
    }



    public Boolean isBusy(String id) {
        Staff staff = existingStaff(id);
        return (staff.getStatus()).equals(Staff.Status.BUSY);
    }

    public  Staff changeStatus(String id, Staff.Status status){
        Staff staff = existingStaff(id);

        if (status == null
                || !(status.equals(Staff.Status.BUSY) || status.equals(Staff.Status.FREE))) {
            throw new IllegalArgumentException("Status must be Occupied or Free");
        }

        staff.setStatus(status);

        if (staff instanceof Chef)
            return currentChefRepo().save((Chef) staff);
        else
            return currentServerRepo().save((Server) staff);
    }


    private Staff existingStaff(String id) {
        Staff staff = currentChefRepo().findById(id);

        if(staff ==null){
            staff = currentServerRepo().findById(id);
        }
        if (staff == null) {
            throw new IllegalArgumentException("Id not valid!");
        }
        return staff;
    }


    public Staff update(Staff staff){
        if (staff instanceof Server)
            currentServerRepo().save((Server) staff);

        else if (staff instanceof Chef)
            currentChefRepo().save((Chef) staff);
        return staff;
    }

}


