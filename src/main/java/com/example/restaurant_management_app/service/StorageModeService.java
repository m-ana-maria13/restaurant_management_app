package com.example.restaurant_management_app.service;
import org.springframework.stereotype.Service;

import java.util.Locale;


@Service
public class StorageModeService {
    private String currentMode="mysql";

    public String getCurrentMode() {
        return currentMode;
    }

    public void setCurrentMode(String mode) {
        if("mysql".equalsIgnoreCase(mode) ||"file".equalsIgnoreCase(mode) || "memory".equalsIgnoreCase(mode)){
            this.currentMode = mode.toLowerCase();
        }

    }
}
