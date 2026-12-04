package com.example.restaurant_management_app.repository;

import com.example.restaurant_management_app.model.Bill;
import com.example.restaurant_management_app.model.MenuItem;
import com.example.restaurant_management_app.model.Order;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
@Profile("mysql")
interface JpaMenuRepository extends JpaRepository<MenuItem,String> {}

@Configuration
public class MenuRepository {

    @Bean("memoryMenuRepo")
    public IRepository<MenuItem> memoryMenuRepository() {
        return new InMemoryRepository<MenuItem>() {
            @Override
            public String getId(MenuItem menu) {
                return menu.getId();
            }
        };
    }

    @Bean("mysqlMenuRepo")
    public IRepository<MenuItem> mysqlMenuRepository(@Autowired(required = false) JpaMenuRepository jpaMenuRepository) {
        return new MySQLRepository<MenuItem>(jpaMenuRepository) {
            @Override
            public String getId(MenuItem menu) {
                return menu.getId();
            }
        };
    }

    @Bean("fileMenuRepo")
    public IRepository<MenuItem> fileMenuRepository() {
        return new InFileRepository<MenuItem>("src/main/resources/data/menu-items.json", MenuItem.class) {
            @Override
            public String getId(MenuItem menu) {
                return menu.getId();
            }
        };
    }
}