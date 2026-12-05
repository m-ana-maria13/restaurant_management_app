package com.example.restaurant_management_app.config;

import com.example.restaurant_management_app.service.StorageModeService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
// paznic, ai ales modul la inceput? daca nu te blochez si te oblig sa o faci
@Component
public class StorageModeInterceptor implements HandlerInterceptor {

    private final StorageModeService storageModeService;

    public StorageModeInterceptor(StorageModeService storageModeService) {
        this.storageModeService = storageModeService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (!storageModeService.isModeSelected()) {
            response.sendRedirect("/select-storage");
            return false; // opresc controller din a rula să mai ruleze
            // când modul de stocare nu a fost încă ales
        }
        return true;
    }
}
