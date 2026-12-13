package com.example.restaurant_management_app.controller;

import com.example.restaurant_management_app.exception.BusinessValidationException;
import com.example.restaurant_management_app.model.Chef;
import com.example.restaurant_management_app.model.Staff;
import com.example.restaurant_management_app.service.ChefService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/chef")
public class ChefController {

    private final ChefService chefService;

    @Autowired
    public ChefController(ChefService chefService) {
        this.chefService = chefService;
    }

//    @GetMapping
//    public String getAllChefs(Model model) {
//        model.addAttribute("chefs", chefService.getAll());
//        return "chef/index";
//    }

    @GetMapping("/new")
    public String showForm(Model model) {
        Chef chef = new Chef();
        chef.setId(null);
        model.addAttribute("chef", chef);
        model.addAttribute("isEdit", false);
        return "chef/form";
    }

    @PostMapping
    public String saveChef(@Valid @ModelAttribute("chef") Chef chef,
                           BindingResult bindingResult,
                           Model model) {
        chef.setId(null);
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "chef/form";
        }
        try {
            chefService.saveChef(chef.getName(), chef.getSpecialization());
        } catch (BusinessValidationException e) {
            if (e.getField() != null) {
                bindingResult.rejectValue(e.getField(), "error.object", e.getMessage());
            } else {
                model.addAttribute("businessError", e.getMessage());
            }
            model.addAttribute("isEdit", false);
            return "chef/form";
        }
        return "redirect:/chef";
    }

    @PostMapping("/{id}/delete")
    public String deleteChef(@PathVariable("id") String id,
                             RedirectAttributes redirectAttributes) {
        try {
            chefService.deleteChef(id);
        } catch (BusinessValidationException e) {
            redirectAttributes.addFlashAttribute("businessError", e.getMessage());
        }
        return "redirect:/chef";
    }

    @GetMapping("/details/{id}")
    public String showDetails(@PathVariable String id, Model model) {
        Chef chef = chefService.getById(id);
        model.addAttribute("chef", chef);
        return "chef/details";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable String id, Model model) {
        Chef chef = chefService.getById(id);
        model.addAttribute("chef", chef);
        model.addAttribute("isEdit", true);
        return "chef/form";
    }

    @PostMapping("/edit")
    public String updateChef(@Valid @ModelAttribute("chef") Chef chef,
                             BindingResult bindingResult,
                             Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", true);
            return "chef/form";
        }
        try {
            Chef existingChef = chefService.getById(chef.getId());
            if (existingChef != null) {
                existingChef.setName(chef.getName());
                existingChef.setSpecialization(chef.getSpecialization());
                chefService.update(existingChef);
            } else {
                chefService.update(chef);
            }
        } catch (BusinessValidationException e) {
            if (e.getField() != null) {
                bindingResult.rejectValue(e.getField(), "error.object", e.getMessage());
            } else {
                model.addAttribute("businessError", e.getMessage());
            }
            model.addAttribute("isEdit", true);
            return "chef/form";
        }
        return "redirect:/chef";
    }
    @GetMapping
    public String getAllChefs(@RequestParam(required = false) String name,
                              @RequestParam(required = false) String specialization,
                              @RequestParam(required = false) Staff.Status status,
                              @RequestParam(defaultValue = "id") String sortBy,
                              @RequestParam(defaultValue = "asc") String sortDir,
                              Model model) {
        model.addAttribute("chefs", chefService.getFilteredAndSortedChefs(name, specialization, status, sortBy, sortDir));
        model.addAttribute("name", name);
        model.addAttribute("specialization", specialization);
        model.addAttribute("status", status);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        return "chef/index";
    }
}