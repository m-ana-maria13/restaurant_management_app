package com.example.restaurant_management_app.repository;

import com.example.restaurant_management_app.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
import java.util.List;


interface JpaCustomerRepository extends JpaRepository<Customer,String> {}



@Repository
public class CustomerRepository {

    @Bean("memoryCustomerRepo")
    public IRepository<Customer> memoryCustomerRepo(){
        return new InMemoryRepository<Customer>() {
            @Override
            public String getId(Customer entity) {
                return entity.getId();
            }
        };
    }


    @Bean("mysqlCustomerRepo")
    public IRepository<Customer> mysqlCustomerRepo(@Autowired(required = false) JpaCustomerRepository jpaCustomerRepository ){
        return  new MySQLRepository<Customer>(jpaCustomerRepository) {
            @Override
            public String getId(Customer entity) {
                return entity.getId();
            }
        };
    }

    @Bean("fileCustomerRepo")
    public IRepository<Customer>inFileRepo(){
        return  new InFileRepository<Customer>("src/main/resources/data/customers.json", Customer.class) {
            @Override
            public String getId(Customer entity) {
                return entity.getId();
            }
        };
    }


}


