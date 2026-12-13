package com.example.restaurant_management_app.controller;

import com.example.restaurant_management_app.exception.BusinessValidationException;
import com.example.restaurant_management_app.model.Order;
import com.example.restaurant_management_app.model.Table;
import com.example.restaurant_management_app.service.TableService;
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
@RequestMapping("/table")
public class TableController {
    public final TableService tableService;

    @Autowired
    public TableController(TableService service) {
        this.tableService = service;
    }

    @GetMapping
    public String getAllTables(@RequestParam(required = false) String id,
                               @RequestParam(required = false) Integer minPeople,
                               @RequestParam(required = false) Integer maxPeople,
                               @RequestParam(required = false) String status,
                               @RequestParam(required = false, defaultValue = "id") String sortBy,
                               @RequestParam(required = false, defaultValue = "asc") String sortDir,
                               Model model) {
        model.addAttribute("tables", tableService.getFilteredAndSortedTables(
                id, minPeople, maxPeople, status, sortBy, sortDir
        ));
        model.addAttribute("id", id);
        model.addAttribute("minPeople", minPeople);
        model.addAttribute("maxPeople", maxPeople);
        model.addAttribute("status", status);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        return "table/index";
    }

    @GetMapping("/new")
    public String showForm(Model model) {
        Table table = new Table();
        table.setId(null);
        model.addAttribute("table", table);
        model.addAttribute("isEdit", false);
        return "table/form";
    }

    @PostMapping
    public String createTable(@Valid @ModelAttribute("table") Table table,
                              BindingResult bindingResult,
                              Model model) {
        table.setId(null);
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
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
            model.addAttribute("isEdit", false);
            return "table/form";
        }
        return "redirect:/table";
    }

    @PostMapping("/{id}/delete")
    public String deleteTable(@PathVariable("id") String id,
                              RedirectAttributes redirectAttributes) {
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
        List<Order> tableOrders = table.getOrders();
        model.addAttribute("table", table);
        model.addAttribute("orders", tableOrders);
        return "table/details";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable String id, Model model) {
        Table table = tableService.getTableById(id);
        model.addAttribute("table", table);
        model.addAttribute("isEdit", true);
        return "table/form";
    }

    @PostMapping("/edit")
    public String updateTable(@Valid @ModelAttribute("table") Table table,
                              BindingResult bindingResult,
                              Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", true);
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
            model.addAttribute("isEdit", true);
            return "table/form";
        }
        return "redirect:/table";
    }
}