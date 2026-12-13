package com.example.restaurant_management_app.controller;

import com.example.restaurant_management_app.exception.BusinessValidationException;
import com.example.restaurant_management_app.model.Bill;
import com.example.restaurant_management_app.model.Order;
import com.example.restaurant_management_app.service.BillService;
import com.example.restaurant_management_app.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/bill")
public class BillController {
    private final BillService billService;
    private final OrderService orderService;

    @Autowired
    public BillController(BillService billService, OrderService orderService) {
        this.billService = billService;
        this.orderService = orderService;
    }
//
//    @GetMapping
//    public String getAllBills(Model model) {
//        List<Bill> bills = billService.getAllBills();
//        Map<String, String> billStatuses = new HashMap<>();
//        for (Bill bill : bills) {
//            Order order = orderService.getOrderById(bill.getOrderId());
//            billStatuses.put(bill.getId(), order != null ? order.getStatus().name() : "CLOSED");
//        }
//        model.addAttribute("bills", bills);
//        model.addAttribute("billStatuses", billStatuses);
//        return "bill/index";
//    }

    @GetMapping("/new")
    public String showForm(Model model) {
        Bill bill = new Bill();
        bill.setId(null);
        model.addAttribute("bill", bill);
        model.addAttribute("isEdit", false);
        return "bill/form";
    }

    @PostMapping
    public String saveBill(@Valid @ModelAttribute("bill") Bill bill,
                           BindingResult bindingResult,
                           Model model) {
        bill.setId(null);
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "bill/form";
        }
        try {
            billService.generateBill(bill.getOrderId());
        } catch (BusinessValidationException e) {
            if (e.getField() != null) {
                bindingResult.rejectValue(e.getField(), "error.object", e.getMessage());
            } else {
                model.addAttribute("businessError", e.getMessage());
            }
            model.addAttribute("isEdit", false);
            return "bill/form";
        }
        return "redirect:/bill";
    }

    @PostMapping("/{id}/delete")
    public String deleteBill(@PathVariable("id") String id,
                             RedirectAttributes redirectAttributes) {
        try {
            billService.deleteBill(id);
        } catch (BusinessValidationException e) {
            redirectAttributes.addFlashAttribute("businessError", e.getMessage());
        }
        return "redirect:/bill";
    }

    @GetMapping("/details/{id}")
    public String showDetails(@PathVariable String id, Model model) {
        Bill bill = billService.getBillById(id);
        Order order = orderService.getOrderById(bill.getOrderId());

        model.addAttribute("bill", bill);
        model.addAttribute("billStatus", order != null ? order.getStatus().name() : "UNKNOWN");
        model.addAttribute("order", order);

        return "bill/details";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable String id, Model model) {
        Bill bill = billService.getBillById(id);

        model.addAttribute("bill", bill);
        model.addAttribute("isEdit", true);

        return "bill/form";
    }

    @PostMapping("/edit")
    public String updateBill(@Valid @ModelAttribute("bill") Bill bill,
                             BindingResult bindingResult,
                             Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", true);
            return "bill/form";
        }
        try {
            billService.update(bill);
        } catch (BusinessValidationException e) {
            if (e.getField() != null) {
                bindingResult.rejectValue(e.getField(), "error.object", e.getMessage());
            } else {
                model.addAttribute("businessError", e.getMessage());
            }
            model.addAttribute("isEdit", true);
            return "bill/form";
        }
        return "redirect:/bill";
    }

    @PostMapping("/{id}/pay")
    public String payBill(@PathVariable("id") String orderId,
                          RedirectAttributes redirectAttributes) {
        try {
            billService.payBill(orderId);
        } catch (BusinessValidationException e) {
            redirectAttributes.addFlashAttribute("businessError", e.getMessage());
        }
        return "redirect:/bill";
    }

    @GetMapping
    public String getAllBills(@RequestParam(required = false) String orderId,
                              @RequestParam(required = false) Double minAmount,
                              @RequestParam(required = false) Double maxAmount,
                              @RequestParam(required = false) String status,
                              @RequestParam(defaultValue = "id") String sortBy,
                              @RequestParam(defaultValue = "asc") String sortDir,
                              Model model) {
        List<Bill> bills = billService.getFilteredAndSortedBills(orderId, minAmount, maxAmount, status, sortBy, sortDir);
        Map<String, String> billStatuses = new HashMap<>();
        for (Bill bill : bills) {
            Order order = orderService.getOrderById(bill.getOrderId());
            billStatuses.put(bill.getId(), order != null ? order.getStatus().name() : "CLOSED");
        }
        model.addAttribute("bills", bills);
        model.addAttribute("billStatuses", billStatuses);
        model.addAttribute("orderId", orderId);
        model.addAttribute("minAmount", minAmount);
        model.addAttribute("maxAmount", maxAmount);
        model.addAttribute("status", status);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        return "bill/index";
    }
}