package com.networkbanking.account.controller;

import com.networkbanking.account.dto.AccountApplyRequest;
import com.networkbanking.account.entity.BankAccount;
import com.networkbanking.account.entity.Transaction;
import com.networkbanking.account.service.AccountService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<BankAccount>> getUserAccounts(@PathVariable Long userId) {
        return ResponseEntity.ok(accountService.getAccountsByUser(userId));
    }

    @PostMapping("/apply")
    public ResponseEntity<BankAccount> applyForAccount(@RequestBody AccountApplyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.applyForAccount(request));
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<BankAccount> getAccountDetails(@PathVariable String accountNumber) {
        return ResponseEntity.ok(accountService.getAccountDetails(accountNumber));
    }

    @GetMapping("/{accountId}/transactions")
    public ResponseEntity<List<Transaction>> getTransactions(@PathVariable Long accountId) {
        return ResponseEntity.ok(accountService.getTransactions(accountId));
    }

    @GetMapping("/{accountId}/statement")
    public ResponseEntity<Map<String, Object>> getStatement(
            @PathVariable Long accountId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        return ResponseEntity.ok(accountService.getCustomStatement(accountId, fromDate, toDate));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleError(IllegalArgumentException ex) {
        Map<String, String> error = new HashMap<String, String>();
        error.put("error", ex.getMessage());
        return ResponseEntity.badRequest().body(error);
    }
}
