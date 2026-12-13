package com.example.restaurant_management_app.controller;

import com.example.restaurant_management_app.exception.BusinessValidationException;
import com.example.restaurant_management_app.model.MenuItem;
import com.example.restaurant_management_app.service.MenuItemService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/menuItem")
public class MenuItemController {

    private final MenuItemService menuItemService;

    @Autowired
    public MenuItemController(MenuItemService menuItemService) {
        this.menuItemService = menuItemService;
    }

//    @GetMapping
//    public String getAllMenuItems(Model model) {
//        model.addAttribute("menuItems", menuItemService.getAll());
//        return "menuItem/index";
//    }

    @GetMapping("/new")
    public String showForm(Model model) {
        MenuItem menuItem = new MenuItem();
        menuItem.setId(null);
        model.addAttribute("menuItem", menuItem);
        model.addAttribute("isEdit", false);
        return "menuItem/form";
    }

    @PostMapping
    public String saveMenuItem(@Valid @ModelAttribute("menuItem") MenuItem menuItem,
                               BindingResult bindingResult,
                               Model model) {
        menuItem.setId(null);
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "menuItem/form";
        }
        try {
            menuItemService.addNewMenuItem(menuItem.getName(), menuItem.getPrice());
        } catch (BusinessValidationException e) {
            if (e.getField() != null) {
                bindingResult.rejectValue(e.getField(), "error.object", e.getMessage());
            } else {
                model.addAttribute("businessError", e.getMessage());
            }
            model.addAttribute("isEdit", false);
            return "menuItem/form";
        }
        return "redirect:/menuItem";
    }

    @PostMapping("/{id}/delete")
    public String deleteMenuItem(@PathVariable("id") String id,
                                 RedirectAttributes redirectAttributes) {
        try {
            menuItemService.deleteMenuItem(id);
        } catch (BusinessValidationException e) {
            redirectAttributes.addFlashAttribute("businessError", e.getMessage());
        }
        return "redirect:/menuItem";
    }

    @GetMapping("/details/{id}")
    public String showDetails(@PathVariable String id, Model model) {
        MenuItem menuItem = menuItemService.getById(id);
        model.addAttribute("menuItem", menuItem);
        return "menuItem/details";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable String id, Model model) {
        MenuItem menuItem = menuItemService.getById(id);
        model.addAttribute("menuItem", menuItem);
        model.addAttribute("isEdit", true);
        return "menuItem/form";
    }

    @PostMapping("/edit")
    public String updateMenuItem(@Valid @ModelAttribute("menuItem") MenuItem menuItem,
                                 BindingResult bindingResult,
                                 Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", true);
            return "menuItem/form";
        }
        try {
            menuItemService.update(menuItem);
        } catch (BusinessValidationException e) {
            if (e.getField() != null) {
                bindingResult.rejectValue(e.getField(), "error.object", e.getMessage());
            } else {
                model.addAttribute("businessError", e.getMessage());
            }
            model.addAttribute("isEdit", true);
            return "menuItem/form";
        }
        return "redirect:/menuItem";
    }
    @GetMapping
    public String getAllMenuItems(@RequestParam(required = false) String name,
                                  @RequestParam(required = false) Double minPrice,
                                  @RequestParam(required = false) Double maxPrice,
                                  @RequestParam(defaultValue = "id") String sortBy,
                                  @RequestParam(defaultValue = "asc") String sortDir,
                                  Model model) {
        model.addAttribute("menuItems", menuItemService.getFilteredAndSortedMenuItems(name, minPrice, maxPrice, sortBy, sortDir));
        model.addAttribute("name", name);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        return "menuItem/index";
    }
}