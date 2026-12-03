package com.example.restaurant_management_app.repository;

import com.example.restaurant_management_app.model.Table;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.JpaRepository;
interface JpaTableRepository extends JpaRepository<Table,String> {}

@Configuration
public class TableRepository {

    @Bean("memoryTableRepo")
    public IRepository<Table> memoryTableRepository(){
        return new InMemoryRepository<Table>(){
            @Override
            public String getId(Table table) {
                return table.getId();
            }
        };
    }


       @Bean("mysqlTableRepo")
       public IRepository<Table>mysqlTableRepository(@Autowired(required = false) JpaTableRepository jpaTableRepository){
        return new MySQLRepository<Table>(jpaTableRepository) {
            @Override
            public String getId(Table table) {
                return table.getId();
            }
        };
       }


    @Bean("fileTableRepo")
    public IRepository<Table> fileTableRepository() {
        return new InFileRepository<Table>("src/main/resources/data/tables.json", Table.class) {
            @Override
            public String getId(Table table) {
                return table.getId();
            }
        };
    }
}



