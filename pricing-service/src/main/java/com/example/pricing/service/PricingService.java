package com.example.pricing.service;

import org.springframework.stereotype.Service;

@Service
public class PricingService {
    
    public double calculatePrice(Long bookId) {
        // Simple pricing logic - in real world this would be more complex
        return 25.0 + (bookId % 10) * 2.5;
    }
}
