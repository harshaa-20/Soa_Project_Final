package com.controller;

import com.exception.BadRequestException;
import com.exception.ResourceNotFoundException;
import com.model.Budget;
import com.service.BudgetService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/budgets")
public class BudgetController {

    private final BudgetService BS;

    public BudgetController(BudgetService BS) {
        this.BS = BS;
    }

    // Add Budget – only ADMIN can create
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> addBudget(@RequestBody Budget budget) {
        Map<String, Object> result = BS.addBudget(budget);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    // Get All Budgets
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllBudgets() {
        return ResponseEntity.ok(BS.getAllBudgets());
    }

    // Get Budget by ID
    @GetMapping("/{budgetId}")
    public ResponseEntity<Map<String, Object>> getBudget(@PathVariable Long budgetId) {
        return ResponseEntity.ok(BS.getBudget(budgetId));
    }

    // Get Budgets by User
    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getUserBudgets(@PathVariable Long userId) {
        return ResponseEntity.ok(BS.getUserBudgets(userId));
    }

    // Get Budgets by Category
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<Map<String, Object>> getCategoryBudgets(@PathVariable Long categoryId) {
        return ResponseEntity.ok(BS.getCategoryBudgets(categoryId));
    }

    // Update Budget
    @PutMapping("/{budgetId}")
    public ResponseEntity<Map<String, Object>> updateBudget(@PathVariable Long budgetId,
                                                             @RequestBody Budget budget) {
        return ResponseEntity.ok(BS.updateBudget(budgetId, budget));
    }

    // Delete Budget
    @DeleteMapping("/{budgetId}")
    public ResponseEntity<Map<String, Object>> deleteBudget(@PathVariable Long budgetId) {
        return ResponseEntity.ok(BS.deleteBudget(budgetId));
    }

    // Yearly Budget Analysis
    @GetMapping("/analysis/yearly/{year}")
    public ResponseEntity<Map<String, Object>> getYearlyAnalysis(@PathVariable int year) {
        return ResponseEntity.ok(BS.getYearlyAnalysis(year));
    }

    // Monthly Budget Analysis
    @GetMapping("/analysis/monthly/{year}/{month}")
    public ResponseEntity<Map<String, Object>> getMonthlyAnalysis(@PathVariable int year,
                                                                   @PathVariable int month) {
        return ResponseEntity.ok(BS.getMonthlyAnalysis(year, month));
    }
}
