package com.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.exception.BadRequestException;
import com.exception.ResourceNotFoundException;
import com.model.Budget;
import com.repo.BudgetRepo;

@Service
public class BudgetService {

    private final BudgetRepo BR;

    public BudgetService(BudgetRepo BR) {
        this.BR = BR;
    }

    // Add Budget
    public Map<String, Object> addBudget(Budget budget) {
        if (budget == null || budget.getUserId() == null || budget.getCategoryId() == null
                || budget.getBudgetAmount() <= 0 || budget.getStartDate() == null || budget.getEndDate() == null) {
            throw new BadRequestException("Required Data Missing or invalid (userId, categoryId, positive budgetAmount, startDate, endDate)");
        }
        if (budget.getEndDate().isBefore(budget.getStartDate())) {
            throw new BadRequestException("End Date Cannot Be Before Start Date");
        }
        if (budget.getSpentAmount() < 0) {
            budget.setSpentAmount(0);
        }
        if (budget.getSpentAmount() > budget.getBudgetAmount()) {
            throw new BadRequestException("Spent Amount Cannot Exceed Budget Amount");
        }
        if (budget.getStatus() == null || budget.getStatus().isBlank()) {
            budget.setStatus("ACTIVE");
        }
        Budget savedBudget = BR.save(budget);
        Map<String, Object> response = new HashMap<>();
        response.put("code", 201);
        response.put("status", "Budget Added Successfully");
        response.put("budgetId", savedBudget.getBudgetId());
        response.put("userId", savedBudget.getUserId());
        response.put("categoryId", savedBudget.getCategoryId());
        response.put("budgetAmount", savedBudget.getBudgetAmount());
        return response;
    }

    // Get All Budgets
    public Map<String, Object> getAllBudgets() {
        List<Budget> budgets = BR.findAll();
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("status", "Success");
        response.put("count", budgets.size());
        response.put("budgets", budgets);
        return response;
    }

    // Get Budget by ID
    public Map<String, Object> getBudget(Long budgetId) {
        Budget budget = BR.findById(budgetId)
                .orElseThrow(() -> new ResourceNotFoundException("Budget Not Found with id: " + budgetId));
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("status", "Success");
        response.put("budget", budget);
        return response;
    }

    // Get Budgets by User
    public Map<String, Object> getUserBudgets(Long userId) {
        List<Budget> budgets = BR.findByUserId(userId);
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("status", "Success");
        response.put("userId", userId);
        response.put("count", budgets.size());
        response.put("budgets", budgets);
        return response;
    }

    // Get Budgets by Category
    public Map<String, Object> getCategoryBudgets(Long categoryId) {
        List<Budget> budgets = BR.findByCategoryId(categoryId);
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("status", "Success");
        response.put("categoryId", categoryId);
        response.put("count", budgets.size());
        response.put("budgets", budgets);
        return response;
    }

    // Update Budget
    public Map<String, Object> updateBudget(Long budgetId, Budget budget) {
        Budget existingBudget = BR.findById(budgetId)
                .orElseThrow(() -> new ResourceNotFoundException("Budget Not Found with id: " + budgetId));
        if (budget.getBudgetAmount() > 0) {
            existingBudget.setBudgetAmount(budget.getBudgetAmount());
        }
        if (budget.getSpentAmount() >= 0) {
            if (budget.getSpentAmount() > existingBudget.getBudgetAmount()) {
                throw new BadRequestException("Spent Amount Cannot Exceed Budget Amount");
            }
            existingBudget.setSpentAmount(budget.getSpentAmount());
        }
        if (budget.getStartDate() != null) {
            existingBudget.setStartDate(budget.getStartDate());
        }
        if (budget.getEndDate() != null) {
            existingBudget.setEndDate(budget.getEndDate());
        }
        if (existingBudget.getStartDate() != null && existingBudget.getEndDate() != null
                && existingBudget.getEndDate().isBefore(existingBudget.getStartDate())) {
            throw new BadRequestException("End Date Cannot Be Before Start Date");
        }
        if (budget.getStatus() != null && !budget.getStatus().isBlank()) {
            existingBudget.setStatus(budget.getStatus());
        }
        Budget updatedBudget = BR.save(existingBudget);
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("status", "Budget Updated Successfully");
        response.put("budget", updatedBudget);
        return response;
    }

    // Delete Budget
    public Map<String, Object> deleteBudget(Long budgetId) {
        if (!BR.existsById(budgetId)) {
            throw new ResourceNotFoundException("Budget Not Found with id: " + budgetId);
        }
        BR.deleteById(budgetId);
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("status", "Budget Deleted Successfully");
        return response;
    }

    // Yearly Budget Analysis
    public Map<String, Object> getYearlyAnalysis(int year) {
        List<Budget> budgets = BR.findAll();
        double totalBudget = 0.0;
        double totalSpent = 0.0;
        for (Budget b : budgets) {
            int startYear = b.getStartDate().getYear();
            int endYear = b.getEndDate().getYear();
            if (year >= startYear && year <= endYear) {
                totalBudget += b.getBudgetAmount();
                totalSpent += b.getSpentAmount();
            }
        }
        double remaining = totalBudget - totalSpent;
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("status", "Success");
        response.put("year", year);
        response.put("totalBudget", totalBudget);
        response.put("totalSpent", totalSpent);
        response.put("remaining", remaining);
        return response;
    }

    // Monthly Budget Analysis
    public Map<String, Object> getMonthlyAnalysis(int year, int month) {
        List<Budget> budgets = BR.findAll();
        double totalBudget = 0.0;
        double totalSpent = 0.0;
        for (Budget b : budgets) {
            // Check if the budget period overlaps the specified month of the year
            int startYear = b.getStartDate().getYear();
            int startMonth = b.getStartDate().getMonthValue();
            int endYear = b.getEndDate().getYear();
            int endMonth = b.getEndDate().getMonthValue();
            // Overlap condition: the month/year lies between start and end (inclusive)
            boolean overlaps =
                    (year > startYear || (year == startYear && month >= startMonth)) &&
                    (year < endYear || (year == endYear && month <= endMonth));
            if (overlaps) {
                totalBudget += b.getBudgetAmount();
                totalSpent += b.getSpentAmount();
            }
        }
        double remaining = totalBudget - totalSpent;
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("status", "Success");
        response.put("year", year);
        response.put("month", month);
        response.put("totalBudget", totalBudget);
        response.put("totalSpent", totalSpent);
        response.put("remaining", remaining);
        return response;
    }
}