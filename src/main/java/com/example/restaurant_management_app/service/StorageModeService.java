package com.example.restaurant_management_app.service;
import org.springframework.stereotype.Service;

import java.util.Locale;


@Service
public class StorageModeService {
    private String currentMode= null;

    public String getCurrentMode() {
        return currentMode;
    }

    public void setCurrentMode(String mode) {
        if (isModeSelected()) {
            return;
        }
        if("mysql".equalsIgnoreCase(mode) ||"file".equalsIgnoreCase(mode) || "memory".equalsIgnoreCase(mode)){
            this.currentMode = mode.toLowerCase();
        }

    }

    public Boolean isModeSelected(){
        return currentMode != null;
    }
}
