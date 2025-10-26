package com.jpmc.midascore.foundation;

import com.jpmc.midascore.component.TransactionProcessor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transaction")
public class TransactionController {

    private final TransactionProcessor transactionProcessor;

    public TransactionController(TransactionProcessor transactionProcessor) {
        this.transactionProcessor = transactionProcessor;
    }

    @PostMapping
    public String transferFunds(@RequestBody Transaction transaction) {
        return transactionProcessor.processTransaction(transaction);
    }
}