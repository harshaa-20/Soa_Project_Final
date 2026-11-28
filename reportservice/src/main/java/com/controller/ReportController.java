package com.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.service.ReportService;

@RestController
public class ReportController {

    private final ReportService reportService;

    public ReportController(
            ReportService reportService) {

        this.reportService = reportService;
    }

    // =========================================================
    // MONTHLY REPORT
    // =========================================================

    @GetMapping({"/reports/monthly/{userId}", "/reports/monthly/{userId}/{year}/{month}"})
    public ResponseEntity<Map<String, Object>> monthlyReport(
            @PathVariable Long userId,
            @PathVariable(required = false) Integer year,
            @PathVariable(required = false) Integer month) {

        return ResponseEntity.ok(reportService.getMonthlyReport(userId, year, month));
    }

    // =========================================================
    // YEARLY REPORT
    // =========================================================

    @GetMapping("/reports/yearly/{userId}")
    public ResponseEntity<Map<String, Object>> yearlyReport(
            @PathVariable Long userId) {

        return ResponseEntity.ok(reportService.getYearlyReport(userId));
    }

    // =========================================================
    // SUMMARY REPORT
    // =========================================================

    @GetMapping("/reports/summary/{userId}")
    public ResponseEntity<Map<String, Object>> summaryReport(
            @PathVariable Long userId) {

        return ResponseEntity.ok(reportService.getSummary(userId));
    }
}
