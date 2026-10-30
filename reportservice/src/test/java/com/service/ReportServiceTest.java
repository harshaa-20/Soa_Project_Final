package com.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.web.client.RestClient;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {
    @Mock DiscoveryClient discoveryClient;
    @Mock RestClient.Builder restClientBuilder;
    @Mock RestClient restClient;
    private ReportService service;

    @BeforeEach void setUp() {
        when(restClientBuilder.build()).thenReturn(restClient);
        service = new ReportService(discoveryClient, restClientBuilder);
    }

    @Test void monthlyReportFailsClearlyWhenExpenseServiceUnavailable() {
        when(discoveryClient.getInstances("expenseservice")).thenReturn(List.of());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.getMonthlyReport(1L));
        assertTrue(ex.getMessage().contains("Expense Service is not available"));
    }

    @Test void yearlyReportFailsClearlyWhenExpenseServiceUnavailable() {
        when(discoveryClient.getInstances("expenseservice")).thenReturn(List.of());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.getYearlyReport(1L));
        assertTrue(ex.getMessage().contains("Expense Service is not available"));
    }

    @Test void summaryReportFailsClearlyWhenExpenseServiceUnavailable() {
        when(discoveryClient.getInstances("expenseservice")).thenReturn(List.of());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> service.getSummary(1L));
        assertTrue(ex.getMessage().contains("Expense Service is not available"));
    }
}
