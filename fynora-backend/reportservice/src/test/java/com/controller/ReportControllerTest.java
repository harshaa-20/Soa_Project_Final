package com.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.exception.GlobalExceptionHandler;
import com.exception.ServiceUnavailableException;
import com.service.ReportService;

@ExtendWith(MockitoExtension.class)
public class ReportControllerTest {

    @Mock
    private ReportService reportService;

    @InjectMocks
    private ReportController reportController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(reportController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void testMonthlyReport_Success() throws Exception {
        when(reportService.getMonthlyReport(1L))
                .thenReturn(Map.of(
                        "code", 200,
                        "status", "Success",
                        "userId", 1L,
                        "totalAmount", 1200.0,
                        "transactionCount", 4
                ));

        mockMvc.perform(get("/reports/monthly/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.totalAmount").value(1200.0))
                .andExpect(jsonPath("$.transactionCount").value(4));
    }

    @Test
    void testYearlyReport_Success() throws Exception {
        when(reportService.getYearlyReport(1L))
                .thenReturn(Map.of(
                        "code", 200,
                        "status", "Success",
                        "userId", 1L,
                        "totalAmount", 15000.0,
                        "transactionCount", 30
                ));

        mockMvc.perform(get("/reports/yearly/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.totalAmount").value(15000.0));
    }

    @Test
    void testSummaryReport_Success() throws Exception {
        when(reportService.getSummary(1L))
                .thenReturn(Map.of(
                        "code", 200,
                        "status", "Success",
                        "userId", 1L,
                        "totalAmount", 5000.0,
                        "transactionCount", 10,
                        "averageAmount", 500.0,
                        "highestExpense", 1200.0
                ));

        mockMvc.perform(get("/reports/summary/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.highestExpense").value(1200.0))
                .andExpect(jsonPath("$.averageAmount").value(500.0));
    }

    @Test
    void testReport_ExpenseServiceUnavailable_Returns503() throws Exception {
        when(reportService.getMonthlyReport(1L))
                .thenThrow(new ServiceUnavailableException("Expense Service is not available"));

        mockMvc.perform(get("/reports/monthly/1"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.status").value(503))
                .andExpect(jsonPath("$.message").value("Expense Service is not available"));
    }
}
