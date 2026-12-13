package com.example.restaurant_management_app.controller;

import com.example.restaurant_management_app.exception.BusinessValidationException;
import com.example.restaurant_management_app.model.Server;
import com.example.restaurant_management_app.model.Staff;
import com.example.restaurant_management_app.service.ServerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/server")
public class ServerController {
    private final ServerService serverService;

    @Autowired
    public ServerController(ServerService serverService) {
        this.serverService = serverService;
    }

    @GetMapping
    public String getAllServer(@RequestParam(required = false) String name,
                               @RequestParam(required = false) String designation,
                               @RequestParam(required = false) Staff.Status status,
                               @RequestParam(required = false, defaultValue = "id") String sortBy,
                               @RequestParam(required = false, defaultValue = "asc") String sortDir,
                               Model model) {
        model.addAttribute("servers", serverService.getFilteredAndSortedServers(
                name, designation, status, sortBy, sortDir
        ));
        model.addAttribute("name", name);
        model.addAttribute("designation", designation);
        model.addAttribute("status", status);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        return "server/index";
    }

    @GetMapping("/new")
    public String showForm(Model model) {
        Server server = new Server();
        server.setId(null);
        model.addAttribute("server", server);
        model.addAttribute("isEdit", false);
        return "server/form";
    }

    @PostMapping
    public String saveServer(@Valid @ModelAttribute("server") Server server,
                             BindingResult bindingResult,
                             Model model) {
        server.setId(null);
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", false);
            return "server/form";
        }
        try {
            serverService.addNewServer(server.getName(), server.getDesignation());
        } catch (BusinessValidationException e) {
            if (e.getField() != null) {
                bindingResult.rejectValue(e.getField(), "error.object", e.getMessage());
            } else {
                model.addAttribute("businessError", e.getMessage());
            }
            model.addAttribute("isEdit", false);
            return "server/form";
        }
        return "redirect:/server";
    }

    @PostMapping("/{id}/delete")
    public String deleteServer(@PathVariable("id") String id,
                               RedirectAttributes redirectAttributes) {
        try {
            serverService.deleteServer(id);
        } catch (BusinessValidationException e) {
            redirectAttributes.addFlashAttribute("businessError", e.getMessage());
        }
        return "redirect:/server";
    }

    @GetMapping("/details/{id}")
    public String showDetails(@PathVariable String id, Model model) {
        Server server = serverService.getById(id);
        model.addAttribute("server", server);
        return "server/details";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable String id, Model model) {
        Server server = serverService.getById(id);
        model.addAttribute("server", server);
        model.addAttribute("isEdit", true);
        return "server/form";
    }

    @PostMapping("/edit")
    public String updateServer(@Valid @ModelAttribute("server") Server server,
                               BindingResult bindingResult,
                               Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("isEdit", true);
            return "server/form";
        }
        try {
            Server existingServer = serverService.getById(server.getId());
            if (existingServer != null) {
                existingServer.setName(server.getName());
                existingServer.setDesignation(server.getDesignation());
                serverService.update(existingServer);
            } else {
                serverService.update(server);
            }
        } catch (BusinessValidationException e) {
            if (e.getField() != null) {
                bindingResult.rejectValue(e.getField(), "error.object", e.getMessage());
            } else {
                model.addAttribute("businessError", e.getMessage());
            }
            model.addAttribute("isEdit", true);
            return "server/form";
        }
        return "redirect:/server";
    }
}