package com.example.restaurant_management_app.controller;

import com.example.restaurant_management_app.exception.BusinessValidationException;
import com.example.restaurant_management_app.model.Bill;
import com.example.restaurant_management_app.model.MenuItem;
import com.example.restaurant_management_app.model.Order;
import com.example.restaurant_management_app.model.Table;
import com.example.restaurant_management_app.service.TableService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/table")
public class TableController {
    public final TableService tableService;

    @Autowired
    public TableController(TableService service){
        this.tableService = service;
    }


    @GetMapping
    public String getAllTables(Model model){
        model.addAttribute("tables", tableService.getAllTables()) ;
        return "table/index";
    }


    @GetMapping("/new")
    public String showForm(Model model){
        model.addAttribute("table", new Table());
        return "table/form";
    }


    @PostMapping
    public String createTable(@Valid @ModelAttribute("table") Table table,
                              BindingResult bindingResult,
                              Model model) {
        if (bindingResult.hasErrors()) {
            return "table/form";
        }
        try {
            tableService.addNewTable(new ArrayList<>(), table.getNumberPeople());
        } catch (BusinessValidationException e) {
            if (e.getField() != null) {
                bindingResult.rejectValue(e.getField(), "error.object", e.getMessage());
            } else {
                model.addAttribute("businessError", e.getMessage());
            }
            return "table/form";
        }
        return "redirect:/table";
    }


    @PostMapping("/{id}/delete")
    public String deleteTable(@PathVariable("id") String id,
                              org.springframework.web.servlet.mvc.support.RedirectAttributes redirectAttributes) {
        try {
            tableService.deleteTable(id);
        } catch (BusinessValidationException e) {
            redirectAttributes.addFlashAttribute("businessError", e.getMessage());
        }
        return "redirect:/table";
    }

    @GetMapping("/details/{id}")
    public String showDetails(@PathVariable String id, Model model) {
        Table table = tableService.getTableById(id);

        model.addAttribute("table",table);

        return "table/details";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable String id, Model model) {
        Table table = tableService.getTableById(id);

        model.addAttribute("table", table);

        return "table/form";
    }

    @PostMapping("/edit")
    public String updateTable(@Valid @ModelAttribute("table") Table table,
                              BindingResult bindingResult,
                              Model model) {
        if (bindingResult.hasErrors()) {
            return "table/form";
        }
        try {
            Table existingTable = tableService.getTableById(table.getId());
            if (existingTable != null) {
                existingTable.setNumberPeople(table.getNumberPeople());
                tableService.update(existingTable);
            } else {
                tableService.update(table);
            }
        } catch (BusinessValidationException e) {
            if (e.getField() != null) {
                bindingResult.rejectValue(e.getField(), "error.object", e.getMessage());
            } else {
                model.addAttribute("businessError", e.getMessage());
            }
            return "table/form";
        }
        return "redirect:/table";
    }



}
