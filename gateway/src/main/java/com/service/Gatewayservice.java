package com.service;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.web.client.RestClientResponseException;

import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class Gatewayservice {

    private final DiscoveryClient DC;

    private final AtomicInteger current = new AtomicInteger(0);

    public Gatewayservice(DiscoveryClient DC) {
        this.DC = DC;
    }

    // -------------------------------------------------
    // GET REQUEST
    // -------------------------------------------------

    public Object invokeService(String service, String endpoint) {

        List<ServiceInstance> services = DC.getInstances(service);

        if (services == null || services.isEmpty()) {
            return serviceUnavailable(service);
        }

        // Round-robin load balancing
        ServiceInstance instance = nextInstance(services);

        String url = String.format(
                "%s/%s",
                instance.getUri(),
                endpoint
        );

        System.out.println("Gateway calling: " + url);

        RestClient client = RestClient.create();

        try {
            return client.get().uri(url).retrieve().body(String.class);
        } catch (Exception ex) {
            return downstreamError(ex, service);
        }
    }

    // -------------------------------------------------
    // POST REQUEST
    // -------------------------------------------------

    public Object invokePostService(
            String service,
            String endpoint,
            Object data) {

        List<ServiceInstance> services = DC.getInstances(service);

        if (services == null || services.isEmpty()) {
            return serviceUnavailable(service);
        }

        // Round-robin load balancing
        ServiceInstance instance = nextInstance(services);

        String url = String.format(
                "%s/%s",
                instance.getUri(),
                endpoint
        );

        System.out.println("Gateway calling: " + url);

        RestClient client = RestClient.create();

        try {
            return client.post().uri(url)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .body(data).retrieve().body(String.class);
        } catch (Exception ex) {
            return downstreamError(ex, service);
        }
    }

    // -------------------------------------------------
    // PUT REQUEST
    // -------------------------------------------------

    public Object invokePutService(
            String service,
            String endpoint,
            Object data) {

        List<ServiceInstance> services = DC.getInstances(service);

        if (services == null || services.isEmpty()) {
            return serviceUnavailable(service);
        }

        ServiceInstance instance = nextInstance(services);

        String url = String.format(
                "%s/%s",
                instance.getUri(),
                endpoint
        );

        System.out.println("Gateway calling: " + url);

        RestClient client = RestClient.create();

        try {
            return client.put().uri(url)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .body(data).retrieve().body(String.class);
        } catch (Exception ex) {
            return downstreamError(ex, service);
        }
    }

    // -------------------------------------------------
    // DELETE REQUEST
    // -------------------------------------------------

    public Object invokeDeleteService(
            String service,
            String endpoint) {

        List<ServiceInstance> services = DC.getInstances(service);

        if (services == null || services.isEmpty()) {
            return serviceUnavailable(service);
        }

        ServiceInstance instance = nextInstance(services);

        String url = String.format(
                "%s/%s",
                instance.getUri(),
                endpoint
        );

        System.out.println("Gateway calling: " + url);

        RestClient client = RestClient.create();

        try {
            return client.delete().uri(url).retrieve().body(String.class);
        } catch (Exception ex) {
            return downstreamError(ex, service);
        }
    }

    // -------------------------------------------------
    // GET REQUEST WITH JWT
    // -------------------------------------------------

    public Object invokeServiceWithToken(
            String service,
            String endpoint,
            String token) {

        List<ServiceInstance> services = DC.getInstances(service);

        if (services == null || services.isEmpty()) {
            return serviceUnavailable(service);
        }

        ServiceInstance instance = nextInstance(services);

        String url = String.format(
                "%s/%s",
                instance.getUri(),
                endpoint
        );

        System.out.println("Gateway calling: " + url);

        RestClient client = RestClient.create();

        try {
            return client.get().uri(url).header(HttpHeaders.AUTHORIZATION, token)
                    .retrieve().body(String.class);
        } catch (Exception ex) {
            return downstreamError(ex, service);
        }
    }

    // -------------------------------------------------
    // POST REQUEST WITH JWT
    // -------------------------------------------------

    public Object invokePostServiceWithToken(
            String service,
            String endpoint,
            Object data,
            String token) {

        List<ServiceInstance> services = DC.getInstances(service);

        if (services == null || services.isEmpty()) {
            return serviceUnavailable(service);
        }

        ServiceInstance instance = nextInstance(services);

        String url = String.format(
                "%s/%s",
                instance.getUri(),
                endpoint
        );

        System.out.println("Gateway calling: " + url);

        RestClient client = RestClient.create();

        try {
            return client.post().uri(url)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .header(HttpHeaders.AUTHORIZATION, token)
                    .body(data).retrieve().body(String.class);
        } catch (Exception ex) {
            return downstreamError(ex, service);
        }
    }

    private ServiceInstance nextInstance(List<ServiceInstance> services) {
        int index = Math.floorMod(current.getAndIncrement(), services.size());
        return services.get(index);
    }

    private Object downstreamError(Exception ex, String service) {
        Map<String, Object> error = new HashMap<>();
        if (ex instanceof RestClientResponseException responseException) {
            error.put("code", responseException.getStatusCode().value());
            error.put("error", "Downstream service error");
            error.put("message", "The requested operation could not be completed by the downstream service");
            return ResponseEntity.status(responseException.getStatusCode()).body(error);
        }
        error.put("code", 503);
        error.put("error", "Service Unavailable");
        error.put("message", "Service temporarily unavailable: " + service);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(error);
    }

    public Object invokePutServiceWithToken(String service, String endpoint, Object data, String token) {
        List<ServiceInstance> services = DC.getInstances(service);
        if (services == null || services.isEmpty()) return serviceUnavailable(service);
        String url = nextInstance(services).getUri() + "/" + endpoint;
        try {
            return RestClient.create().put().uri(url)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .header(HttpHeaders.AUTHORIZATION, token).body(data).retrieve().body(String.class);
        } catch (Exception ex) { return downstreamError(ex, service); }
    }

    public Object invokeDeleteServiceWithToken(String service, String endpoint, String token) {
        List<ServiceInstance> services = DC.getInstances(service);
        if (services == null || services.isEmpty()) return serviceUnavailable(service);
        String url = nextInstance(services).getUri() + "/" + endpoint;
        try {
            return RestClient.create().delete().uri(url)
                    .header(HttpHeaders.AUTHORIZATION, token).retrieve().body(String.class);
        } catch (Exception ex) { return downstreamError(ex, service); }
    }

    private Object serviceUnavailable(String service) {
        Map<String, Object> error = new HashMap<>();
        error.put("code", 503);
        error.put("error", "Service Unavailable");
        error.put("message", "Service not available: " + service);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(error);
    }
}