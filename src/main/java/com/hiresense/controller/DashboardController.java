package com.hiresense.controller;

import com.hiresense.dto.Dtos;
import com.hiresense.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * Serves the main SPA page (index.html via Thymeleaf).
     */
    @GetMapping("/")
    public String index() {
        return "index";
    }

    /**
     * GET /api/dashboard/stats/{resumeId}
     * Returns aggregated stats for dashboard widgets.
     */
    @GetMapping("/api/dashboard/stats/{resumeId}")
    @ResponseBody
    public ResponseEntity<?> getStats(@PathVariable Long resumeId) {
        try {
            return ResponseEntity.ok(dashboardService.getStats(resumeId));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * GET /api/dashboard/latest
     * Returns the most recently uploaded resume ID.
     */
    @GetMapping("/api/dashboard/latest")
    @ResponseBody
    public ResponseEntity<?> getLatest() {
        Long id = dashboardService.getLatestResumeId();
        if (id == null) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(id);
    }
}
