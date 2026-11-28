package com.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.web.client.RestClient;

import com.exception.ServiceUnavailableException;

@ExtendWith(MockitoExtension.class)
public class ReportServiceTest {

    @Mock
    private DiscoveryClient discoveryClient;

    private ReportService reportService;

    @BeforeEach
    void setUp() {
        reportService = new ReportService(discoveryClient, RestClient.builder());
    }

    @Test
    void testServiceUnavailable_Throws503() {
        when(discoveryClient.getInstances("expenseservice")).thenReturn(Collections.emptyList());

        assertThrows(ServiceUnavailableException.class, () -> reportService.getMonthlyReport(1L));
        assertThrows(ServiceUnavailableException.class, () -> reportService.getYearlyReport(1L));
        assertThrows(ServiceUnavailableException.class, () -> reportService.getSummary(1L));
    }
}
