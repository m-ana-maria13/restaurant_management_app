package com.example.restaurant_management_app.service;

import com.example.restaurant_management_app.model.Chef;
import com.example.restaurant_management_app.model.Staff;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChefService {
    private final StaffService staffService;

    @Autowired
    public ChefService(StaffService staffService) {
        this.staffService = staffService;
    }

    public Chef saveChef(String name, String specialty) {
        Chef chef = new Chef(name, specialty);
        return (Chef) staffService.save(chef);
    }

    public List<Chef> getAll() {
        List<Chef> chefs = new ArrayList<>();
        for (Staff staff : staffService.getAllStaff()) {
            if (staff instanceof Chef) {
                chefs.add((Chef) staff);
            }
        }
        return chefs;
    }

    public Chef getById(String id) {
        Staff staff = staffService.findById(id);
        if (staff instanceof Chef) {
            return (Chef) staff;
        }
        return null;
    }

    public Boolean removeStaff(String id) {
        Chef chef = existingChef(id);
        return staffService.delete(chef);
    }

    public Chef changeSpecialty(String id, String newSpecialty) {
        Chef chef = existingChef(id);
        chef.setSpecialization(newSpecialty);
        return (Chef) staffService.save(chef);
    }

    public Boolean isBusy(String id) {
        Chef chef = existingChef(id);
        return (chef.getStatus()).equals(Chef.Status.BUSY);
    }

    public Chef changeStatus(String id, Chef.Status status) {
        Chef chef = existingChef(id);

        if (status == null
                || !(status.equals(Chef.Status.BUSY) || status.equals(Chef.Status.FREE))) {
            throw new IllegalArgumentException("Status must be Occupied or Free");
        }

        chef.setStatus(status);
        return (Chef) staffService.save(chef);
    }

    private Chef existingChef(String id) {
        Chef chef = getById(id);
        if (chef == null) {
            throw new IllegalArgumentException("Id not valid!");
        }
        return chef;
    }

    public Chef deleteChef(String chefId) {
        if (chefId == null) {
            throw new IllegalArgumentException("Id null!");
        }

        Chef chef = getById(chefId);
        if (chef == null) {
            throw new IllegalArgumentException("Invalid id!");
        }

        staffService.delete(chef);
        return chef;
    }

    public Chef update(Chef chef) {
        staffService.save(chef);
        return chef;
    }
}