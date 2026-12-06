package com.example.restaurant_management_app.controller;

import com.example.restaurant_management_app.exception.BusinessValidationException;
import com.example.restaurant_management_app.model.Bill;
import com.example.restaurant_management_app.model.Chef;
import com.example.restaurant_management_app.model.Customer;
import com.example.restaurant_management_app.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/customer")
public class CustomerController {

    private final CustomerService customerService;

    @Autowired
    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }


    @GetMapping
    public String getAllCustomers(Model model){
        model.addAttribute("customers",customerService.getAllCustomers()) ;
        return "customer/index";
    }


    @GetMapping("/new")
    public String showForm(Model model){
        model.addAttribute("customer",new Customer()) ;
        return "customer/form";
    }

    @PostMapping
    public String saveCustomer(@Valid @ModelAttribute("customer") Customer customer,
                               BindingResult bindingResult,
                               Model model) {
        if (bindingResult.hasErrors()) {
            return "customer/form";
        }
        try {
            Customer newCustomer = new Customer(customer.getName(), new ArrayList<>(), customer.getDiscount());
            customerService.registerCustomer(newCustomer);
        } catch (BusinessValidationException e) {
            if (e.getField() != null) {
                bindingResult.rejectValue(e.getField(), "error.object", e.getMessage());
            } else {
                model.addAttribute("businessError", e.getMessage());
            }
            return "customer/form";
        }
        return "redirect:/customer";
    }

    @PostMapping("/{id}/delete")
    public String deleteCustomer(@PathVariable("id") String id,
                                 RedirectAttributes redirectAttributes) {
        try {
            customerService.deleteCustomer(id);
        } catch (BusinessValidationException e) {
            redirectAttributes.addFlashAttribute("businessError", e.getMessage());
        }
        return "redirect:/customer";
    }



    @GetMapping("/details/{id}")
    public String showDetails(@PathVariable String id, Model model) {
        Customer customer= customerService.getCustomerById(id);

        model.addAttribute("customer", customer);

        return "customer/details";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable String id, Model model) {
        Customer customer= customerService.getCustomerById(id);

        model.addAttribute("customer", customer);

        return "customer/form";
    }


    @PostMapping("/edit")
    public String updateCustomer(@Valid @ModelAttribute("customer") Customer customer,
                                 BindingResult bindingResult,
                                 Model model) {
        if (bindingResult.hasErrors()) {
            return "customer/form";
        }
        try {
            Customer existingCustomer = customerService.getCustomerById(customer.getId());
            if (existingCustomer != null) {
                existingCustomer.setName(customer.getName());
                existingCustomer.setDiscount(customer.getDiscount());
                customerService.update(existingCustomer);
            } else {
                customerService.update(customer);
            }
        } catch (BusinessValidationException e) {
            if (e.getField() != null) {
                bindingResult.rejectValue(e.getField(), "error.object", e.getMessage());
            } else {
                model.addAttribute("businessError", e.getMessage());
            }
            return "customer/form";
        }
        return "redirect:/customer";
    }
}

