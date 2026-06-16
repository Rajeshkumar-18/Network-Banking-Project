package com.networkbanking.account.service;

import com.networkbanking.account.dto.AccountApplyRequest;
import com.networkbanking.account.entity.BankAccount;
import com.networkbanking.account.entity.Transaction;
import com.networkbanking.account.repository.BankAccountRepository;
import com.networkbanking.account.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class AccountService {

    private static final Set<String> VALID_ACCOUNT_TYPES = new HashSet<String>(
            Arrays.asList("SAVINGS", "CURRENT", "SALARY"));

    private final BankAccountRepository bankAccountRepository;
    private final TransactionRepository transactionRepository;

    public AccountService(BankAccountRepository bankAccountRepository,
                          TransactionRepository transactionRepository) {
        this.bankAccountRepository = bankAccountRepository;
        this.transactionRepository = transactionRepository;
    }

    public List<BankAccount> getAccountsByUser(Long userId) {
        return bankAccountRepository.findByUserId(userId);
    }

    public BankAccount applyForAccount(AccountApplyRequest request) {
        if (request.getUserId() == null) {
            throw new IllegalArgumentException("User ID is required");
        }
        if (request.getAccountType() == null || request.getAccountType().trim().isEmpty()) {
            throw new IllegalArgumentException("Account type is required");
        }

        String accountType = request.getAccountType().trim().toUpperCase();
        if (!VALID_ACCOUNT_TYPES.contains(accountType)) {
            throw new IllegalArgumentException("Invalid account type. Choose SAVINGS, CURRENT, or SALARY");
        }

        BankAccount account = new BankAccount();
        account.setUserId(request.getUserId());
        account.setAccountType(accountType);
        account.setAccountNumber(generateAccountNumber());
        account.setBalance(BigDecimal.ZERO);
        account.setStatus("ACTIVE");
        return bankAccountRepository.save(account);
    }

    private String generateAccountNumber() {
        int suffix = ThreadLocalRandom.current().nextInt(10000000, 99999999);
        return "NB" + suffix;
    }

    public BankAccount getAccountDetails(String accountNumber) {
        return bankAccountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));
    }

    public List<Transaction> getTransactions(Long accountId) {
        return transactionRepository.findByAccountIdOrderByTransactionDateDesc(accountId);
    }

    public Map<String, Object> getCustomStatement(Long accountId, LocalDate fromDate, LocalDate toDate) {
        BankAccount account = bankAccountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found"));

        LocalDateTime from = fromDate.atStartOfDay();
        LocalDateTime to = toDate.atTime(LocalTime.MAX);

        List<Transaction> transactions = transactionRepository
                .findByAccountIdAndTransactionDateBetweenOrderByTransactionDateDesc(accountId, from, to);

        Map<String, Object> statement = new HashMap<String, Object>();
        statement.put("accountNumber", account.getAccountNumber());
        statement.put("accountType", account.getAccountType());
        statement.put("fromDate", fromDate.toString());
        statement.put("toDate", toDate.toString());
        statement.put("currentBalance", account.getBalance());
        statement.put("transactions", transactions);
        statement.put("transactionCount", transactions.size());
        return statement;
    }
}
