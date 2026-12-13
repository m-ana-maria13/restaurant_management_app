package com.example.restaurant_management_app.service;

import com.example.restaurant_management_app.exception.BusinessValidationException;
import com.example.restaurant_management_app.model.MenuItem;
import com.example.restaurant_management_app.model.Order;
import com.example.restaurant_management_app.model.OrderLine;
import com.example.restaurant_management_app.model.Table;
import com.example.restaurant_management_app.repository.IRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
public class MenuItemService {
    private final StorageModeService storageModeService;
    private final IRepository<MenuItem> mysqlRepo;
    private final IRepository<MenuItem> fileRepo;
    private final IRepository<MenuItem> memoryRepo;
    private final OrderService orderService;

    public MenuItemService(StorageModeService storageModeService,
                           @Qualifier("mysqlMenuRepo") IRepository<MenuItem> mysqlRepo,
                           @Qualifier("fileMenuRepo") IRepository<MenuItem> fileRepo,
                           @Qualifier("memoryMenuRepo") IRepository<MenuItem> memoryRepo,
                           OrderService orderService) {
        this.storageModeService = storageModeService;
        this.mysqlRepo = mysqlRepo;
        this.fileRepo = fileRepo;
        this.memoryRepo = memoryRepo;
        this.orderService = orderService;
    }

    private IRepository<MenuItem> currentRepo() {
        String mode = Objects.requireNonNullElse(storageModeService.getCurrentMode(), "mysql");
        return switch (mode) {
            case "memory" -> memoryRepo;
            case "file" -> fileRepo;
            default -> mysqlRepo;
        };
    }

    public List<MenuItem> getAll() {
        return currentRepo().findAll();
    }

    public MenuItem getById(String id) {
        return currentRepo().findById(id);
    }

    public MenuItem changePrice(String id, double newPrice) {

        validatePrice(newPrice);
        MenuItem item = currentRepo().findById(id);
        if (item == null) {
            throw new BusinessValidationException("Menu item not found!");
        }

        if (Double.compare(item.getPrice(), newPrice) != 0 && isUsedInOpenOrder(id)) {
            throw new BusinessValidationException("price", "Cannot change the price of a menu item used in an open order!");
        }

        item.setPrice(newPrice);

        return currentRepo().save(item);
    }


    public MenuItem addNewMenuItem(String name, double price) {

        validateName(name);
        validatePrice(price);

        for (MenuItem existing : currentRepo().findAll()) {
            if (existing.getName().trim().equalsIgnoreCase(name.trim())) {
                throw new BusinessValidationException("name", "A menu item with this name already exists!");
            }
        }// nume unic in meniu

        MenuItem item = new MenuItem(name, price);
        return currentRepo().save(item);
    }

    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new BusinessValidationException("name", "The item needs a name!");
        }
    }

    private void validatePrice(double price) {
        if (price <= 0) {
            throw new BusinessValidationException("price", "Price must be greater than 0!");
        }
    }

    public MenuItem deleteMenuItem(String menuItemId) {
        MenuItem menuItem = currentRepo().findById(menuItemId);
        if (menuItem == null)
            throw new BusinessValidationException("Menu item not found!");

        for (Order order : orderService.getAllOrders()) {
            if (order.getOrderLines() != null && order.getStatus() == Order.Status.OPEN) {
                for (OrderLine line : order.getOrderLines()) {
                    if (menuItemId.equals(line.getMenuItemId())) {
                        throw new BusinessValidationException("Cannot delete menu item because it is used in an open order!");
                    }
                }
            }
        }
        currentRepo().delete(menuItem);
        return menuItem;
    }

    public MenuItem update(MenuItem menuItem) {
        MenuItem existingItem = currentRepo().findById(menuItem.getId());
        if (existingItem == null) {
            throw new BusinessValidationException("Menu item not found!");
        }


        validateName(menuItem.getName());
        validatePrice(menuItem.getPrice());


        if (Double.compare(existingItem.getPrice(), menuItem.getPrice()) != 0
                && isUsedInOpenOrder(menuItem.getId())) {
            throw new BusinessValidationException("price", "Cannot change the price of a menu item used in an open order!");
        }


        for (MenuItem other : currentRepo().findAll()) {
            if (!other.getId().equals(menuItem.getId())
                    && other.getName().trim().equalsIgnoreCase(menuItem.getName().trim())) {
                throw new BusinessValidationException("name", "Another menu item with this name already exists!");
            }
        }
        currentRepo().save(menuItem);
        return menuItem;
    }


    private boolean isUsedInOpenOrder(String menuItemId) {
        for (Order order : orderService.getAllOrders()) {
            if (order.getOrderLines() != null && order.getStatus() == Order.Status.OPEN) {
                for (OrderLine line : order.getOrderLines()) {
                    if (menuItemId.equals(line.getMenuItemId())) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public List<MenuItem> getFilteredAndSortedMenuItems(String name,
                                                        Double minPrice,
                                                        Double maxPrice,
                                                        String sortBy,
                                                        String sortDir) {
        List<MenuItem> result = new ArrayList<>();
        for (MenuItem m : currentRepo().findAll()) {
            // 1. Filtru Name
            if (name != null && !name.isBlank()) {
                if (m.getName() == null ||
                        !m.getName().toLowerCase().contains(name.trim().toLowerCase())) {
                    continue;
                }
            }

            // 2. Filtru Preț minim / maxim
            if (minPrice != null && m.getPrice() < minPrice) {
                continue;
            }
            if (maxPrice != null && m.getPrice() > maxPrice) {
                continue;
            }

            result.add(m);
        }

        // Sortare
        String field = (sortBy == null || sortBy.isBlank()) ? "id" : sortBy;
        boolean desc = "desc".equalsIgnoreCase(sortDir);

        Comparator<MenuItem> comparator = switch (field) {
            case "name" -> Comparator.comparing(
                    m -> m.getName() != null ? m.getName() : "",
                    String.CASE_INSENSITIVE_ORDER
            );
            case "price" -> Comparator.comparingDouble(MenuItem::getPrice);
            default -> Comparator.comparing(
                    m -> m.getId() != null ? m.getId() : "",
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