package com.example.restaurant_management_app.repository;

import com.example.restaurant_management_app.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
@Profile("mysql")
interface JpaServerRepository extends JpaRepository<Server,String> {}

@Configuration
public class ServerRepository {

    @Bean("memoryServerRepo")
    public IRepository<Server> memoryServerRepository(){
        return new InMemoryRepository<Server>(){
            @Override
            public String getId(Server server) {
                return server.getId();
            }
        };
    }


    @Bean("mysqlServerRepo")
    public IRepository<Server> mysqlServerRepository(@Autowired(required = false) JpaServerRepository jpaServerRepository){
        return new MySQLRepository<Server>(jpaServerRepository) {
            @Override
            public String getId(Server server) {
                return server.getId();
            }
        };
    }


    @Bean("fileServerRepo")
    public IRepository<Server> fileServerRepository() {
        return new InFileRepository<Server>("src/main/resources/data/servers.json", Server.class) {
            @Override
            public String getId(Server server) {
                return server.getId();
            }
        };
    }
}
