package com.example.restaurant_management_app.service;

import com.example.restaurant_management_app.exception.BusinessValidationException;
import com.example.restaurant_management_app.model.Chef;
import com.example.restaurant_management_app.model.Staff;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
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

    public Chef changeSpecialty(String id, String newSpecialty) {
        Chef chef = existingChef(id);
        chef.setSpecialization(newSpecialty);
        return (Chef) staffService.update(chef);
    }

    public Boolean isBusy(String id) {
        Chef chef = existingChef(id);
        return (chef.getStatus()).equals(Chef.Status.BUSY);
    }

    public Chef changeStatus(String id, Chef.Status status) {
        existingChef(id);
        return (Chef) staffService.changeStatus(id, status);
    }

    private Chef existingChef(String id) {
        Chef chef = getById(id);
        if (chef == null) {
            throw new BusinessValidationException("Chef not found!");
        }
        return chef;
    }

    public Chef deleteChef(String chefId) {
        Chef chef = existingChef(chefId);
        staffService.delete(chef);
        return chef;
    }

    public Chef update(Chef chef) {
        existingChef(chef.getId());
        return (Chef) staffService.update(chef);
    }
    public List<Chef> getFilteredAndSortedChefs(String name,
                                                String specialization,
                                                Staff.Status status,
                                                String sortBy,
                                                String sortDir) {
        List<Chef> result = new ArrayList<>();
        for (Chef c : getAll()) {
            if (name != null && !name.isBlank()) {
                if (c.getName() == null ||
                        !c.getName().toLowerCase().contains(name.trim().toLowerCase())) {
                    continue;
                }
            }
            if (specialization != null && !specialization.isBlank()) {
                if (c.getSpecialization() == null ||
                        !c.getSpecialization().toLowerCase().contains(specialization.trim().toLowerCase())) {
                    continue;
                }
            }
            if (status != null && c.getStatus() != status) {
                continue;
            }
            result.add(c);
        }

        String field = (sortBy == null || sortBy.isBlank()) ? "id" : sortBy;
        boolean desc = "desc".equalsIgnoreCase(sortDir);

        Comparator<Chef> comparator = switch (field) {
            case "name" -> Comparator.comparing(
                    c -> c.getName() != null ? c.getName() : "",
                    String.CASE_INSENSITIVE_ORDER
            );
            case "specialization" -> Comparator.comparing(
                    c -> c.getSpecialization() != null ? c.getSpecialization() : "",
                    String.CASE_INSENSITIVE_ORDER
            );
            case "status" -> Comparator.comparing(
                    c -> c.getStatus() != null ? c.getStatus().name() : ""
            );
            default -> Comparator.comparing(
                    c -> c.getId() != null ? c.getId() : "",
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