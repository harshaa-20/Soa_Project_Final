package com;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.cloud.client.discovery.DiscoveryClient;

@SpringBootTest(properties = {"eureka.client.enabled=false", "eureka.client.register-with-eureka=false"})
class ReportserviceApplicationTests {

    @MockitoBean
    private DiscoveryClient discoveryClient;

    @Test
    void contextLoads() {
    }
}
