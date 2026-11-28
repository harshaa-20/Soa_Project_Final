package com.service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Service
public class Gatewayservice {

    private final DiscoveryClient DC;
    private final AtomicInteger current = new AtomicInteger(0);

    public Gatewayservice(DiscoveryClient DC) {
        this.DC = DC;
    }

    private ServiceInstance chooseInstance(String service) {
        List<ServiceInstance> instances = DC.getInstances(service);
        if (instances == null || instances.isEmpty()) {
            return null;
        }
        int index = Math.abs(current.getAndIncrement() % instances.size());
        return instances.get(index);
    }

    // -------------------------------------------------
    // GET REQUEST
    // -------------------------------------------------
    public ResponseEntity<?> invokeService(String service, String endpoint) {
        return invokeServiceWithToken(service, endpoint, null);
    }

    // -------------------------------------------------
    // GET REQUEST WITH TOKEN
    // -------------------------------------------------
    public ResponseEntity<?> invokeServiceWithToken(
            String service,
            String endpoint,
            String token) {

        ServiceInstance instance = chooseInstance(service);
        if (instance == null) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of(
                            "status", 503,
                            "error", "Service Unavailable",
                            "message", "Service not available: " + service
                    ));
        }

        String url = String.format("%s/%s", instance.getUri(), endpoint);

        try {
            RestClient client = RestClient.create();
            var spec = client.get().uri(url);

            if (token != null && !token.isBlank()) {
                spec.header(HttpHeaders.AUTHORIZATION, token);
            }

            String body = spec.retrieve().body(String.class);
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body);

        } catch (RestClientResponseException e) {
            return ResponseEntity.status(e.getStatusCode())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of(
                            "status", 503,
                            "error", "Service Unavailable",
                            "message", "Downstream service communication failed: " + service
                    ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "status", 500,
                            "error", "Internal Server Error",
                            "message", e.getMessage() != null ? e.getMessage() : "Error invoking service"
                    ));
        }
    }

    // -------------------------------------------------
    // POST REQUEST
    // -------------------------------------------------
    public ResponseEntity<?> invokePostService(
            String service,
            String endpoint,
            Object data) {
        return invokePostServiceWithToken(service, endpoint, data, null);
    }

    // -------------------------------------------------
    // POST REQUEST WITH TOKEN
    // -------------------------------------------------
    public ResponseEntity<?> invokePostServiceWithToken(
            String service,
            String endpoint,
            Object data,
            String token) {

        ServiceInstance instance = chooseInstance(service);
        if (instance == null) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of(
                            "status", 503,
                            "error", "Service Unavailable",
                            "message", "Service not available: " + service
                    ));
        }

        String url = String.format("%s/%s", instance.getUri(), endpoint);

        try {
            RestClient client = RestClient.create();
            var spec = client.post().uri(url)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);

            if (token != null && !token.isBlank()) {
                spec.header(HttpHeaders.AUTHORIZATION, token);
            }

            if (data != null) {
                spec.body(data);
            }

            String body = spec.retrieve().body(String.class);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body);

        } catch (RestClientResponseException e) {
            return ResponseEntity.status(e.getStatusCode())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of(
                            "status", 503,
                            "error", "Service Unavailable",
                            "message", "Downstream service communication failed: " + service
                    ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "status", 500,
                            "error", "Internal Server Error",
                            "message", e.getMessage() != null ? e.getMessage() : "Error invoking service"
                    ));
        }
    }

    // -------------------------------------------------
    // PUT REQUEST
    // -------------------------------------------------
    public ResponseEntity<?> invokePutService(
            String service,
            String endpoint,
            Object data) {
        return invokePutServiceWithToken(service, endpoint, data, null);
    }

    // -------------------------------------------------
    // PUT REQUEST WITH TOKEN
    // -------------------------------------------------
    public ResponseEntity<?> invokePutServiceWithToken(
            String service,
            String endpoint,
            Object data,
            String token) {

        ServiceInstance instance = chooseInstance(service);
        if (instance == null) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of(
                            "status", 503,
                            "error", "Service Unavailable",
                            "message", "Service not available: " + service
                    ));
        }

        String url = String.format("%s/%s", instance.getUri(), endpoint);

        try {
            RestClient client = RestClient.create();
            var spec = client.put().uri(url)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);

            if (token != null && !token.isBlank()) {
                spec.header(HttpHeaders.AUTHORIZATION, token);
            }

            if (data != null) {
                spec.body(data);
            }

            String body = spec.retrieve().body(String.class);
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body);

        } catch (RestClientResponseException e) {
            return ResponseEntity.status(e.getStatusCode())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of(
                            "status", 503,
                            "error", "Service Unavailable",
                            "message", "Downstream service communication failed: " + service
                    ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "status", 500,
                            "error", "Internal Server Error",
                            "message", e.getMessage() != null ? e.getMessage() : "Error invoking service"
                    ));
        }
    }

    // -------------------------------------------------
    // DELETE REQUEST
    // -------------------------------------------------
    public ResponseEntity<?> invokeDeleteService(
            String service,
            String endpoint) {
        return invokeDeleteServiceWithToken(service, endpoint, null);
    }

    // -------------------------------------------------
    // DELETE REQUEST WITH TOKEN
    // -------------------------------------------------
    public ResponseEntity<?> invokeDeleteServiceWithToken(
            String service,
            String endpoint,
            String token) {

        ServiceInstance instance = chooseInstance(service);
        if (instance == null) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of(
                            "status", 503,
                            "error", "Service Unavailable",
                            "message", "Service not available: " + service
                    ));
        }

        String url = String.format("%s/%s", instance.getUri(), endpoint);

        try {
            RestClient client = RestClient.create();
            var spec = client.delete().uri(url);

            if (token != null && !token.isBlank()) {
                spec.header(HttpHeaders.AUTHORIZATION, token);
            }

            String body = spec.retrieve().body(String.class);
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body);

        } catch (RestClientResponseException e) {
            return ResponseEntity.status(e.getStatusCode())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(e.getResponseBodyAsString());
        } catch (ResourceAccessException e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of(
                            "status", 503,
                            "error", "Service Unavailable",
                            "message", "Downstream service communication failed: " + service
                    ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "status", 500,
                            "error", "Internal Server Error",
                            "message", e.getMessage() != null ? e.getMessage() : "Error invoking service"
                    ));
        }
    }
}
