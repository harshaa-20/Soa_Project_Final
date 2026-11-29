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
import com.exception.ServiceUnavailableException;
import com.model.Expense;
import com.service.ExpenseService;

@ExtendWith(MockitoExtension.class)
public class ExpenseControllerTest {

    @Mock
    private ExpenseService expenseService;

    @InjectMocks
    private ExpenseController expenseController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(expenseController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void testAddExpense_Success_Returns201() throws Exception {
        when(expenseService.addExpense(any(Expense.class)))
                .thenReturn(Map.of("code", 201, "status", "Expense Added Successfully", "expenseId", 1L));

        String json = "{\"userId\":1,\"categoryId\":1,\"amount\":150.0,\"expenseDate\":\"2026-10-29\"}";

        mockMvc.perform(post("/expenses")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(201))
                .andExpect(jsonPath("$.expenseId").value(1));
    }

    @Test
    void testAddExpense_InvalidInput_Returns400() throws Exception {
        when(expenseService.addExpense(any(Expense.class)))
                .thenThrow(new BadRequestException("Required Data Missing or invalid"));

        mockMvc.perform(post("/expenses")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"amount\":-10}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void testAddExpense_ServiceUnavailable_Returns503() throws Exception {
        when(expenseService.addExpense(any(Expense.class)))
                .thenThrow(new ServiceUnavailableException("Category Service is not available to verify category"));

        mockMvc.perform(post("/expenses")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"userId\":1,\"categoryId\":1,\"amount\":150.0,\"expenseDate\":\"2026-10-29\"}"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503));
    }

    @Test
    void testGetExpenseById_NotFound_Returns404() throws Exception {
        when(expenseService.getExpense(99L))
                .thenThrow(new ResourceNotFoundException("Expense Not Found with id: 99"));

        mockMvc.perform(get("/expenses/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void testGetUserExpenses_Returns200() throws Exception {
        when(expenseService.getUserExpenses(1L))
                .thenReturn(Map.of("code", 200, "status", "Success", "userId", 1L, "count", 0, "expenses", List.of()));

        mockMvc.perform(get("/expenses/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testDeleteExpense_Returns200() throws Exception {
        when(expenseService.deleteExpense(1L))
                .thenReturn(Map.of("code", 200, "status", "Expense Deleted Successfully"));

        mockMvc.perform(delete("/expenses/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
