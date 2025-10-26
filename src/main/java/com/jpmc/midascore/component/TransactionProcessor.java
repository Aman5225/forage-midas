package com.jpmc.midascore.component;

import com.jpmc.midascore.entity.TransactionRecord;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.repository.TransactionRepository;
import com.jpmc.midascore.repository.UserRepository;
import com.jpmc.midascore.KafkaProducer;
import com.jpmc.midascore.foundation.Transaction;
import org.springframework.stereotype.Component;

@Component
public class TransactionProcessor {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final KafkaProducer kafkaProducer;

    public TransactionProcessor(UserRepository userRepository,
                                TransactionRepository transactionRepository,
                                KafkaProducer kafkaProducer) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
        this.kafkaProducer = kafkaProducer;
    }

    public String processTransaction(Transaction transaction) {
        // Step 1: Find sender and recipient using Optional
        UserRecord sender = userRepository.findById(transaction.getSenderId()).orElse(null);
        UserRecord recipient = userRepository.findById(transaction.getRecipientId()).orElse(null);

        if (sender == null) {
            throw new RuntimeException("Sender not found with id: " + transaction.getSenderId());
        }
        if (recipient == null) {
            throw new RuntimeException("Recipient not found with id: " + transaction.getRecipientId());
        }

        // Step 2: Check if sender has enough money
        if (sender.getBalance() < transaction.getAmount()) {
            throw new RuntimeException("Insufficient funds");
        }

        // Step 3: Update balances
        sender.setBalance(sender.getBalance() - transaction.getAmount());
        recipient.setBalance(recipient.getBalance() + transaction.getAmount());

        // Step 4: Save updated users
        userRepository.save(sender);
        userRepository.save(recipient);

        // Step 5: Create and save transaction record with proper relationships
        TransactionRecord transactionRecord = new TransactionRecord(
                sender,
                recipient,
                transaction.getAmount()
        );
        transactionRepository.save(transactionRecord);

        // Step 6: Send Kafka message
        String message = String.format("Transfer of $%.2f from %s to %s completed",
                transaction.getAmount(), sender.getName(), recipient.getName());
        kafkaProducer.send(message);

        return message;
    }
}