package com.jpmc.midascore.component;

import com.jpmc.midascore.entity.TransactionRecord;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.foundation.Transaction;  // ADD THIS
import com.jpmc.midascore.repository.TransactionRepository;
import com.jpmc.midascore.repository.UserRepository;
import com.jpmc.midascore.service.IncentiveService;  // ADD THIS
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class TransactionConsumer {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final IncentiveService incentiveService;  // ADD this

    // UPDATE constructor to include IncentiveService
    public TransactionConsumer(UserRepository userRepository,
                               TransactionRepository transactionRepository,
                               IncentiveService incentiveService) {  // Add this parameter
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
        this.incentiveService = incentiveService;  // Add this
    }

    @KafkaListener(topics = "${general.kafka-topic}", groupId = "midas-group")
    public void consume(String message) {
        System.out.println("Received transaction: " + message);

        try {
            String[] parts = message.split(",");
            long senderId = Long.parseLong(parts[0].trim());
            long recipientId = Long.parseLong(parts[1].trim());
            float amount = Float.parseFloat(parts[2].trim());

            // UPDATE: Call the new method that includes incentives
            processTransactionWithIncentive(senderId, recipientId, amount);

        } catch (Exception e) {
            System.err.println("Failed to process transaction: " + message + " - " + e.getMessage());
        }
    }

    // ADD THIS NEW METHOD that includes incentive logic
    private void processTransactionWithIncentive(long senderId, long recipientId, float amount) {
        // Find sender and recipient
        UserRecord sender = userRepository.findById(senderId).orElse(null);
        UserRecord recipient = userRepository.findById(recipientId).orElse(null);

        // Validation checks (same as before)
        if (sender == null) {
            System.err.println("Sender not found: " + senderId);
            return;
        }
        if (recipient == null) {
            System.err.println("Recipient not found: " + recipientId);
            return;
        }
        if (sender.getBalance() < amount) {
            System.err.println("Insufficient funds: " + senderId);
            return;
        }

        // NEW: Call incentive API
        Transaction transaction = new Transaction(senderId, recipientId, amount);
        float incentiveAmount = incentiveService.getIncentiveAmount(transaction);

        System.out.println("Incentive amount received: " + incentiveAmount);

        // UPDATE balances with incentive
        // Sender pays only the transaction amount
        sender.setBalance(sender.getBalance() - amount);
        // Recipient gets transaction amount PLUS incentive
        recipient.setBalance(recipient.getBalance() + amount + incentiveAmount);

        // Save updated users
        userRepository.save(sender);
        userRepository.save(recipient);

        // Save transaction record WITH incentive amount
        TransactionRecord transactionRecord = new TransactionRecord(sender, recipient, amount, incentiveAmount);
        transactionRepository.save(transactionRecord);

        System.out.println("Processed transaction: " + senderId + " -> " + recipientId +
                " amount: " + amount + " incentive: " + incentiveAmount);
    }
}