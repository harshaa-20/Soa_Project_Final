package com.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import com.exception.BadRequestException;
import com.exception.ResourceNotFoundException;
import com.exception.ServiceUnavailableException;
import com.model.Expense;
import com.repo.ExpenseRepo;

@Service
public class ExpenseService {

    private final ExpenseRepo ER;
    private final DiscoveryClient discoveryClient;

    public ExpenseService(ExpenseRepo ER, DiscoveryClient discoveryClient) {
        this.ER = ER;
        this.discoveryClient = discoveryClient;
    }

    // Add Expense
    public Map<String, Object> addExpense(Expense expense) {

        if (expense == null ||
            expense.getUserId() == null ||
            expense.getCategoryId() == null ||
            expense.getAmount() <= 0 ||
            expense.getExpenseDate() == null) {

            throw new BadRequestException("Required Data Missing or invalid (userId, categoryId, amount > 0, expenseDate)");
        }

        try {
            List<org.springframework.cloud.client.ServiceInstance> instances =
                    discoveryClient.getInstances("categoryservice");

            if (instances == null || instances.isEmpty()) {
                throw new ServiceUnavailableException("Category Service is not available to verify category");
            }

            String categoryUrl =
                    instances.get(0).getUri().toString()
                    + "/categories/"
                    + expense.getCategoryId();

            RestClient client = RestClient.create();

            String categoryResponse = client.get()
                    .uri(categoryUrl)
                    .retrieve()
                    .body(String.class);

            if (categoryResponse != null && categoryResponse.contains("\"status\":\"INACTIVE\"")) {
                throw new BadRequestException("Cannot record expense for an INACTIVE category");
            }

        } catch (HttpClientErrorException.NotFound e) {
            throw new ResourceNotFoundException("Category with id " + expense.getCategoryId() + " does not exist");
        } catch (BadRequestException | ResourceNotFoundException | ServiceUnavailableException e) {
            throw e;
        } catch (Exception e) {
            throw new ServiceUnavailableException("Unable to verify category with Category Service: " + e.getMessage());
        }

        // Default status
        if (expense.getStatus() == null ||
            expense.getStatus().isBlank()) {

            expense.setStatus("RECORDED");
        }

        // Save expense
        Expense savedExpense = ER.save(expense);

        Map<String, Object> response = new HashMap<>();
        response.put("code", 201);
        response.put("status", "Expense Added Successfully");
        response.put("expenseId", savedExpense.getExpenseId());
        response.put("userId", savedExpense.getUserId());
        response.put("categoryId", savedExpense.getCategoryId());
        response.put("amount", savedExpense.getAmount());

        return response;
    }

    // Get Expense by ID
    public Map<String, Object> getExpense(Long expenseId) {

        Expense expense = ER.findById(expenseId)
                .orElseThrow(() -> new ResourceNotFoundException("Expense Not Found with id: " + expenseId));

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("status", "Success");
        response.put("expense", expense);

        return response;
    }

    // Get All Expenses
    public Map<String, Object> getAllExpenses() {

        List<Expense> expenses = ER.findAll();

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("status", "Success");
        response.put("count", expenses.size());
        response.put("expenses", expenses);

        return response;
    }

    // Get Expenses by User
    public Map<String, Object> getUserExpenses(Long userId) {

        List<Expense> expenses = ER.findByUserId(userId);

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("status", "Success");
        response.put("userId", userId);
        response.put("count", expenses.size());
        response.put("expenses", expenses);

        return response;
    }

    // Get Expenses by Category
    public Map<String, Object> getCategoryExpenses(Long categoryId) {

        List<Expense> expenses = ER.findByCategoryId(categoryId);

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("status", "Success");
        response.put("categoryId", categoryId);
        response.put("count", expenses.size());
        response.put("expenses", expenses);

        return response;
    }

    // Delete Expense
    public Map<String, Object> deleteExpense(Long expenseId) {

        if (!ER.existsById(expenseId)) {
            throw new ResourceNotFoundException("Expense Not Found with id: " + expenseId);
        }

        ER.deleteById(expenseId);

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("status", "Expense Deleted Successfully");

        return response;
    }
}
