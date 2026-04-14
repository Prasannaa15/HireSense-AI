package com.hiresense.controller;

import com.hiresense.dto.Dtos;
import com.hiresense.service.JobMatchingService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class JobMatchController {

    private final JobMatchingService jobMatchingService;

    /**
     * POST /api/jobs/match/{resumeId}
     * Use Groq AI to generate job matches for a resume.
     */
    @PostMapping("/match/{resumeId}")
    public ResponseEntity<?> generateMatches(@PathVariable Long resumeId) {
        try {
            List<Dtos.JobMatchResponse> matches = jobMatchingService.generateJobMatches(resumeId);
            return ResponseEntity.ok(matches);
        } catch (Exception e) {
            log.error("Job matching failed: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(new Dtos.ApiError("Job matching failed.", e.getMessage(), 500));
        }
    }

    /**
     * GET /api/jobs/{resumeId}
     * Fetch saved job matches for a resume.
     */
    @GetMapping("/{resumeId}")
    public ResponseEntity<List<Dtos.JobMatchResponse>> getMatches(@PathVariable Long resumeId) {
        return ResponseEntity.ok(jobMatchingService.getJobMatches(resumeId));
    }
}
