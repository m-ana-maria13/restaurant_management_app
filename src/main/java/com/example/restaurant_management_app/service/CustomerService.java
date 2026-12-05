package com.example.restaurant_management_app.service;


import com.example.restaurant_management_app.model.Bill;
import com.example.restaurant_management_app.model.Customer;
import com.example.restaurant_management_app.model.MenuItem;
import com.example.restaurant_management_app.model.Order;
import com.example.restaurant_management_app.repository.IRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import com.example.restaurant_management_app.repository.CustomerRepository;

import java.util.List;

@Service
public class CustomerService {
    private final StorageModeService storageModeService;
    private final IRepository<Customer> mysqlRepo;
    private final IRepository<Customer> fileRepo;
    private final IRepository<Customer> memoryRepo;

    @Autowired
    public CustomerService(StorageModeService storageModeService,
                           @Qualifier("mysqlCustomerRepo") IRepository<Customer> mysqlRepo,
                           @Qualifier("fileCustomerRepo") IRepository<Customer> fileRepo,
                           @Qualifier("memoryCustomerRepo") IRepository<Customer> memoryRepo){
        this.storageModeService = storageModeService;
        this.mysqlRepo = mysqlRepo;
        this.fileRepo = fileRepo;
        this.memoryRepo = memoryRepo;

    }

    private IRepository<Customer> currentRepo() {
        return switch (storageModeService.getCurrentMode()) {
            case "memory" -> memoryRepo;
            case "file" -> fileRepo;
            default -> mysqlRepo;
        };
    }




    public Customer registerCustomer(Customer customer){
        if(customer==null || customer.getId()==null){
            throw new IllegalArgumentException("Client invalid");
        }
        if(customer.getDiscount()<0 || customer.getDiscount()>70){
            throw new IllegalArgumentException("Discount between 0%-70%");
        }

        return currentRepo().save(customer);
    }


    public Customer updateDiscount(String customerId, int discount){
        Customer customer= currentRepo().findById(customerId);
        if(customer==null ){
            throw new IllegalArgumentException("Client not found!");
        }
        if(discount<0 || discount>70){
            throw new IllegalArgumentException("Discount between 0%-70%");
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

    public Customer deleteCustomer(String CustomerId){
        if(CustomerId == null)
            throw new IllegalArgumentException("Id null!");

       Customer customer = currentRepo().findById(CustomerId);
        if(customer == null)
            throw new IllegalArgumentException("Invalid id!");

       currentRepo().delete(customer);
        return customer;
    }

    public Customer update(Customer customer){
        currentRepo().save(customer);
        return customer;
    }

}
