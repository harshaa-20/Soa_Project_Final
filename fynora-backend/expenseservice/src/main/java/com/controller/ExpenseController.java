package com.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.model.Expense;
import com.service.ExpenseService;

@RestController
@RequestMapping("/expenses")
public class ExpenseController {

    private final ExpenseService ES;

    public ExpenseController(ExpenseService ES) {
        this.ES = ES;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> addExpense(@RequestBody Expense expense) {
        Map<String, Object> result = ES.addExpense(expense);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllExpenses() {
        return ResponseEntity.ok(ES.getAllExpenses());
    }

    @GetMapping("/{expenseId}")
    public ResponseEntity<Map<String, Object>> getExpense(
            @PathVariable Long expenseId) {

        return ResponseEntity.ok(ES.getExpense(expenseId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Map<String, Object>> getUserExpenses(
            @PathVariable Long userId) {

        return ResponseEntity.ok(ES.getUserExpenses(userId));
    }

    @GetMapping("/category/{categoryId}")
    public ResponseEntity<Map<String, Object>> getCategoryExpenses(
            @PathVariable Long categoryId) {

        return ResponseEntity.ok(ES.getCategoryExpenses(categoryId));
    }

    @DeleteMapping("/{expenseId}")
    public ResponseEntity<Map<String, Object>> deleteExpense(
            @PathVariable Long expenseId) {

        return ResponseEntity.ok(ES.deleteExpense(expenseId));
    }
}
