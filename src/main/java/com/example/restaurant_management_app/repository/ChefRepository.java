package com.example.restaurant_management_app.repository;

import com.example.restaurant_management_app.model.Bill;
import com.example.restaurant_management_app.model.Chef;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

interface JpaChefRepository extends JpaRepository<Chef,String>{}


@Configuration
public class ChefRepository{

    @Bean("memoryChefRepo")
    public IRepository<Chef> InMemoryChefRepository(){
       return new InMemoryRepository<Chef>() {
           @Override
           public String getId(Chef entity) {
               return entity.getId();
           }
       };
    }

    @Bean("mysqlChefRepo")
    public IRepository<Chef> mysqlBillRepository(@Autowired(required = false) JpaChefRepository jpaChefRepository){
        return new MySQLRepository<Chef>(jpaChefRepository){

            @Override
            public String getId(Chef entity) {
                return entity.getId();
            }
        };
    }

    @Bean("fileChefRepo")
    public IRepository<Chef> fileChefRepository(){
        return   new InFileRepository<Chef>("src/main/resources/data/chefs.json", Chef.class) {
            @Override
            public String getId(Chef entity) {
                return entity.getId();
            }
        };
    }


}

