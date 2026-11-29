package com.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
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

import com.exception.BadRequestException;
import com.exception.ResourceNotFoundException;
import com.model.Budget;
import com.repo.BudgetRepo;

@ExtendWith(MockitoExtension.class)
public class BudgetServiceTest {

    @Mock
    private BudgetRepo budgetRepo;

    private BudgetService budgetService;

    @BeforeEach
    void setUp() {
        budgetService = new BudgetService(budgetRepo);
    }

    @Test
    void testAddBudget_Success() {
        Budget input = new Budget();
        input.setUserId(1L);
        input.setCategoryId(2L);
        input.setBudgetAmount(5000.0);
        input.setStartDate(LocalDate.of(2026, 1, 1));
        input.setEndDate(LocalDate.of(2026, 1, 31));

        Budget saved = new Budget();
        saved.setBudgetId(10L);
        saved.setUserId(1L);
        saved.setCategoryId(2L);
        saved.setBudgetAmount(5000.0);
        saved.setStatus("ACTIVE");

        when(budgetRepo.save(any(Budget.class))).thenReturn(saved);

        Map<String, Object> response = budgetService.addBudget(input);

        assertNotNull(response);
        assertEquals(201, response.get("code"));
        assertEquals("Budget Added Successfully", response.get("status"));
        assertEquals(10L, response.get("budgetId"));
        assertEquals(5000.0, response.get("budgetAmount"));
    }

    @Test
    void testAddBudget_MissingFields_ThrowsBadRequest() {
        Budget b = new Budget();
        b.setBudgetAmount(100.0);

        assertThrows(BadRequestException.class, () -> budgetService.addBudget(b));
        assertThrows(BadRequestException.class, () -> budgetService.addBudget(null));
    }

    @Test
    void testAddBudget_NegativeAmount_ThrowsBadRequest() {
        Budget b = new Budget();
        b.setUserId(1L);
        b.setCategoryId(2L);
        b.setBudgetAmount(-100.0);
        b.setStartDate(LocalDate.now());
        b.setEndDate(LocalDate.now().plusDays(10));

        assertThrows(BadRequestException.class, () -> budgetService.addBudget(b));
    }

    @Test
    void testAddBudget_EndDateBeforeStartDate_ThrowsBadRequest() {
        Budget b = new Budget();
        b.setUserId(1L);
        b.setCategoryId(2L);
        b.setBudgetAmount(1000.0);
        b.setStartDate(LocalDate.of(2026, 5, 10));
        b.setEndDate(LocalDate.of(2026, 5, 1));

        assertThrows(BadRequestException.class, () -> budgetService.addBudget(b));
    }

    @Test
    void testGetBudgetById_Success() {
        Budget b = new Budget();
        b.setBudgetId(1L);
        b.setBudgetAmount(2000.0);

        when(budgetRepo.findById(1L)).thenReturn(Optional.of(b));

        Map<String, Object> response = budgetService.getBudget(1L);
        assertEquals(200, response.get("code"));
        assertEquals(b, response.get("budget"));
    }

    @Test
    void testGetBudgetById_NotFound_Throws404() {
        when(budgetRepo.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> budgetService.getBudget(99L));
    }

    @Test
    void testGetUserBudgets_Success() {
        Budget b = new Budget();
        b.setUserId(1L);

        when(budgetRepo.findByUserId(1L)).thenReturn(List.of(b));

        Map<String, Object> response = budgetService.getUserBudgets(1L);
        assertEquals(200, response.get("code"));
        assertEquals(1, response.get("count"));
    }

    @Test
    void testUpdateBudget_SpentExceedsBudget_ThrowsBadRequest() {
        Budget existing = new Budget();
        existing.setBudgetId(1L);
        existing.setBudgetAmount(1000.0);
        existing.setSpentAmount(500.0);

        when(budgetRepo.findById(1L)).thenReturn(Optional.of(existing));

        Budget update = new Budget();
        update.setSpentAmount(1500.0); // exceeds 1000.0

        assertThrows(BadRequestException.class, () -> budgetService.updateBudget(1L, update));
    }

    @Test
    void testUpdateBudget_Success() {
        Budget existing = new Budget();
        existing.setBudgetId(1L);
        existing.setBudgetAmount(1000.0);
        existing.setSpentAmount(500.0);

        when(budgetRepo.findById(1L)).thenReturn(Optional.of(existing));
        when(budgetRepo.save(any(Budget.class))).thenReturn(existing);

        Budget update = new Budget();
        update.setSpentAmount(800.0);

        Map<String, Object> response = budgetService.updateBudget(1L, update);
        assertEquals(200, response.get("code"));
        assertEquals(800.0, existing.getSpentAmount());
    }

    @Test
    void testDeleteBudget_Success() {
        when(budgetRepo.existsById(1L)).thenReturn(true);

        Map<String, Object> response = budgetService.deleteBudget(1L);
        assertEquals(200, response.get("code"));
        verify(budgetRepo, times(1)).deleteById(1L);
    }
}
