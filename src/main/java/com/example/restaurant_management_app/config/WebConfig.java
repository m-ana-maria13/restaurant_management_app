package com.example.restaurant_management_app.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
// manualul de instructiuni, ce fac cu fiecare tip de entitate
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final StorageModeInterceptor storageModeInterceptor;

    public WebConfig(StorageModeInterceptor storageModeInterceptor) {
        this.storageModeInterceptor = storageModeInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(storageModeInterceptor)
                .excludePathPatterns("/select-storage", "/error");
        //pentru cele 2 nu mai chemam interceptor, lasa cererea sa treaca direct
    }
}