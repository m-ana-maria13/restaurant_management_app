package com.example.restaurant_management_app.service;

import com.example.restaurant_management_app.exception.BusinessValidationException;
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

    private final OrderService orderService;

    public StaffService(StorageModeService storageModeService,
                        @Qualifier("mysqlChefRepo") IRepository<Chef> mysqlChefRepo,
                        @Qualifier("fileChefRepo") IRepository<Chef> fileChefRepo,
                        @Qualifier("memoryChefRepo") IRepository<Chef> memoryChefRepo,
                        @Qualifier("mysqlServerRepo") IRepository<Server> mysqlServerRepo,
                        @Qualifier("fileServerRepo") IRepository<Server> fileServerRepo,
                        @Qualifier("memoryServerRepo") IRepository<Server> memoryServerRepo,
                        OrderService orderService) {
        this.storageModeService = storageModeService;
        this.mysqlChefRepo = mysqlChefRepo;
        this.fileChefRepo = fileChefRepo;
        this.memoryChefRepo = memoryChefRepo;
        this.mysqlServerRepo = mysqlServerRepo;
        this.fileServerRepo = fileServerRepo;
        this.memoryServerRepo = memoryServerRepo;
        this.orderService = orderService;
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
        if (staff.getId() != null && findById(staff.getId()) != null) {
            throw new BusinessValidationException("id", "A staff member with this ID already exists!");
        }

        if (staff instanceof Chef) {
            return currentChefRepo().save((Chef) staff);
        } else if (staff instanceof Server) {
            return currentServerRepo().save((Server) staff);
        }
        throw new BusinessValidationException("Invalid staff type!");
    }

    public boolean delete(Staff staff) {
        if (staff == null) {
            throw new BusinessValidationException("Staff member not found!");
        }
        Staff existing = existingStaff(staff.getId());

        if (existing.getStatus() == Staff.Status.BUSY) {
            throw new BusinessValidationException("Cannot delete a staff member who is currently BUSY!");
        }

        for (Order order : orderService.getAllOrders()) {
            if (order.getAssignments() != null && order.getStatus() == Order.Status.OPEN) {
                for (OrderAssignment assignment : order.getAssignments()) {
                    if (existing.getId().equals(assignment.getStaffId())) {
                        throw new BusinessValidationException("Cannot delete staff member because they are assigned to an open order!");
                    }
                }
            }
        }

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

        if (status == null) {
            throw new BusinessValidationException("status", "Status is required!");
        }

        if (status == Staff.Status.FREE) {
            for (Order order : orderService.getAllOrders()) {
                if (order.getStatus() != Order.Status.OPEN && order.getAssignments() != null) {
                    for (OrderAssignment assignment : order.getAssignments()) {
                        if (id.equals(assignment.getStaffId())) {
                            throw new BusinessValidationException("status", "Cannot set staff to FREE while assigned to an open order!");
                        }
                    }
                }
            }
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
            throw new BusinessValidationException("Staff member not found!");
        }
        return staff;
    }


    public Staff update(Staff staff){
        existingStaff(staff.getId());

        if (staff.getId() != null && findById(staff.getId()) != null) {
            throw new BusinessValidationException("id", "A staff member with this ID already exists!");
        }

        if (staff.getStatus() == Staff.Status.FREE) {
            for (Order order : orderService.getAllOrders()) {
                if (order.getStatus() != Order.Status.CLOSED && order.getAssignments() != null) {
                    for (OrderAssignment assignment : order.getAssignments()) {
                        if (staff.getId().equals(assignment.getStaffId())) {
                            throw new BusinessValidationException("status", "Cannot set staff to FREE while assigned to an open order!");
                        }
                    }
                }
            }
        }


        if (staff instanceof Server)
            return currentServerRepo().save((Server) staff);

        else if (staff instanceof Chef)
            return currentChefRepo().save((Chef) staff);
        throw new BusinessValidationException("Invalid staff type!");
    }

}


