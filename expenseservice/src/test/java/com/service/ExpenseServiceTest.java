package com.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.client.discovery.DiscoveryClient;

import com.model.Expense;
import com.repo.ExpenseRepo;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceTest {
    @Mock ExpenseRepo repo;
    @Mock DiscoveryClient discoveryClient;
    private ExpenseService service;

    @BeforeEach void setUp() { service = new ExpenseService(repo, discoveryClient); }

    @Test void getAllExpensesReturnsCountAndList() {
        when(repo.findAll()).thenReturn(List.of(new Expense(), new Expense()));
        Map<?, ?> result = (Map<?, ?>) service.getAllExpenses();
        assertEquals(200, result.get("code"));
        assertEquals(2, result.get("count"));
        assertEquals(2, ((List<?>) result.get("expenses")).size());
    }

    @Test void getExpenseReturnsNotFoundWhenMissing() {
        when(repo.existsById(99L)).thenReturn(false);
        Map<?, ?> result = (Map<?, ?>) service.getExpense(99L);
        assertEquals(404, result.get("code"));
        assertEquals("Expense Not Found", result.get("message"));
        verify(repo, never()).findById(anyLong());
    }

    @Test void getExpenseReturnsEntityWhenPresent() {
        Expense expense = new Expense(); expense.setExpenseId(2L);
        when(repo.existsById(2L)).thenReturn(true);
        when(repo.findById(2L)).thenReturn(Optional.of(expense));
        Map<?, ?> result = (Map<?, ?>) service.getExpense(2L);
        assertEquals(200, result.get("code"));
        assertSame(expense, result.get("expense"));
    }

    @Test void rejectsExpenseMissingRequiredFieldsWithoutCallingServices() {
        Expense expense = new Expense(); expense.setUserId(1L);
        Map<?, ?> result = (Map<?, ?>) service.addExpense(expense);
        assertEquals(400, result.get("code"));
        assertEquals("Required Data Missing", result.get("message"));
        verifyNoInteractions(discoveryClient, repo);
    }

    @Test void deleteReturnsNotFoundWhenMissing() {
        when(repo.existsById(7L)).thenReturn(false);
        Map<?, ?> result = (Map<?, ?>) service.deleteExpense(7L);
        assertEquals(404, result.get("code"));
        verify(repo, never()).deleteById(anyLong());
    }

    @Test void filtersExpensesByUser() {
        when(repo.findByUserId(3L)).thenReturn(List.of(new Expense()));
        Map<?, ?> result = (Map<?, ?>) service.getUserExpenses(3L);
        assertEquals(200, result.get("code"));
        assertEquals(3L, result.get("userId"));
        assertEquals(1, result.get("count"));
    }
}
