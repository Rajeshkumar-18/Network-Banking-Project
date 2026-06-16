package com.networkbanking.account.config;

import com.networkbanking.account.entity.BankAccount;
import com.networkbanking.account.entity.Transaction;
import com.networkbanking.account.repository.BankAccountRepository;
import com.networkbanking.account.repository.TransactionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initAccounts(BankAccountRepository accountRepo, TransactionRepository txRepo) {
        return args -> {
            if (accountRepo.count() > 0) {
                return;
            }

            BankAccount savings = new BankAccount();
            savings.setUserId(1L);
            savings.setAccountNumber("NB10000001");
            savings.setAccountType("SAVINGS");
            savings.setBalance(new BigDecimal("125000.50"));
            savings = accountRepo.save(savings);

            BankAccount current = new BankAccount();
            current.setUserId(1L);
            current.setAccountNumber("NB10000002");
            current.setAccountType("CURRENT");
            current.setBalance(new BigDecimal("450000.00"));
            current = accountRepo.save(current);

            createTransaction(txRepo, savings.getId(), "CREDIT", "50000.00", "Salary Credit", "TXN001");
            createTransaction(txRepo, savings.getId(), "DEBIT", "2500.00", "ATM Withdrawal", "TXN002");
            createTransaction(txRepo, savings.getId(), "DEBIT", "1500.00", "Online Shopping", "TXN003");
            createTransaction(txRepo, current.getId(), "CREDIT", "100000.00", "Business Payment", "TXN004");
            createTransaction(txRepo, current.getId(), "DEBIT", "15000.00", "Vendor Payment", "TXN005");
        };
    }

    private void createTransaction(TransactionRepository repo, Long accountId, String type,
                                   String amount, String desc, String ref) {
        Transaction tx = new Transaction();
        tx.setAccountId(accountId);
        tx.setTransactionType(type);
        tx.setAmount(new BigDecimal(amount));
        tx.setDescription(desc);
        tx.setReferenceNumber(ref);
        repo.save(tx);
    }
}
