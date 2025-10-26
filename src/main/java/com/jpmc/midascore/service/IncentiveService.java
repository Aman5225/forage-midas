package com.jpmc.midascore.service;

import com.jpmc.midascore.foundation.Incentive;
import com.jpmc.midascore.foundation.Transaction;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class IncentiveService {
    private final RestTemplate restTemplate;

    public IncentiveService(RestTemplateBuilder restTemplateBuilder) {
        this.restTemplate = restTemplateBuilder.build();
    }

    public float getIncentiveAmount(Transaction transaction) {
        try {
            String url = "http://localhost:8080/incentive";
            System.out.println("Calling incentive API for transaction: " +
                    transaction.getSenderId() + " -> " + transaction.getRecipientId());

            Incentive incentive = restTemplate.postForObject(url, transaction, Incentive.class);
            float incentiveAmount = incentive != null ? incentive.getAmount() : 0.0f;

            System.out.println("Received incentive amount: " + incentiveAmount);
            return incentiveAmount;

        } catch (Exception e) {
            System.err.println("Failed to get incentive from API: " + e.getMessage());
            return 0.0f; // Return 0 if API call fails
        }
    }
}