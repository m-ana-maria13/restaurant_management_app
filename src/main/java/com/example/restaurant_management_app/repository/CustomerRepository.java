package com.example.restaurant_management_app.repository;

import com.example.restaurant_management_app.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;

@Profile("mysql")
interface JpaCustomerRepository extends JpaRepository<Customer,String> {}



@Repository
public class CustomerRepository implements IRepository<Customer>{
    private final IRepository<Customer> repository;
    private final OrderRepository orderRepository;

    public CustomerRepository(OrderRepository orderRepository, @Value("${spring.profiles.active:file}") String activeProfile,
                              @Autowired(required = false) JpaCustomerRepository jpaCustomerRepository ) {
        this.orderRepository = orderRepository;

        if("memory".equalsIgnoreCase(activeProfile)) {
            this.repository = new InMemoryRepository<Customer>() {
                @Override
                public String getId(Customer customer) {
                    return customer.getId();
                }
            };
        }
        else if("mysql".equalsIgnoreCase(activeProfile)){
            this.repository= new MySQLRepository<Customer>(jpaCustomerRepository) {
                @Override
                public String getId(Customer customer){
                    return customer.getId();
                }
            };
        }
        else{
            this.repository= new InFileRepository<Customer>("src/main/resources/data/customers.json", Customer.class){
                @Override
                public String getId(Customer customer){
                    return  customer.getId();
                }
            };
        }



    }



    private void resolveOrders(Customer customer) {
        if (customer.getOrders() == null) return;

        List<Order> fullOrders = new ArrayList<>();

        for (Order order : customer.getOrders()) {
            Order fullOrder = orderRepository.findById(order.getId());
            //extrag id ul si dupa reocnstruiesc intregul obiect
            if (fullOrder != null) {
                fullOrders.add(fullOrder);
            }
        }

        customer.setOrders(fullOrders);
    }

    @Override
    public Customer save(Customer entity) {
        return repository.save(entity);
    }

    @Override
    public List<Customer> findAll() {
        return  repository.findAll();
    }

    @Override
    public Customer findById(String id) {
      return  repository.findById(id);
    }

    @Override
    public Boolean delete(Customer entity) {
        return repository.delete(entity);
    }
}

//    @Override
//    public void assignOrder(String customerId, Order order){
//        Customer customer= findById(customerId);
//        customer.addOrders(order);
//    }

