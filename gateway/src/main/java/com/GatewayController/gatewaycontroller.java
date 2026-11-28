package com.GatewayController;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.security.JwtValidatorService;
import com.service.Gatewayservice;

@RestController
@RequestMapping("/gateway")
public class gatewaycontroller {

    private final Gatewayservice gatewayService;
    private final JwtValidatorService jwtValidatorService;

    public gatewaycontroller(
            Gatewayservice gatewayService,
            JwtValidatorService jwtValidatorService) {

        this.gatewayService = gatewayService;
        this.jwtValidatorService = jwtValidatorService;
    }

    // =================================================
    // TOKEN VALIDATION HELPER
    // =================================================
    private ResponseEntity<?> validateAuth(String authHeader, String requiredRole) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "status", 401,
                            "error", "Unauthorized",
                            "message", "Missing or malformed Authorization header"
                    ));
        }

        String token = authHeader.substring(7).trim();
        if (!jwtValidatorService.isTokenValid(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "status", 401,
                            "error", "Unauthorized",
                            "message", "Token is invalid or expired"
                    ));
        }

        if (requiredRole != null) {
            String role = jwtValidatorService.extractRole(token);
            if (role == null || !requiredRole.equalsIgnoreCase(role)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(Map.of(
                                "status", 403,
                                "error", "Forbidden",
                                "message", "Access denied: " + requiredRole + " role required"
                        ));
            }
        }

        return null; // Token and role are valid
    }

    // =================================================
    // AUTH SERVICE (PUBLIC & VALIDATE)
    // =================================================

    // Register user (Public)
    @PostMapping("/auth/signup")
    public ResponseEntity<?> signup(@RequestBody String request) {

        return gatewayService.invokePostService(
                "authenticationservice",
                "auth/signup",
                request
        );
    }

    // Login (Public)
    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody String request) {

        return gatewayService.invokePostService(
                "authenticationservice",
                "auth/login",
                request
        );
    }

    // Validate token
    @GetMapping("/auth/validate")
    public ResponseEntity<?> validateToken(
            @RequestHeader(value = "Authorization", required = false) String token) {

        return gatewayService.invokeServiceWithToken(
                "authenticationservice",
                "auth/validate",
                token
        );
    }

    // Auth Home (Protected)
    @GetMapping("/auth/home")
    public ResponseEntity<?> authHome(
            @RequestHeader(value = "Authorization", required = false) String token) {

        ResponseEntity<?> authCheck = validateAuth(token, null);
        if (authCheck != null) {
            return authCheck;
        }

        return gatewayService.invokeServiceWithToken(
                "authenticationservice",
                "auth/home",
                token
        );
    }

    // =================================================
    // CATEGORY SERVICE (PROTECTED - ADMIN FOR WRITE)
    // =================================================

    // Get all categories (Authenticated)
    @GetMapping("/categories")
    public ResponseEntity<?> getCategories(
            @RequestHeader(value = "Authorization", required = false) String token) {

        ResponseEntity<?> authCheck = validateAuth(token, null);
        if (authCheck != null) {
            return authCheck;
        }

        return gatewayService.invokeServiceWithToken(
                "categoryservice",
                "categories",
                token
        );
    }

    // Get category by ID (Authenticated)
    @GetMapping("/categories/{categoryId}")
    public ResponseEntity<?> getCategory(
            @PathVariable Long categoryId,
            @RequestHeader(value = "Authorization", required = false) String token) {

        ResponseEntity<?> authCheck = validateAuth(token, null);
        if (authCheck != null) {
            return authCheck;
        }

        return gatewayService.invokeServiceWithToken(
                "categoryservice",
                "categories/" + categoryId,
                token
        );
    }

    // Add category (ADMIN only)
    @PostMapping("/categories")
    public ResponseEntity<?> addCategory(
            @RequestBody String request,
            @RequestHeader(value = "Authorization", required = false) String token) {

        ResponseEntity<?> authCheck = validateAuth(token, "ADMIN");
        if (authCheck != null) {
            return authCheck;
        }

        return gatewayService.invokePostServiceWithToken(
                "categoryservice",
                "categories",
                request,
                token
        );
    }

    // Update category (ADMIN only)
    @PutMapping("/categories/{categoryId}")
    public ResponseEntity<?> updateCategory(
            @PathVariable Long categoryId,
            @RequestBody String request,
            @RequestHeader(value = "Authorization", required = false) String token) {

        ResponseEntity<?> authCheck = validateAuth(token, "ADMIN");
        if (authCheck != null) {
            return authCheck;
        }

        return gatewayService.invokePutServiceWithToken(
                "categoryservice",
                "categories/" + categoryId,
                request,
                token
        );
    }

    // Delete category (ADMIN only)
    @DeleteMapping("/categories/{categoryId}")
    public ResponseEntity<?> deleteCategory(
            @PathVariable Long categoryId,
            @RequestHeader(value = "Authorization", required = false) String token) {

        ResponseEntity<?> authCheck = validateAuth(token, "ADMIN");
        if (authCheck != null) {
            return authCheck;
        }

        return gatewayService.invokeDeleteServiceWithToken(
                "categoryservice",
                "categories/" + categoryId,
                token
        );
    }

    // =================================================
    // EXPENSE SERVICE (PROTECTED)
    // =================================================

    // Add expense
    @PostMapping("/expenses")
    public ResponseEntity<?> addExpense(
            @RequestBody String request,
            @RequestHeader(value = "Authorization", required = false) String token) {

        ResponseEntity<?> authCheck = validateAuth(token, null);
        if (authCheck != null) {
            return authCheck;
        }

        String rawToken = token.substring(7).trim();
        String role = jwtValidatorService.extractRole(rawToken);
        Long tokenUserId = jwtValidatorService.extractUserId(rawToken);

        String payload = request;
        Long targetUserId = tokenUserId;
        Long categoryId = null;
        double amount = 0.0;

        com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        try {
            com.fasterxml.jackson.databind.node.ObjectNode node =
                    (com.fasterxml.jackson.databind.node.ObjectNode) mapper.readTree(request);

            if (!"ADMIN".equalsIgnoreCase(role) && tokenUserId != null) {
                node.put("userId", tokenUserId);
                payload = mapper.writeValueAsString(node);
            } else if (node.has("userId")) {
                targetUserId = node.get("userId").asLong();
            }

            if (node.has("categoryId")) {
                categoryId = node.get("categoryId").asLong();
            }
            if (node.has("amount")) {
                amount = node.get("amount").asDouble(0.0);
            }
        } catch (Exception ignored) {
        }

        // Verify active budget exists for this user and category
        if (targetUserId != null && categoryId != null) {
            try {
                ResponseEntity<?> budgetRes = gatewayService.invokeServiceWithToken(
                        "budgetservice",
                        "budgets/user/" + targetUserId,
                        token
                );

                if (budgetRes.getStatusCode().is2xxSuccessful() && budgetRes.getBody() != null) {
                    com.fasterxml.jackson.databind.JsonNode root = mapper.readTree(budgetRes.getBody().toString());
                    com.fasterxml.jackson.databind.JsonNode budgetArray = root.get("budgets");
                    boolean hasActiveBudget = false;
                    com.fasterxml.jackson.databind.node.ObjectNode matchedBudget = null;

                    if (budgetArray != null && budgetArray.isArray()) {
                        for (com.fasterxml.jackson.databind.JsonNode b : budgetArray) {
                            if (b.has("categoryId") && b.get("categoryId").asLong() == categoryId) {
                                String status = b.has("status") ? b.get("status").asText() : "";
                                if ("ACTIVE".equalsIgnoreCase(status)) {
                                    hasActiveBudget = true;
                                    matchedBudget = (com.fasterxml.jackson.databind.node.ObjectNode) b;
                                    break;
                                }
                            }
                        }
                    }

                    if (!hasActiveBudget) {
                        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                                "status", 400,
                                "error", "Bad Request",
                                "message", "No active budget found for user in category " + categoryId + ". Expenses can only be recorded for available budgets."
                        ));
                    }

                    // Invoke expense service
                    ResponseEntity<?> expenseRes = gatewayService.invokePostServiceWithToken(
                            "expenseservice",
                            "expenses",
                            payload,
                            token
                    );

                    // If expense creation succeeded, update spentAmount in budgetservice
                    if (expenseRes.getStatusCode().is2xxSuccessful() && matchedBudget != null && matchedBudget.has("budgetId")) {
                        try {
                            double curSpent = matchedBudget.has("spentAmount") ? matchedBudget.get("spentAmount").asDouble(0.0) : 0.0;
                            matchedBudget.put("spentAmount", curSpent + amount);
                            gatewayService.invokePutServiceWithToken(
                                    "budgetservice",
                                    "budgets/" + matchedBudget.get("budgetId").asLong(),
                                    mapper.writeValueAsString(matchedBudget),
                                    token
                            );
                        } catch (Exception ignored) {
                        }
                    }

                    return expenseRes;
                } else {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                            "status", 400,
                            "error", "Bad Request",
                            "message", "No active budgets found for user. Expenses can only be recorded for available budgets."
                    ));
                }
            } catch (Exception ignored) {
            }
        }

        return gatewayService.invokePostServiceWithToken(
                "expenseservice",
                "expenses",
                payload,
                token
        );
    }

    // Get all expenses
    @GetMapping("/expenses")
    public ResponseEntity<?> getAllExpenses(
            @RequestHeader(value = "Authorization", required = false) String token) {

        ResponseEntity<?> authCheck = validateAuth(token, null);
        if (authCheck != null) {
            return authCheck;
        }

        return gatewayService.invokeServiceWithToken(
                "expenseservice",
                "expenses",
                token
        );
    }

    // Get expense by ID
    @GetMapping("/expenses/id/{expenseId}")
    public ResponseEntity<?> getExpenseById(
            @PathVariable Long expenseId,
            @RequestHeader(value = "Authorization", required = false) String token) {

        ResponseEntity<?> authCheck = validateAuth(token, null);
        if (authCheck != null) {
            return authCheck;
        }

        return gatewayService.invokeServiceWithToken(
                "expenseservice",
                "expenses/" + expenseId,
                token
        );
    }

    // Get user expenses (by path /expenses/user/{userId})
    @GetMapping("/expenses/user/{userId}")
    public ResponseEntity<?> getUserExpenses(
            @PathVariable Long userId,
            @RequestHeader(value = "Authorization", required = false) String token) {

        ResponseEntity<?> authCheck = validateAuth(token, null);
        if (authCheck != null) {
            return authCheck;
        }

        return gatewayService.invokeServiceWithToken(
                "expenseservice",
                "expenses/user/" + userId,
                token
        );
    }

    // Get user expenses alias (/expenses/{userId})
    @GetMapping("/expenses/{userId:[0-9]+}")
    public ResponseEntity<?> getExpenses(
            @PathVariable Long userId,
            @RequestHeader(value = "Authorization", required = false) String token) {

        return getUserExpenses(userId, token);
    }

    // Get expenses by category
    @GetMapping("/expenses/category/{categoryId}")
    public ResponseEntity<?> getCategoryExpenses(
            @PathVariable Long categoryId,
            @RequestHeader(value = "Authorization", required = false) String token) {

        ResponseEntity<?> authCheck = validateAuth(token, null);
        if (authCheck != null) {
            return authCheck;
        }

        return gatewayService.invokeServiceWithToken(
                "expenseservice",
                "expenses/category/" + categoryId,
                token
        );
    }

    // Delete expense
    @DeleteMapping("/expenses/{expenseId}")
    public ResponseEntity<?> deleteExpense(
            @PathVariable Long expenseId,
            @RequestHeader(value = "Authorization", required = false) String token) {

        ResponseEntity<?> authCheck = validateAuth(token, null);
        if (authCheck != null) {
            return authCheck;
        }

        return gatewayService.invokeDeleteServiceWithToken(
                "expenseservice",
                "expenses/" + expenseId,
                token
        );
    }

    // =================================================
    // BUDGET SERVICE (PROTECTED)
    // =================================================

    // Create budget
    @PostMapping("/budgets")
    public ResponseEntity<?> createBudget(
            @RequestBody String request,
            @RequestHeader(value = "Authorization", required = false) String token) {

        ResponseEntity<?> authCheck = validateAuth(token, null);
        if (authCheck != null) {
            return authCheck;
        }

        return gatewayService.invokePostServiceWithToken(
                "budgetservice",
                "budgets",
                request,
                token
        );
    }

    // Get all budgets
    @GetMapping("/budgets")
    public ResponseEntity<?> getAllBudgets(
            @RequestHeader(value = "Authorization", required = false) String token) {

        ResponseEntity<?> authCheck = validateAuth(token, null);
        if (authCheck != null) {
            return authCheck;
        }

        return gatewayService.invokeServiceWithToken(
                "budgetservice",
                "budgets",
                token
        );
    }

    // Get budget by ID
    @GetMapping("/budgets/id/{budgetId}")
    public ResponseEntity<?> getBudgetById(
            @PathVariable Long budgetId,
            @RequestHeader(value = "Authorization", required = false) String token) {

        ResponseEntity<?> authCheck = validateAuth(token, null);
        if (authCheck != null) {
            return authCheck;
        }

        return gatewayService.invokeServiceWithToken(
                "budgetservice",
                "budgets/" + budgetId,
                token
        );
    }

    // Get user budgets (by path /budgets/user/{userId})
    @GetMapping("/budgets/user/{userId}")
    public ResponseEntity<?> getUserBudgets(
            @PathVariable Long userId,
            @RequestHeader(value = "Authorization", required = false) String token) {

        ResponseEntity<?> authCheck = validateAuth(token, null);
        if (authCheck != null) {
            return authCheck;
        }

        return gatewayService.invokeServiceWithToken(
                "budgetservice",
                "budgets/user/" + userId,
                token
        );
    }

    // Get user budget alias (/budgets/{userId})
    @GetMapping("/budgets/{userId:[0-9]+}")
    public ResponseEntity<?> getBudget(
            @PathVariable Long userId,
            @RequestHeader(value = "Authorization", required = false) String token) {

        return getUserBudgets(userId, token);
    }

    // Get budgets by category
    @GetMapping("/budgets/category/{categoryId}")
    public ResponseEntity<?> getCategoryBudgets(
            @PathVariable Long categoryId,
            @RequestHeader(value = "Authorization", required = false) String token) {

        ResponseEntity<?> authCheck = validateAuth(token, null);
        if (authCheck != null) {
            return authCheck;
        }

        return gatewayService.invokeServiceWithToken(
                "budgetservice",
                "budgets/category/" + categoryId,
                token
        );
    }

    // Update budget
    @PutMapping("/budgets/{budgetId}")
    public ResponseEntity<?> updateBudget(
            @PathVariable Long budgetId,
            @RequestBody String request,
            @RequestHeader(value = "Authorization", required = false) String token) {

        ResponseEntity<?> authCheck = validateAuth(token, null);
        if (authCheck != null) {
            return authCheck;
        }

        return gatewayService.invokePutServiceWithToken(
                "budgetservice",
                "budgets/" + budgetId,
                request,
                token
        );
    }

    // Delete budget
    @DeleteMapping("/budgets/{budgetId}")
    public ResponseEntity<?> deleteBudget(
            @PathVariable Long budgetId,
            @RequestHeader(value = "Authorization", required = false) String token) {

        ResponseEntity<?> authCheck = validateAuth(token, null);
        if (authCheck != null) {
            return authCheck;
        }

        return gatewayService.invokeDeleteServiceWithToken(
                "budgetservice",
                "budgets/" + budgetId,
                token
        );
    }

    // =================================================
    // REPORT SERVICE (PROTECTED)
    // =================================================

    // Get monthly report
    @GetMapping("/reports/monthly/{userId}")
    public ResponseEntity<?> getMonthlyReport(
            @PathVariable Long userId,
            @RequestHeader(value = "Authorization", required = false) String token) {

        ResponseEntity<?> authCheck = validateAuth(token, null);
        if (authCheck != null) {
            return authCheck;
        }

        return gatewayService.invokeServiceWithToken(
                "reportservice",
                "reports/monthly/" + userId,
                token
        );
    }

    // Get monthly report by year and month
    @GetMapping("/reports/monthly/{userId}/{year}/{month}")
    public ResponseEntity<?> getMonthlyReportWithDate(
            @PathVariable Long userId,
            @PathVariable int year,
            @PathVariable int month,
            @RequestHeader(value = "Authorization", required = false) String token) {

        ResponseEntity<?> authCheck = validateAuth(token, null);
        if (authCheck != null) {
            return authCheck;
        }

        return gatewayService.invokeServiceWithToken(
                "reportservice",
                "reports/monthly/" + userId + "/" + year + "/" + month,
                token
        );
    }

    // Get yearly report
    @GetMapping("/reports/yearly/{userId}")
    public ResponseEntity<?> getYearlyReport(
            @PathVariable Long userId,
            @RequestHeader(value = "Authorization", required = false) String token) {

        ResponseEntity<?> authCheck = validateAuth(token, null);
        if (authCheck != null) {
            return authCheck;
        }

        return gatewayService.invokeServiceWithToken(
                "reportservice",
                "reports/yearly/" + userId,
                token
        );
    }

    // Get summary report
    @GetMapping("/reports/summary/{userId}")
    public ResponseEntity<?> getSummaryReport(
            @PathVariable Long userId,
            @RequestHeader(value = "Authorization", required = false) String token) {

        ResponseEntity<?> authCheck = validateAuth(token, null);
        if (authCheck != null) {
            return authCheck;
        }

        return gatewayService.invokeServiceWithToken(
                "reportservice",
                "reports/summary/" + userId,
                token
        );
    }
}
