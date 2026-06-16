package com.networkbanking.mutualfund.controller;

import com.networkbanking.mutualfund.dto.InvestmentApplyRequest;
import com.networkbanking.mutualfund.entity.InvestmentPlan;
import com.networkbanking.mutualfund.entity.UserInvestment;
import com.networkbanking.mutualfund.service.MutualFundService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/mutual-funds")
public class MutualFundController {

    private final MutualFundService mutualFundService;

    public MutualFundController(MutualFundService mutualFundService) {
        this.mutualFundService = mutualFundService;
    }

    @GetMapping("/plans")
    public ResponseEntity<List<InvestmentPlan>> getAllPlans() {
        return ResponseEntity.ok(mutualFundService.getAllPlans());
    }

    @GetMapping("/plans/{planId}")
    public ResponseEntity<InvestmentPlan> getPlanDetails(@PathVariable Long planId) {
        return ResponseEntity.ok(mutualFundService.getPlanDetails(planId));
    }

    @GetMapping("/user/{userId}/investments")
    public ResponseEntity<List<UserInvestment>> getUserInvestments(@PathVariable Long userId) {
        return ResponseEntity.ok(mutualFundService.getUserInvestments(userId));
    }

    @PostMapping("/apply")
    public ResponseEntity<UserInvestment> applyForInvestment(@RequestBody InvestmentApplyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(mutualFundService.applyForInvestment(request));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleError(IllegalArgumentException ex) {
        Map<String, String> error = new HashMap<String, String>();
        error.put("error", ex.getMessage());
        return ResponseEntity.badRequest().body(error);
    }
}
