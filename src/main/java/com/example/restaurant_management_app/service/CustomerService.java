package com.example.restaurant_management_app.service;


import com.example.restaurant_management_app.exception.BusinessValidationException;
import com.example.restaurant_management_app.model.Customer;
import com.example.restaurant_management_app.model.Order;
import com.example.restaurant_management_app.repository.IRepository;
import com.example.restaurant_management_app.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class CustomerService {
    private final StorageModeService storageModeService;
    private final IRepository<Customer> mysqlRepo;
    private final IRepository<Customer> fileRepo;
    private final IRepository<Customer> memoryRepo;
    private final OrderService orderService;

    @Autowired
    public CustomerService(StorageModeService storageModeService,
                           @Qualifier("mysqlCustomerRepo") IRepository<Customer> mysqlRepo,
                           @Qualifier("fileCustomerRepo") IRepository<Customer> fileRepo,
                           @Qualifier("memoryCustomerRepo") IRepository<Customer> memoryRepo,
                           OrderService orderService){
        this.storageModeService = storageModeService;
        this.mysqlRepo = mysqlRepo;
        this.fileRepo = fileRepo;
        this.memoryRepo = memoryRepo;
        this.orderService = orderService;

    }

    private IRepository<Customer> currentRepo() {
        return switch (storageModeService.getCurrentMode()) {
            case "memory" -> memoryRepo;
            case "file" -> fileRepo;
            default -> mysqlRepo;
        };
    }




    public Customer registerCustomer(Customer customer){
        if (customer == null) {
            throw new BusinessValidationException("Invalid customer!");
        }

        for (Customer existing : currentRepo().findAll()) {
            if (existing.getName() != null
                    && existing.getName().trim().equalsIgnoreCase(customer.getName().trim())) {
                throw new BusinessValidationException("name", "A customer with this name already exists!");
            }
        }

        return currentRepo().save(customer);
    }


    public Customer updateDiscount(String customerId, int discount){
        Customer customer= currentRepo().findById(customerId);
        if(customer==null ){
            throw new BusinessValidationException("Customer not found!");
        }

        customer.setDiscount(discount);
        return currentRepo().save(customer);
    }



    public Customer getCustomerById(String customerId){
        return currentRepo().findById(customerId);
    }

    public List<Customer> getAllCustomers(){
        return currentRepo().findAll();
    }

    public Customer deleteCustomer(String customerId) {
        Customer customer = currentRepo().findById(customerId);
        if (customer == null) {
            throw new BusinessValidationException("Customer not found!");
        }

        List<Order> allOrders = orderService.getAllOrders();

        // 1. Blocăm ștergerea dacă există cel puțin o comandă OPEN
        for (Order order : allOrders) {
            if (customerId.equals(order.getCustomerId()) && order.getStatus() == Order.Status.OPEN) {
                throw new BusinessValidationException("Cannot delete customer because they have an open order!");
            }
        }

        // 2. Pentru comenzile CLOSED, punem customerId pe null înainte să ștergem clientul
        for (Order order : allOrders) {
            if (customerId.equals(order.getCustomerId()) && order.getStatus() == Order.Status.CLOSED) {
                order.setCustomerId(null);
                orderService.saveDirect(order);
            }
        }

        currentRepo().delete(customer);
        return customer;
    }


    public Customer update(Customer customer){
        Customer existingCustomer = currentRepo().findById(customer.getId());
        if (existingCustomer == null) {
            throw new BusinessValidationException("Customer not found!");
        }

        for (Customer other : currentRepo().findAll()) {
            if (!other.getId().equals(customer.getId())
                    && other.getName() != null
                    && other.getName().trim().equalsIgnoreCase(customer.getName().trim())) {
                throw new BusinessValidationException("name", "Another customer with this name already exists!");
            }
        }

        currentRepo().save(customer);
        return customer;
    }

    public List<Customer> getFilteredAndSortedCustomers(String name,
                                                        Double minDiscount,
                                                        Double maxDiscount,
                                                        Boolean hasOrders,
                                                        String sortBy,
                                                        String sortDir) {
        List<Customer> result = new ArrayList<>();
        for (Customer c : currentRepo().findAll()) {
            // 1. Filtru Name
            if (name != null && !name.isBlank()) {
                if (c.getName() == null ||
                        !c.getName().toLowerCase().contains(name.trim().toLowerCase())) {
                    continue;
                }
            }

            // 2. Filtru Discount minim / maxim
            if (minDiscount != null && c.getDiscount() < minDiscount) {
                continue;
            }
            if (maxDiscount != null && c.getDiscount() > maxDiscount) {
                continue;
            }

            // 3. Filtru Has Orders (Yes / No)
            if (hasOrders != null) {
                int orderCount = (c.getOrders() != null) ? c.getOrders().size() : 0;
                if (hasOrders && orderCount == 0) {
                    continue;
                }
                if (!hasOrders && orderCount > 0) {
                    continue;
                }
            }

            result.add(c);
        }

        // Sortare
        String field = (sortBy == null || sortBy.isBlank()) ? "id" : sortBy;
        boolean desc = "desc".equalsIgnoreCase(sortDir);

        Comparator<Customer> comparator = switch (field) {
            case "name" -> Comparator.comparing(
                    c -> c.getName() != null ? c.getName() : "",
                    String.CASE_INSENSITIVE_ORDER
            );
            case "discount" -> Comparator.comparingDouble(Customer::getDiscount);
            case "orders" -> Comparator.comparingInt(
                    c -> c.getOrders() != null ? c.getOrders().size() : 0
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
