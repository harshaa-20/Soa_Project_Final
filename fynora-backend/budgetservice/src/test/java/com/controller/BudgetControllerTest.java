package com.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.exception.BadRequestException;
import com.exception.GlobalExceptionHandler;
import com.exception.ResourceNotFoundException;
import com.model.Budget;
import com.service.BudgetService;

@ExtendWith(MockitoExtension.class)
public class BudgetControllerTest {

    @Mock
    private BudgetService budgetService;

    @InjectMocks
    private BudgetController budgetController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(budgetController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void testAddBudget_Success_Returns201() throws Exception {
        when(budgetService.addBudget(any(Budget.class)))
                .thenReturn(Map.of("code", 201, "status", "Budget Added Successfully", "budgetId", 1L));

        String json = "{\"userId\":1,\"categoryId\":1,\"budgetAmount\":1000.0,\"startDate\":\"2026-01-01\",\"endDate\":\"2026-01-31\"}";

        mockMvc.perform(post("/budgets")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(201))
                .andExpect(jsonPath("$.budgetId").value(1));
    }

    @Test
    void testAddBudget_InvalidInput_Returns400() throws Exception {
        when(budgetService.addBudget(any(Budget.class)))
                .thenThrow(new BadRequestException("End Date Cannot Be Before Start Date"));

        mockMvc.perform(post("/budgets")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"budgetAmount\":100}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void testGetBudgetById_NotFound_Returns404() throws Exception {
        when(budgetService.getBudget(99L))
                .thenThrow(new ResourceNotFoundException("Budget Not Found with id: 99"));

        mockMvc.perform(get("/budgets/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void testGetUserBudgets_Returns200() throws Exception {
        when(budgetService.getUserBudgets(1L))
                .thenReturn(Map.of("code", 200, "status", "Success", "userId", 1L, "count", 0, "budgets", List.of()));

        mockMvc.perform(get("/budgets/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testDeleteBudget_Returns200() throws Exception {
        when(budgetService.deleteBudget(1L))
                .thenReturn(Map.of("code", 200, "status", "Budget Deleted Successfully"));

        mockMvc.perform(delete("/budgets/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
