package com.example.pricing.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.example.pricing.service.PricingService;
import java.util.Random;

@RestController
@RequestMapping("/api/pricing")
public class PricingController {

    @Autowired
    private PricingService pricingService;

    private final Random random = new Random();

    @GetMapping("/book/{bookId}")
    public double getPrice(@PathVariable Long bookId) {
        // Simulate some processing time
        try {
            Thread.sleep(50 + random.nextInt(100));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Generate a price between 10.0 and 50.0
        return 10.0 + random.nextDouble() * 40.0;
    }

    @GetMapping("/health")
    public String health() {
        return "OK";
    }
}
