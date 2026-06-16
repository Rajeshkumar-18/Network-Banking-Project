package com.networkbanking.insurance.controller;

import com.networkbanking.insurance.dto.InsuranceApplyRequest;
import com.networkbanking.insurance.entity.InsurancePolicy;
import com.networkbanking.insurance.service.InsuranceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/insurance")
public class InsuranceController {

    private final InsuranceService insuranceService;

    public InsuranceController(InsuranceService insuranceService) {
        this.insuranceService = insuranceService;
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<InsurancePolicy>> getAllPolicies(@PathVariable Long userId) {
        return ResponseEntity.ok(insuranceService.getAllPolicies(userId));
    }

    @PostMapping("/apply")
    public ResponseEntity<InsurancePolicy> applyForPolicy(@RequestBody InsuranceApplyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(insuranceService.applyForPolicy(request));
    }

    @GetMapping("/user/{userId}/type/{policyType}")
    public ResponseEntity<List<InsurancePolicy>> getPoliciesByType(
            @PathVariable Long userId, @PathVariable String policyType) {
        return ResponseEntity.ok(insuranceService.getPoliciesByType(userId, policyType));
    }

    @GetMapping("/{policyId}")
    public ResponseEntity<InsurancePolicy> getPolicyDetails(@PathVariable Long policyId) {
        return ResponseEntity.ok(insuranceService.getPolicyDetails(policyId));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleError(IllegalArgumentException ex) {
        Map<String, String> error = new HashMap<String, String>();
        error.put("error", ex.getMessage());
        return ResponseEntity.badRequest().body(error);
    }
}
