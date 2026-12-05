package com.example.restaurant_management_app.controller;


import com.example.restaurant_management_app.service.StorageModeService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class StorageModeController {

    private final StorageModeService storageModeService;

    public StorageModeController(StorageModeService storageModeService) {
        this.storageModeService = storageModeService;
    }

    @GetMapping("/select-storage")
    public String showSelectionPage(Model model) {
        // Dacă modul a fost deja ales, nu mai lăsăm utilizatorul să îl schimbe
        if (storageModeService.isModeSelected()) {
            return "redirect:/order";
        }
        return "select-storage";
    }

    @PostMapping("/select-storage")
    public String selectMode(@RequestParam("mode") String mode) {
        storageModeService.setCurrentMode(mode);
        return "redirect:/order"; // redirecționează spre pagina principală a aplicației
    }
}
