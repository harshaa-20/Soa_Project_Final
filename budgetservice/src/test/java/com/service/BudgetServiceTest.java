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

import com.model.Budget;
import com.repo.BudgetRepo;

@ExtendWith(MockitoExtension.class)
class BudgetServiceTest {
    @Mock BudgetRepo repo;
    private BudgetService service;
    @BeforeEach void setUp() { service = new BudgetService(repo); }

    private Budget validBudget() {
        Budget b = new Budget(); b.setUserId(1L); b.setCategoryId(2L);
        b.setBudgetAmount(1000); b.setSpentAmount(0);
        b.setStartDate(LocalDate.of(2026, 10, 1));
        b.setEndDate(LocalDate.of(2026, 10, 31)); return b;
    }

    @Test void rejectsMissingRequiredData() {
        Map<?, ?> result = (Map<?, ?>) service.addBudget(new Budget());
        assertEquals(400, result.get("code"));
        assertEquals("Required Data Missing", result.get("message"));
        verify(repo, never()).save(any(Budget.class));
    }

    @Test void rejectsEndDateBeforeStartDate() {
        Budget b = validBudget(); b.setEndDate(LocalDate.of(2026, 9, 30));
        Map<?, ?> result = (Map<?, ?>) service.addBudget(b);
        assertEquals(400, result.get("code"));
        assertEquals("End Date Cannot Be Before Start Date", result.get("message"));
        verify(repo, never()).save(any(Budget.class));
    }

    @Test void rejectsSpentAmountGreaterThanBudget() {
        Budget b = validBudget(); b.setSpentAmount(1200);
        Map<?, ?> result = (Map<?, ?>) service.addBudget(b);
        assertEquals(400, result.get("code"));
        assertEquals("Spent Amount Cannot Exceed Budget Amount", result.get("message"));
        verify(repo, never()).save(any(Budget.class));
    }

    @Test void createsValidBudgetAndDefaultsStatus() {
        Budget b = validBudget();
        when(repo.save(b)).thenAnswer(inv -> { Budget saved=inv.getArgument(0); saved.setBudgetId(5L); return saved; });
        Map<?, ?> result = (Map<?, ?>) service.addBudget(b);
        assertEquals(200, result.get("code"));
        assertEquals(5L, result.get("budgetId"));
        assertEquals("ACTIVE", b.getStatus());
        verify(repo).save(b);
    }

    @Test void getBudgetReturnsNotFound() {
        when(repo.existsById(77L)).thenReturn(false);
        Map<?, ?> result = (Map<?, ?>) service.getBudget(77L);
        assertEquals(404, result.get("code"));
        assertEquals("Budget Not Found", result.get("message"));
    }

    @Test void getUserBudgetsReturnsRequestedUserAndCount() {
        when(repo.findByUserId(1L)).thenReturn(List.of(validBudget(), validBudget()));
        Map<?, ?> result = (Map<?, ?>) service.getUserBudgets(1L);
        assertEquals(200, result.get("code"));
        assertEquals(1L, result.get("userId"));
        assertEquals(2, result.get("count"));
    }
}
