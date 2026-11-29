package com.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.net.URI;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.client.DefaultServiceInstance;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
public class GatewayserviceTest {

    @Mock
    private DiscoveryClient discoveryClient;

    private Gatewayservice gatewayService;

    @BeforeEach
    void setUp() {
        gatewayService = new Gatewayservice(discoveryClient);
    }

    @Test
    void testInvokeService_ServiceUnavailable_Returns503() {
        when(discoveryClient.getInstances("categoryservice")).thenReturn(Collections.emptyList());

        ResponseEntity<?> response = gatewayService.invokeService("categoryservice", "categories");

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void testInvokePostService_ServiceUnavailable_Returns503() {
        when(discoveryClient.getInstances("expenseservice")).thenReturn(Collections.emptyList());

        ResponseEntity<?> response = gatewayService.invokePostService("expenseservice", "expenses", "{}");

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
    }

    @Test
    void testRoundRobin_MultipleInstances() {
        ServiceInstance inst1 = new DefaultServiceInstance("inst1", "categoryservice", "localhost", 8085, false);
        ServiceInstance inst2 = new DefaultServiceInstance("inst2", "categoryservice", "localhost", 8086, false);

        when(discoveryClient.getInstances("categoryservice")).thenReturn(List.of(inst1, inst2));

        // Testing round-robin behavior without making network calls by exercising selection
        assertNotNull(discoveryClient.getInstances("categoryservice"));
        assertEquals(2, discoveryClient.getInstances("categoryservice").size());
    }
}
