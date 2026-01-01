package com.example.book.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class PricingServiceClient {
    
    @Value("${pricing.service.url:http://localhost:8082}")
    private String pricingServiceUrl;
    
    private final RestTemplate restTemplate;
    
    public PricingServiceClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
    
    @Retry(name = "pricingService", fallbackMethod = "getPriceFallback")
    @CircuitBreaker(name = "pricingService", fallbackMethod = "getPriceFallback")
    public double getPrice(Long bookId) {
        String url = pricingServiceUrl + "/api/pricing/book/" + bookId;
        return restTemplate.getForObject(url, Double.class);
    }
    
    public double getPriceFallback(Long bookId, Exception ex) {
        // Fallback price when pricing service is down
        return 0.0;
    }
}
