package com.example.restaurant_management_app.repository;

import com.example.restaurant_management_app.model.Bill;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


interface JpaBillRepository extends JpaRepository<Bill, String> {
    //generează automat tot codul SQL în spate la pornirea aplicației.
    //neaparat private!
}

@Configuration
public class BillRepository{

    @Bean("memoryBillRepo")
    public IRepository<Bill> memoryBillRepository() {
        return new InMemoryRepository<Bill>() {
            @Override
            public String getId(Bill entity) {
                return entity.getId();
            }
        };
    }
    @Bean("mysqlBillRepo")
    public IRepository<Bill> mysqlBillRepository(@Autowired(required = false) JpaBillRepository jpaBillRepository){
        return new MySQLRepository<Bill>(jpaBillRepository) {
            @Override
            public String getId(Bill entity) {
                return entity.getId();
            }
        };
    }


    @Bean("fileBillRepo")
    public IRepository<Bill> fileBillRepository(){
        return new InFileRepository<Bill>("src/main/resources/data/bills.json", Bill.class) {
            @Override
            public String getId(Bill entity) {
                return entity.getId();
            }
        };
    }



}

