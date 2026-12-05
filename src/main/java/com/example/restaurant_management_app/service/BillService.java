package com.example.restaurant_management_app.service;


import com.example.restaurant_management_app.model.*;
import com.example.restaurant_management_app.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BillService {
    private final StorageModeService storageModeService;
    private final IRepository<Bill> mysqlRepo;
    private final IRepository<Bill> fileRepo;
    private final IRepository<Bill> memoryRepo;

    private final OrderService orderService;
    private final MenuItemService menuItemService;
    private final CustomerService customerService;



    public BillService(StorageModeService storageModeService,
                       @Qualifier("mysqlBillRepo") IRepository<Bill> mysqlRepo,
                       @Qualifier("fileBillRepo") IRepository<Bill> fileRepo,
                       @Qualifier("memoryBillRepo") IRepository<Bill> memoryRepo,
                       OrderService orderService,
                       MenuItemService menuItemService,
                       CustomerService customerService){
        this.storageModeService = storageModeService;
        this.mysqlRepo = mysqlRepo;
        this.fileRepo = fileRepo;
        this.memoryRepo = memoryRepo;
        this.orderService=orderService;
        this.menuItemService=menuItemService;
        this.customerService=customerService;

    }

    private IRepository<Bill> currentRepo() {
        return switch (storageModeService.getCurrentMode()) {
            case "memory" -> memoryRepo;
            case "file" -> fileRepo;
            default -> mysqlRepo;
        };
    }


    public Bill generateBill(String orderId){
        Order order=orderService.getOrderById(orderId);
        if(order==null){
            throw new IllegalArgumentException("Order not found!");
        }
        double subtotal=0.0;
        if(order.getOrderLines() != null){
            for(OrderLine line : order.getOrderLines()){
                MenuItem item= menuItemService.getById(line.getMenuItemId());
                if(item != null){
                    subtotal += (item.getPrice()*line.getQuantity());
                }
            }
        }
        double discount=0.0;
        if(order.getCustomerId() != null){
            Customer customer= customerService.getCustomerById(order.getCustomerId());
            if ( customer!=null && customer.getDiscount()>0){
                discount= customer.getDiscount();
            }
        }

        double total= subtotal-((discount/100)*subtotal);
        Bill bill= new Bill(orderId,total);
        return currentRepo().save(bill);
    }



    public Order payBill(String orderId){
        if(orderId==null){
            throw new IllegalArgumentException("OrderId null!");
        }

       return orderService.closeOrder(orderId);

    }
//cand generazi un bill sa se inchida si order cu verificare, Daca order e deja inchis sa apara un pop up. (in close order facut)


    public Bill getBillById(String id){
        return currentRepo().findById(id);
    }

    public List<Bill> getAllBills(){
        return currentRepo().findAll();
    }

    public Bill deleteBill(String billId){
        if(billId == null)
            throw new IllegalArgumentException("Id null!");

        Bill bill = currentRepo().findById(billId);
        if(bill == null)
            throw new IllegalArgumentException("Invalid id!");

        currentRepo().delete(bill);
        return bill;
    }

    public Bill update(Bill bill){
        Order orderVerify= orderService.getOrderById(bill.getOrderId());
        if(orderVerify.getStatus() == Order.Status.CLOSED){
            throw new IllegalArgumentException("Cannot assign bill to a closed Order ");
        }

        for(Bill oneBill : currentRepo().findAll()){
            if(oneBill.getOrderId().equals(bill.getOrderId())){
                throw new IllegalArgumentException("Cannot assign the bill to an order that's already assigned to another bill!");
            }
        }

        for(Order order: orderService.getAllOrders()){
            if(order.getId().equals(bill.getOrderId()) && order.getStatus()!= Order.Status.CLOSED){
                Bill temporaryBill= generateBill(order.getId());
                bill.setTotalAmount(temporaryBill.getTotalAmount());
                deleteBill(temporaryBill.getId());
            }
        }

        currentRepo().save(bill);
        return bill;
    }
}
