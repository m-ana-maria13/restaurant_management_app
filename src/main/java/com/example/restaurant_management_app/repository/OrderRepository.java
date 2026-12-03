package com.example.restaurant_management_app.repository;

import com.example.restaurant_management_app.model.Bill;
import com.example.restaurant_management_app.model.Chef;
import com.example.restaurant_management_app.model.Order;
import com.example.restaurant_management_app.model.Table;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
@Profile("mysql")
interface JpaOrderRepository extends JpaRepository<Order,String> {}

@Configuration
public class OrderRepository {

    @Bean("memoryOrderRepo")
    public IRepository<Order> memoryOrderRepository() {
        return new InMemoryRepository<Order>() {
            @Override
            public String getId(Order order) {
                return order.getId();
            }
        };
    }

    @Bean("mysqlOrderRepo")
    public IRepository<Order> mysqlOrderRepository(@Autowired(required = false) JpaOrderRepository jpaOrderRepository) {
        return new MySQLRepository<Order>(jpaOrderRepository) {
            @Override
            public String getId(Order order) {
                return order.getId();
            }
        };
    }

    @Bean("fileOrderRepo")
    public IRepository<Order> fileOrderRepository() {
        return new InFileRepository<Order>("src/main/resources/data/orders.json", Order.class) {
            @Override
            public String getId(Order order) {
                return order.getId();
            }
        };
    }
}