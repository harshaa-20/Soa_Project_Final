package com.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;

import com.exception.BadRequestException;
import com.exception.ResourceNotFoundException;
import com.exception.ServiceUnavailableException;
import com.model.Expense;
import com.repo.ExpenseRepo;

@ExtendWith(MockitoExtension.class)
public class ExpenseServiceTest {

    @Mock
    private ExpenseRepo expenseRepo;

    @Mock
    private DiscoveryClient discoveryClient;

    private ExpenseService expenseService;

    @BeforeEach
    void setUp() {
        expenseService = new ExpenseService(expenseRepo, discoveryClient);
    }

    @Test
    void testAddExpense_MissingFields_ThrowsBadRequest() {
        Expense expense = new Expense();
        expense.setAmount(100.0);
        // missing userId, categoryId, date

        assertThrows(BadRequestException.class, () -> expenseService.addExpense(expense));
        assertThrows(BadRequestException.class, () -> expenseService.addExpense(null));
    }

    @Test
    void testAddExpense_NegativeAmount_ThrowsBadRequest() {
        Expense expense = new Expense();
        expense.setUserId(1L);
        expense.setCategoryId(2L);
        expense.setAmount(-50.0);
        expense.setExpenseDate(LocalDate.now());

        assertThrows(BadRequestException.class, () -> expenseService.addExpense(expense));
    }

    @Test
    void testAddExpense_CategoryServiceUnavailable_Throws503() {
        Expense expense = new Expense();
        expense.setUserId(1L);
        expense.setCategoryId(2L);
        expense.setAmount(150.0);
        expense.setExpenseDate(LocalDate.now());

        when(discoveryClient.getInstances("categoryservice")).thenReturn(Collections.emptyList());

        assertThrows(ServiceUnavailableException.class, () -> expenseService.addExpense(expense));
    }

    @Test
    void testGetAllExpenses_Success() {
        Expense e1 = new Expense();
        e1.setExpenseId(1L);
        e1.setAmount(200.0);

        when(expenseRepo.findAll()).thenReturn(List.of(e1));

        Map<String, Object> response = expenseService.getAllExpenses();
        assertEquals(200, response.get("code"));
        assertEquals(1, response.get("count"));
    }

    @Test
    void testGetExpenseById_Success() {
        Expense e1 = new Expense();
        e1.setExpenseId(1L);
        e1.setAmount(200.0);

        when(expenseRepo.findById(1L)).thenReturn(Optional.of(e1));

        Map<String, Object> response = expenseService.getExpense(1L);
        assertEquals(200, response.get("code"));
        assertEquals(e1, response.get("expense"));
    }

    @Test
    void testGetExpenseById_NotFound_Throws404() {
        when(expenseRepo.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> expenseService.getExpense(99L));
    }

    @Test
    void testGetUserExpenses_Success() {
        Expense e1 = new Expense();
        e1.setUserId(5L);
        e1.setAmount(300.0);

        when(expenseRepo.findByUserId(5L)).thenReturn(List.of(e1));

        Map<String, Object> response = expenseService.getUserExpenses(5L);
        assertEquals(200, response.get("code"));
        assertEquals(5L, response.get("userId"));
        assertEquals(1, response.get("count"));
    }

    @Test
    void testGetCategoryExpenses_Success() {
        Expense e1 = new Expense();
        e1.setCategoryId(3L);
        e1.setAmount(450.0);

        when(expenseRepo.findByCategoryId(3L)).thenReturn(List.of(e1));

        Map<String, Object> response = expenseService.getCategoryExpenses(3L);
        assertEquals(200, response.get("code"));
        assertEquals(3L, response.get("categoryId"));
        assertEquals(1, response.get("count"));
    }

    @Test
    void testDeleteExpense_Success() {
        when(expenseRepo.existsById(1L)).thenReturn(true);

        Map<String, Object> response = expenseService.deleteExpense(1L);
        assertEquals(200, response.get("code"));
        verify(expenseRepo, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteExpense_NotFound_Throws404() {
        when(expenseRepo.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> expenseService.deleteExpense(99L));
    }
}
